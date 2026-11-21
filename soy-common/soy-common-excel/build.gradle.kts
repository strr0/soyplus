plugins {
    kotlin("jvm")
}

val quarkusPlatformGroupId: String = providers.gradleProperty("quarkusPlatformGroupId").get()
val quarkusPlatformArtifactId: String = providers.gradleProperty("quarkusPlatformArtifactId").get()
val quarkusPlatformVersion: String = providers.gradleProperty("quarkusPlatformVersion").get()
val fesodVersion: String = providers.gradleProperty("fesodVersion").get()

dependencies {
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))
    api(project(":soy-common:soy-common-json"))
    api("org.apache.fesod:fesod-sheet:$fesodVersion")
    api("jakarta.ws.rs:jakarta.ws.rs-api")
    implementation("io.quarkus:quarkus-arc")
    implementation("io.quarkus:quarkus-hibernate-validator")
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