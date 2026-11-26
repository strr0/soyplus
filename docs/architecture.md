# Soy Plus architecture

## Runtime and modules

`soy-admin` is the only runnable Quarkus application. It composes REST resources, CDI beans, configuration, health endpoints and native-image reflection registration. Business rules live in `soy-modules/soy-system`; the `soy-common-*` modules provide reusable infrastructure and do not depend on the application or business module.

```text
soy-admin
├── soy-modules/soy-system
│   ├── soy-api/soy-api-system
│   │   └── soy-common/soy-common-core
│   ├── soy-common/soy-common-web → core, json
│   ├── soy-common/soy-common-excel → json → core
│   ├── soy-common/soy-common-log → core, satoken
│   ├── soy-common/soy-common-mybatis → core, satoken
│   └── soy-common/soy-common-redis → core, satoken
├── soy-common/soy-common-satoken → soy-api-system, core
└── soy-common/soy-common-{core,json,excel,log,mybatis,redis,web,satoken}
```

`soy-api-system` contains shared system contracts used by Sa-Token and the system module. It is not a second application. All packages begin with `com.soy`; RuoYi business concepts and frontend-facing resource names are retained.

## Configuration

The base configuration is `soy-admin/src/main/resources/application.properties`. `application-dev.properties` and `application-prod.properties` override logging and local concerns. Runtime values use the `SOY_*` environment namespace.

Datasource username/password, JWT signing material and the API-decryption RSA private key are external inputs. Development/test profiles include the public RuoYi-compatible development key for local frontend integration; it must not be reused in production. The application does not manage schema migrations: initialize MySQL with `script/sql/ry_vue.sql` before startup.

## HTTP contracts

Resources use Jakarta REST and return `R<T>`:

```json
{"code":200,"msg":"操作成功","data":{}}
```

Paginated tables return `R<PageResult<T>>` with `total` and `rows`. Global Jackson configuration serializes `Long` IDs and values as strings to avoid JavaScript precision loss. Common status codes are 200 success, 401 unauthenticated, 403 forbidden and 500 business failure.

There is no global `/api` prefix. Authentication uses:

```http
Authorization: Bearer <token>
clientid: <client-id>
```

The `clientid` header identifies the OAuth-style client during login. Sa-Token uses JWT simple mode with Redis-backed token sessions and does not read cookies.

## Request flow

1. `CryptoFilter` (priority 0) handles POST/PUT requests carrying `encrypt-key`: RSA-decrypt the header to obtain the AES key, then AES-decrypt and replace the entity stream.
2. `XssRequestFilter` (priority 1) validates request content after decryption.
3. Sa-Token interceptors enforce login and permission annotations on REST resources.
4. Jakarta Validation validates resource input; `KtQueryWrapper`/`KtUpdateWrapper` construct type-safe MyBatis-Plus queries.
5. Audit aspects publish events, and `OperLogRecorder` persists operation/login logs asynchronously.

An `@ApiEncrypt` method without an encryption header is rejected before dispatch. `@RepeatSubmit` and `@RateLimiter` provide duplicate-submit and request-rate guards; they are not distributed transactional locks.

## Persistence and cache

MySQL remains the source of truth. `soy-common-mybatis` supplies `BaseEntity`, base mappers, pagination, automatic audit-field filling and MyBatis-Plus interceptors. Entity and mapper types are colocated with their system aggregate.

Redisson supplies cache primitives through `RedisUtils`. Redis also stores captcha state, password-error counters, configuration/dictionary caches, token sessions and RuoYi-compatible `online_tokens:{token}` records. Cache listeners keep session and audit metadata consistent across login, logout, replacement and forced logout.

## Native image

`soy-admin` owns `NativeReflectionConfig`, which registers request/response models, Excel models and framework-facing types. Native compilation uses Quarkus container-build in CI, followed by a readiness-endpoint smoke test. JVM tests do not replace native validation; no native performance or memory baseline has been claimed.

## Delivery boundaries

Frontend regression uses the separate `plus-ui` 6.1.0 source and a running JVM backend. The implemented parameter, dictionary, post, department, role, menu, notice and user aggregates passed browser CRUD sweeps on 2026-11-26; audit/monitor pages, user import/update/export, duplicate-submit rejection and invalid-token rejection were also exercised. Role permission-tree mutation and a real `test1` browser login were not exercised; permission-insufficient behavior is covered by JVM integration tests. SSE messaging remains deferred with a known MIME-type warning. Workflow, code generation, OSS and other deferred aggregates remain outside the implemented scope; see [RuoYi differences](ruoyi-differences.md) and [migration plan](migration-plan.md).
