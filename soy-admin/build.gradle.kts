plugins {
    kotlin("jvm")
    kotlin("plugin.allopen")
    id("io.quarkus")
}

val quarkusPlatformGroupId: String = providers.gradleProperty("quarkusPlatformGroupId").get()
val quarkusPlatformArtifactId: String = providers.gradleProperty("quarkusPlatformArtifactId").get()
val quarkusPlatformVersion: String = providers.gradleProperty("quarkusPlatformVersion").get()
val quarkusRedissonVersion: String = providers.gradleProperty("quarkusRedissonVersion").get()

dependencies {
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))
    implementation(project(":soy-common:soy-common-core"))
    implementation(project(":soy-common:soy-common-json"))
    implementation(project(":soy-common:soy-common-excel"))
    implementation(project(":soy-common:soy-common-log"))
    implementation(project(":soy-common:soy-common-mybatis"))
    implementation(project(":soy-common:soy-common-oss"))
    implementation(project(":soy-common:soy-common-push"))
    implementation(project(":soy-common:soy-common-redis"))
    implementation(project(":soy-common:soy-common-web"))
    implementation(project(":soy-common:soy-common-satoken"))
    implementation(project(":soy-modules:soy-system"))
    implementation("org.redisson:redisson-quarkus-30:$quarkusRedissonVersion")
    implementation("io.quarkus:quarkus-kotlin")
    implementation("io.quarkus:quarkus-arc")
    implementation("io.quarkus:quarkus-rest")
    implementation("io.quarkus:quarkus-jackson")
    implementation("io.quarkus:quarkus-smallrye-health")
    implementation("io.quarkus:quarkus-logging-json")
    implementation("io.quarkus:quarkus-hibernate-validator")
    implementation("io.quarkus:quarkus-jdbc-mysql")
    implementation("com.fasterxml.jackson.core:jackson-annotations")
    testImplementation("io.quarkus:quarkus-junit")
    testImplementation("io.rest-assured:rest-assured")
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

allOpen {
    annotation("jakarta.ws.rs.Path")
    annotation("jakarta.enterprise.context.ApplicationScoped")
    annotation("jakarta.persistence.Entity")
    annotation("io.quarkus.test.junit.QuarkusTest")
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
        javaParameters = true
    }
}
