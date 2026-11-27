# soyplus

`soy-plus` is the Kotlin/Quarkus backend migration of RuoYi-Vue-Plus. It preserves the RuoYi 6.x HTTP contracts while replacing the Spring runtime with Quarkus, CDI and Gradle.

## Implemented scope

- Authentication: captcha, RSA+AES login requests, JWT bearer tokens, logout, password locking and personal profile.
- System management: users, roles, menus, departments, posts, dictionaries, parameters and notices.
- Audit and monitoring: operation logs, login logs, online sessions and Redis cache information/key listing.
- Infrastructure: MyBatis-Plus type-safe queries, RuoYi-compatible annotation/aspect data permissions, Redisson, asynchronous audit persistence, XSS filtering, repeat-submit protection, rate limiting and Excel import/export.

Workflow, code generation, OSS, messaging and the other deferred RuoYi modules are not included yet. See [the RuoYi differences](docs/ruoyi-differences.md) for exact boundaries.

## Technology

| Component | Version / implementation |
|---|---|
| Runtime | JDK 21, Quarkus 3.40.1.1 |
| Language / build | Kotlin 2.4.10, Gradle wrapper |
| Persistence | MySQL 8, MyBatis-Plus 3.5.14 through quarkus-mybatis-plus |
| Cache / session | Redis 6+, Redisson 4.8.0 |
| Authentication | Sa-Token 1.46.0, JWT simple mode |
| Excel | fesod-sheet 2.1.0-incubating |

## Source layout

```text
soy-admin/                         # runnable Quarkus application, HTTP composition and configuration
soy-api/soy-api-system/            # cross-module system contracts
soy-common/
├── soy-common-core/               # R/PageResult, constants, exceptions and shared utilities
├── soy-common-json/               # Jackson configuration and JSON helpers
├── soy-common-excel/              # fesod import/export support
├── soy-common-log/                # @Log and asynchronous audit events
├── soy-common-mybatis/            # MyBatis-Plus base entities, wrappers and interceptors
├── soy-common-redis/              # Redisson-based cache utilities
├── soy-common-web/                # REST filters, encryption, XSS, rate limit and exception mappers
└── soy-common-satoken/            # Sa-Token integration and login-user context
soy-modules/soy-system/            # system-management and monitoring resources/services
script/sql/ry_vue.sql              # MySQL schema and RuoYi seed data
```

All Kotlin packages use the `com.soy` namespace. See [architecture](docs/architecture.md) for module responsibilities and request flow.

## Prerequisites

- JDK 21
- MySQL 8 with a database named `soy_plus`
- Redis 6 or later, database `0`
- A copy of the RuoYi frontend configured to proxy API requests to this backend

Initialize a new database before starting the application:

```bash
mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u <db-user> -p soy_plus < script/sql/ry_vue.sql
```

The SQL contains RuoYi seed accounts and permissions. Change the default administrator password before exposing the environment.

## Configuration

Production credentials and secrets are supplied through environment variables; no datasource account is embedded in the base configuration.

| Variable | Required | Purpose |
|---|---|---|
| `SOY_DB_JDBC_URL` | No | Defaults to `jdbc:mysql://127.0.0.1:3306/soy_plus?...` |
| `SOY_DB_USERNAME` | Yes | MySQL username |
| `SOY_DB_PASSWORD` | Yes | MySQL password |
| `SOY_REDIS_ADDRESS` | No | Defaults to `redis://127.0.0.1:6379` |
| `SOY_JWT_SECRET_KEY` | Yes in production | High-entropy JWT signing secret |
| `SOY_API_DECRYPT_PRIVATE_KEY` | Yes | Base64 PKCS#8 RSA private key matching the frontend public key |

`api-decrypt.enabled=true` by default. The `encrypt-key` header carries Base64 RSA ciphertext; RSA decryption yields the AES key and the request body is AES-encrypted. Requests annotated with `@ApiEncrypt` are rejected with code 403 when the header is absent.

The development and test profiles contain RuoYi-compatible public development keys for local frontend integration. They are not production credentials and must be overridden. The production profile has no JWT or RSA private-key fallback; startup fails until both required values are supplied externally.

The backend exposes routes without a global `/api` prefix. Configure the frontend development proxy to forward its `/dev-api` prefix to the backend root. Prefer same-origin reverse-proxy deployment for production.

## Develop

```bash
export JAVA_HOME="/path/to/jdk-21"
export SOY_DB_USERNAME="<db-user>"
export SOY_DB_PASSWORD="<db-password>"
export SOY_JWT_SECRET_KEY="<local-jwt-secret>"
export SOY_API_DECRYPT_PRIVATE_KEY="<base64-pkcs8-private-key>"

./gradlew :soy-admin:quarkusDev
```

- Dev UI: `http://localhost:8080/q/dev/`
- Liveness: `http://localhost:8080/q/health`
- Readiness: `http://localhost:8080/q/health/ready`

## Test and package

Tests require the initialized MySQL schema and a running Redis instance. The test profile has local credential fallbacks, or accepts the same `SOY_DB_*` variables.

```bash
./gradlew test --console=plain
./gradlew :soy-admin:build
```

Verification snapshot (2026-11-26): 33 JVM test suites / 267 tests passed, with no failures, errors or skips. The separate `plus-ui` 6.1.0 client passed browser CRUD for the implemented system-management aggregates and user import/export; role permission-tree mutation and a real `test1` browser login remain unexercised.

The JVM distribution is generated at:

```text
soy-admin/build/quarkus-app/quarkus-run.jar
```

Run it with the production profile and externally supplied secrets:

```bash
java -Dquarkus.profile=prod -jar soy-admin/build/quarkus-app/quarkus-run.jar
```

`quarkus-run.jar` is not an uber-jar; deploy the complete `quarkus-app` directory, including `lib/`.

## Native validation

Native compilation and runner smoke tests are CI-only under the current delivery policy. The workflow uses Quarkus container-build and checks `/q/health/ready`; local JVM test success does not imply native success.

See [deployment](docs/deployment.md) for packaging, environment checks and rollout guidance, and [migration plan](docs/migration-plan.md) for remaining acceptance work.
