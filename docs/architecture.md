# Soy Plus architecture

## Module direction

Dependencies must point toward reusable contracts:

```text
soy-admin -> soy-system -> soy-api-system -> soy-common-core
                    \-> soy-common-security -> soy-common-core
                    \-> soy-common-web      -> soy-common-core
```

`soy-admin` is the only runnable Quarkus application. It contains configuration and composition only; business rules belong in `soy-system`. `soy-api-system` contains stable cross-module contracts. The `soy-common-*` modules must not depend on an application or business module.

## Naming

All package names begin with `com.soy`. Existing RuoYi concepts retain their business names (for example `user`, `role`, and `menu`), while project, configuration, artifact and namespace identifiers use `soy` rather than `ruoyi`.

## Configuration

The base file is `soy-admin/src/main/resources/application.properties`. Environment-specific overrides use Quarkus profile files such as `application-dev.properties` and `application-prod.properties`. Secrets and datasource credentials are never committed to the base configuration.

## Shared contracts

`soy-common-core` owns client-visible error codes, `BusinessException`, and pagination models. `soy-common-web` owns the `{ code, message, data, traceId }` response envelope. `soy-common-security` only defines authenticated-user and permission-checking contracts; implementations belong to the application security layer.

## Persistence

`soy-system` uses MyBatis-Plus through `io.quarkiverse.mybatis:quarkus-mybatis-plus`. Entity types and `@Mapper` interfaces live beside their owning system aggregate. Database connection values are read from `SOY_DB_JDBC_URL`, `SOY_DB_USERNAME`, and `SOY_DB_PASSWORD`; schema migration is deliberately not managed by this project at this stage.
