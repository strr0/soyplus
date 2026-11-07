# soyplus

`soy-plus` is a Quarkus/Kotlin port of the minimal RuoYi administrative backend. The initial scope is limited to login/profile, system management (users, roles, menus, departments, posts, dictionaries, parameters and notices), and basic audit/session monitoring.

## Source layout

```text
soy-admin/                         # Quarkus application entry point
soy-api/soy-api-system/            # system module public contracts
soy-common/
├── soy-common-core/               # shared value types and exceptions
├── soy-common-security/           # authentication and authorization contracts
└── soy-common-web/                # HTTP response and web infrastructure
soy-modules/soy-system/            # users, roles, menus and other system management
```

All Kotlin packages use the `com.soy` namespace. The `soy-*` project names deliberately replace the original `ruoyi-*` naming.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./gradlew :soy-admin:quarkusDev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./gradlew :soy-admin:build
```

It produces the `quarkus-run.jar` file in the `soy-admin/build/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `build/quarkus-app/lib/` directory.

The application is now runnable using `java -jar soy-admin/build/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./gradlew :soy-admin:build -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar soy-admin/build/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./gradlew :soy-admin:build -Dquarkus.native.enabled=true
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./gradlew :soy-admin:build -Dquarkus.native.enabled=true -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./soy-admin/build/soy-admin-1.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/gradle-tooling>.

## Related Guides

- Kotlin ([guide](https://quarkus.io/guides/kotlin)): Write your services in Kotlin

## Provided Code

### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)
