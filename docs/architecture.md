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
│   ├── soy-common/soy-common-oss → core, json, redis
│   ├── soy-common/soy-common-push → api-system, core, json, redis, satoken
│   └── soy-common/soy-common-redis → core, satoken
├── soy-common/soy-common-satoken → soy-api-system, core
└── soy-common/soy-common-{core,json,excel,log,mybatis,oss,push,redis,web,satoken}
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

## Data permissions

System-management services retain RuoYi's `@DataPermission` and `@DataColumn` annotations. A CDI interceptor establishes the permission metadata around the service invocation and restores the previous value in `finally`; a MyBatis interceptor then rewrites SELECT, UPDATE and DELETE statements. INSERT is not filtered. In Quarkus, effective annotations belong on CDI service implementation methods because MyBatis mapper interfaces are not normal-scoped CDI business proxies.

`DataPermissionAccessFilter` resolves the endpoint's `@SaCheckPermission`/`@SaCheckRole` declarations into the current request context. `SysDataScopeServiceImpl` uses `LoginUser.dataScopeRoleMap` to select only roles relevant to that endpoint. It supports all six RuoYi scopes: all, custom departments, current department, current department and descendants, current user, and department descendants or current user. Super administrators and an ALL role bypass filtering. A constrained endpoint without a matching role, or a scope without its required SQL column, produces `1 = 0` rather than returning unfiltered data.

SELECT combines multiple role scopes with OR; UPDATE and DELETE use AND. `DataPermission.joinStr` can explicitly override this to OR or AND. Column values must match the generated SQL, including aliases such as `d.dept_id` and `u.create_by`. Plain, parenthesized and UNION SELECT branches are rewritten, and `BaseMapperPlus.selectVoPage` explicitly runs a filtered COUNT because the Quarkus pagination interceptor's internal COUNT bypasses the MyBatis plugin chain. `DataPermissionHelper.ignore { ... }` temporarily and nestably bypasses filtering for auxiliary lookups or association maintenance. Write paths first authorize and mutate the target table, reject zero-row or partially accessible batch operations, and only then maintain association tables under `ignore`; multi-table changes are transactional. Department descendant and ancestor updates remain permission-filtered so a failed subtree change rolls back the entire move or activation.

Role creation and permission assignment retain RuoYi's trusted role-administrator model. Grant `system:role:add` and `system:role:edit` only to trusted administrators; data-scope filtering of the target role is not a delegated-administration boundary.

## Real-time messaging

Application services use `PushHelper` to deliver through the selected transport. `PushDispatcher` chooses SSE or WebSocket from configuration and delegates connection management to the corresponding session manager. `MessageTopicListener` subscribes once to the Redis topic `global:message` and dispatches the decoded `PushDTO`; a null or empty user list means broadcast, while a non-empty list is deduplicated before per-user delivery.

For local calls, `PushHelper.sendMessage` delivers directly to connected sessions. `publishMessage` and `publishAll` serialize a `PushDTO` to JSON and publish it through Redis, allowing another application instance's listener to deliver it. When `message.enabled=false`, the listener is not subscribed, helper calls are no-ops and connection attempts are rejected.

The SSE and WebSocket managers maintain a concurrent user/token connection registry. A new connection with the same user and token sends `kicked` to the old connection before closing it. Cleanup compares connection identity, so a late callback from an old connection cannot remove its replacement. SSE connections use bounded backpressure, configurable comment heartbeats and a lifetime timeout. WebSocket connections apply configurable send timeouts and buffer limits.

`MessageSseResource` is a Quarkus REST resource returning `Multi<OutboundSseEvent>` with per-connection injected `Sse`; it uses `SaResponseForQuarkus` for response headers rather than a Servlet response adapter. `MessageWebSocketEndpoint` is a Jakarta `@ServerEndpoint`. Its handshake does not pass through the REST Sa-Token filter, so `@OnOpen` explicitly reads the query-string token, strips the configured Sa-Token prefix and resolves the login user. Origin checking is handled by `MessageWebSocketConfigurator`, including the null Origin passed by Undertow when the header is absent.

The shared `/resource/message` route must remain constant because Jakarta endpoint/resource annotations require compile-time values. Changing `message.path` therefore fails startup rather than silently producing an unreachable connection. The push library is explicitly registered with `quarkus.index-dependency` in `soy-admin` so its REST resource and CDI beans are discovered.

## Object storage

`soy-common-oss` wraps AWS SDK v2 `S3AsyncClient`, `S3TransferManager` and `S3Presigner` behind the RuoYi-style `OssClient` API. Operations cover file/path/channel/stream/byte-array uploads, corresponding download targets, deletion and GET/PUT presigning. Methods without an explicit bucket use the client's configured bucket; `bucket*` methods target another bucket. Generated keys combine the configured prefix, optional business prefix, `yyyy/MM/dd`, UUID and the original suffix.

`OssFactory` reads each configuration from `CacheUtils` under `CacheNames.SYS_OSS_CONFIG` and caches clients by `configKey`. A cached client is reused only while its normalized configuration still matches; otherwise it is closed and recreated under a per-key lock. `OssConfigStartup` invokes configuration initialization on `StartupEvent`. Configuration mutations invoke `OssConfigChangeListener` directly; when a transaction is active, Jakarta transaction synchronization delays the refresh until after commit, so rollback cannot publish an uncommitted default and a successful response cannot race asynchronous cache/client updates. `SysOssServiceImpl` persists upload metadata in RuoYi's `sys_oss` table and uses `sys_oss_config` as the credential/endpoint source. Private configurations replace returned object URLs with 120-second presigned GET URLs. `SysOssResource` retains the existing list, upload, download, ID lookup and deletion paths, including multipart `file`, optional `ossExt`, comma-separated IDs and nested create-time query parameters. Configuration CRUD and default-status changes remain under `/resource/oss/config`.

The OSS library and system OSS models are explicitly indexed/registered for Quarkus discovery and native reflection. Local tests use an HTTP S3-compatible protocol fixture; they do not substitute for a real MinIO interoperability or native-image run.

## Native image

`soy-admin` owns `NativeReflectionConfig`, which registers request/response models, Excel models and framework-facing types. Native compilation uses Quarkus container-build in CI, followed by a readiness-endpoint smoke test. JVM tests do not replace native validation; no native performance or memory baseline has been claimed.

## Delivery boundaries

Frontend regression uses the separate `plus-ui` 6.1.0 source and a running JVM backend. The implemented parameter, dictionary, post, department, role, menu, notice and user aggregates passed browser CRUD sweeps on 2026-11-26; audit/monitor pages, user import/update/export, duplicate-submit rejection and invalid-token rejection were also exercised. Role permission-tree mutation and a real `test1` browser login were not exercised; permission-insufficient behavior is covered by JVM integration tests. Backend SSE/WebSocket integration is verified on 2026-11-27 with real connections and Redis delivery, but browser-side message consumption remains unexercised. OSS has 11 passing unit/local-S3-protocol tests plus a successful Quarkus JVM package build on 2026-11-27; real MinIO interoperability, browser OSS/configuration flows and native OSS execution remain unverified. Workflow, code generation and other deferred aggregates remain outside the implemented scope; see [RuoYi differences](ruoyi-differences.md) and [migration plan](migration-plan.md).
