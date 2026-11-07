plugins {
    kotlin("jvm")
}

val quarkusPlatformGroupId: String = providers.gradleProperty("quarkusPlatformGroupId").get()
val quarkusPlatformArtifactId: String = providers.gradleProperty("quarkusPlatformArtifactId").get()
val quarkusPlatformVersion: String = providers.gradleProperty("quarkusPlatformVersion").get()

dependencies {
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))
    implementation(project(":soy-api:soy-api-system"))
    implementation(project(":soy-common:soy-common-log"))
    implementation(project(":soy-common:soy-common-mybatis"))
    implementation(project(":soy-common:soy-common-redis"))
    implementation(project(":soy-common:soy-common-web"))
    implementation("io.quarkus:quarkus-rest")
    implementation("io.quarkus:quarkus-jackson")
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
