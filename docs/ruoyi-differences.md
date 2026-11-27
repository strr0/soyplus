# RuoYi-Vue-Plus compatibility differences

本文以当前 `soy-plus` 实现为准，区分“已对齐”“实现差异”和“尚未迁移”。完整功能边界也记录在 [migration plan](migration-plan.md)。

## 已对齐的契约

| Area | Current behavior |
|---|---|
| Response | `R{code,msg,data}`；成功码 200，业务失败 500，未认证 401，无权限 403 |
| Pagination | `R<PageResult{total,rows}>`，没有 `TableDataInfo` |
| IDs | `Long` IDs and values serialize as JSON strings |
| Authentication | `Authorization: Bearer <token>` plus `clientid`; cookie login disabled |
| Login encryption | `encrypt-key` contains Base64 RSA ciphertext; decrypted AES key decrypts the request body |
| Captcha | `GET /auth/code`, math/char modes, Redis state and two-minute expiry |
| System APIs | Users, roles, menus, departments, posts, dictionaries, parameters and notices retain RuoYi resource paths |
| Audit APIs | `/monitor/operlog`, `/monitor/loginInfo`, `/monitor/online` and `/monitor/cache` |
| Messaging | `/resource/message` SSE/WebSocket route, Redis topic `global:message`, `PushPayloadDTO` and message-box APIs |
| Object storage | `/resource/oss` file APIs and `/resource/oss/config` CRUD/status APIs retain RuoYi paths, multipart fields and response shapes |
| Excel | fesod-sheet 2.1.0 for implemented import/export endpoints |
| Schema | Uses the copied RuoYi `script/sql/ry_vue.sql` schema and seed data |

## 实现差异

| Area | Difference / impact |
|---|---|
| Runtime | Spring Boot is replaced by Quarkus, CDI, Jakarta REST and Gradle. Spring-specific configuration and starters do not apply. |
| Route prefix | No global `/api` prefix. The frontend proxy must forward `/dev-api` to the backend root; production should use a same-origin proxy. |
| CORS | No application CORS policy is provided. Cross-origin deployments must be handled by the reverse proxy. |
| Request encryption | Only request decryption is implemented. RuoYi response encryption is not migrated. `@ApiEncrypt` without `encrypt-key` returns 403. |
| Development keys | Dev/test profiles contain RuoYi's public development RSA key for local frontend integration. Production requires an external replacement and matching frontend public key. |
| Password/session storage | Sa-Token 1.46.0 JWT simple mode with Redis-backed sessions replaces the Spring integration; token lifetime is configured to 30 days. |
| Online users | Browser/OS parsing and session cache synchronization are implemented. `loginLocation` remains null because IP geolocation is deferred. |
| Cache monitoring | Implements Redis info, db size, command statistics and prefix key listing (`GET /monitor/cache/getKeys/{cacheName}`). Cache-name/value browsing and cache deletion endpoints are not included. |
| Duplicate submission | `@RepeatSubmit` provides a Redis-backed duplicate-submit guard. It does not replace RuoYi `@Lock4j` distributed locks or database uniqueness constraints. |
| Audit persistence | CDI events and asynchronous recorders replace Spring events. Operation/login logs are still stored in RuoYi tables. Binary `Response` results record only `{"status":...}` instead of serializing workbook bytes. |
| User import | `updateSupport` binds from the query string, matching the existing plus-ui upload action; `file` binds from multipart form data. Update imports preserve existing role and post associations instead of clearing them. |
| User creation dialog | Both `GET /system/user/` and `GET /system/user/{userId}` are supported, matching plus-ui's empty-ID initialization request and the original Spring controller. |
| Data permissions | RuoYi-style `@DataPermission`/`@DataColumn`, a CDI aspect and MyBatis SQL rewriting are implemented for system users, roles, departments and posts. Effective annotations are on CDI service methods because Quarkus mapper interfaces are not intercepted business beans. |
| Messaging transport | SSE is the default; WebSocket shares `/resource/message` and must be selected before connecting. `message.path` is fixed because Jakarta annotations require constants, so changing it fails startup. |
| OSS storage | AWS SDK v2 S3-compatible access replaces the vendor SDKs, including MinIO support. Default and explicit buckets, upload/download/delete and GET/PUT presigning are implemented; configuration is database-backed with Redis caching and client recreation on change. Private object URLs expire after 120 seconds. |
| WebSocket authentication | The handshake bypasses the REST Sa-Token filter. The endpoint validates the query-string token explicitly and enforces `message.allowed-origins`; the browser WebSocket API cannot set the `Authorization` header. |
| Native packaging | JVM, legacy-jar, native and native-micro Dockerfiles are provided. Native compilation/smoke testing remains CI-only; no native performance baseline or published runner artifact exists yet. |
| API documentation | Springdoc/OpenAPI endpoints from the Spring application are not part of the current dependency set. Use the frontend and integration tests as the contract source. |

## 尚未迁移

- **Field translation:** the general translation-field mechanism is not migrated. Existing dictionary conversion used by Excel and explicit translated fields remain available.
- **Profile extras:** OSS avatar upload and nickname-cache invalidation are deferred. Self-service profile updates bypass data-scope filtering.
- **Department tree:** lazy loading is deferred.
- **Audit/monitor extras:** distributed `@Lock4j` locks, IP geolocation and cache-value management are deferred.
- **Other RuoYi aggregates:** Warm-Flow workflow, code generation, SnailJob, SMS/mail, AI/MCP, Elasticsearch, multitenancy and ruoyi-extend remain outside the implemented scope.
- **Frontend acceptance:** the local `plus-ui` 6.1.0 client completed CRUD sweeps for all implemented system-management aggregates on 2026-11-26, plus audit/monitor navigation, user import/update/export and duplicate-submit/invalid-token rejection. Role permission-tree mutation and a real `test1` browser login were not exercised; permission-insufficient behavior is covered by JVM integration tests. Backend SSE broadcast, explicit disconnect, WebSocket authentication, ping/pong and targeted Redis delivery passed JVM integration tests on 2026-11-27; browser-side SSE/WebSocket consumption remains unexercised. OSS unit/local-S3-protocol tests pass, but real MinIO interoperability and browser file/configuration flows were not exercised; the post-OSS full admin regression was attempted but stopped after repeated Redisson `RedisConnectionException` failures against the unavailable local Redis service.
- **Native acceptance:** no local native performance/memory baseline or clean-environment native deployment has been performed. The Docker VM at `192.168.88.129` was verified on 2026-11-26 as 2 CPUs / about 8 GiB RAM. A local native build was attempted, but the IDEA-managed Docker CLI 29.6.2 hangs while attaching output from remote `docker run` calls against Docker 29.10.1, so Quarkus remains blocked before native compilation.

## Frontend integration notes

1. Point the frontend API proxy at the backend root and preserve `Authorization`, `clientid` and `encrypt-key` headers.
2. Keep response handling compatible with `msg` rather than `message`, and treat numeric IDs received as strings according to the existing frontend conventions.
3. Use the development RSA key only locally. Production frontend/backend key pairs must match.
4. Data-scope filtering follows the existing role assignments; no frontend API or response-shape changes are required.
5. Do not use cache monitoring endpoints for mutation; they are read-only in this migration.
6. Connect to `/resource/message` with the configured transport. WebSocket uses `?token=<token>`; restrict `message.allowed-origins` outside local development.
