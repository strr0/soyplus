plugins {
    kotlin("jvm")
}

val quarkusPlatformGroupId: String = providers.gradleProperty("quarkusPlatformGroupId").get()
val quarkusPlatformArtifactId: String = providers.gradleProperty("quarkusPlatformArtifactId").get()
val quarkusPlatformVersion: String = providers.gradleProperty("quarkusPlatformVersion").get()
val quarkusRedissonVersion: String = providers.gradleProperty("quarkusRedissonVersion").get()
val saTokenVersion: String = providers.gradleProperty("saTokenVersion").get()

dependencies {
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))
    api("cn.dev33:sa-token-core:$saTokenVersion")
    api("cn.dev33:sa-token-jwt:$saTokenVersion")
    api(project(":soy-api:soy-api-system"))
    implementation(project(":soy-common:soy-common-core"))
    implementation("io.quarkus:quarkus-arc")
    implementation("io.quarkus:quarkus-rest")
    implementation("io.quarkus:quarkus-jackson")
    implementation("org.redisson:redisson-quarkus-30:$quarkusRedissonVersion")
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