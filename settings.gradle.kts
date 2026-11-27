pluginManagement {
    val quarkusPluginVersion: String = providers.gradleProperty("quarkusPluginVersion").get()
    val quarkusPluginId: String = providers.gradleProperty("quarkusPluginId").get()
    repositories {
        mavenCentral()
        gradlePluginPortal()
        mavenLocal()
    }
    plugins {
        id(quarkusPluginId) version quarkusPluginVersion
    }
}
rootProject.name = "soy-plus"

include(
    ":soy-admin",
    ":soy-api:soy-api-system",
    ":soy-common:soy-common-core",
    ":soy-common:soy-common-json",
    ":soy-common:soy-common-excel",
    ":soy-common:soy-common-log",
    ":soy-common:soy-common-mybatis",
    ":soy-common:soy-common-oss",
    ":soy-common:soy-common-push",
    ":soy-common:soy-common-redis",
    ":soy-common:soy-common-web",
    ":soy-common:soy-common-satoken",
    ":soy-modules:soy-system",
)
