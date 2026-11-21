plugins {
    kotlin("jvm")
}

val quarkusPlatformVersion: String = providers.gradleProperty("quarkusPlatformVersion").get()
val hutoolVersion: String = providers.gradleProperty("hutoolVersion").get()

dependencies {
    api(enforcedPlatform("io.quarkus:quarkus-bom:$quarkusPlatformVersion"))
    api(enforcedPlatform("cn.hutool:hutool-bom:$hutoolVersion"))
    api("cn.hutool:hutool-core")
    api("jakarta.validation:jakarta.validation-api")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("com.fasterxml.jackson.core:jackson-databind")
}

tasks.test {
    useJUnitPlatform()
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
