plugins {
    kotlin("jvm")
    kotlin("plugin.allopen")
}

val quarkusPlatformGroupId: String = providers.gradleProperty("quarkusPlatformGroupId").get()
val quarkusPlatformArtifactId: String = providers.gradleProperty("quarkusPlatformArtifactId").get()
val quarkusPlatformVersion: String = providers.gradleProperty("quarkusPlatformVersion").get()
val hutoolVersion: String = providers.gradleProperty("hutoolVersion").get()

dependencies {
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))
    api(enforcedPlatform("cn.hutool:hutool-bom:$hutoolVersion"))
    implementation("cn.hutool:hutool-http")
    implementation(project(":soy-api:soy-api-system"))
    implementation(project(":soy-common:soy-common-excel"))
    implementation(project(":soy-common:soy-common-log"))
    implementation(project(":soy-common:soy-common-mybatis"))
    implementation(project(":soy-common:soy-common-oss"))
    implementation(project(":soy-common:soy-common-push"))
    implementation(project(":soy-common:soy-common-redis"))
    implementation(project(":soy-common:soy-common-web"))
    implementation("io.quarkus:quarkus-cache")
    implementation("io.quarkus:quarkus-rest")
    implementation("io.quarkus:quarkus-jackson")
    implementation("io.quarkus:quarkus-narayana-jta")
}

allOpen {
    annotation("jakarta.enterprise.context.ApplicationScoped")
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
        javaParameters = true
    }
}
