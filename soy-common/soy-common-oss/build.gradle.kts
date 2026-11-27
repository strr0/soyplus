plugins {
    kotlin("jvm")
}

val quarkusPlatformGroupId: String = providers.gradleProperty("quarkusPlatformGroupId").get()
val quarkusPlatformArtifactId: String = providers.gradleProperty("quarkusPlatformArtifactId").get()
val quarkusPlatformVersion: String = providers.gradleProperty("quarkusPlatformVersion").get()
val hutoolVersion: String = providers.gradleProperty("hutoolVersion").get()
val awsSdkVersion: String = providers.gradleProperty("awsSdkVersion").get()

dependencies {
    implementation(enforcedPlatform("software.amazon.awssdk:bom:$awsSdkVersion"))
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))
    api(enforcedPlatform("cn.hutool:hutool-bom:$hutoolVersion"))
    api(project(":soy-common:soy-common-core"))
    implementation(project(":soy-common:soy-common-json"))
    implementation(project(":soy-common:soy-common-redis"))
    implementation("cn.hutool:hutool-core")
    implementation("software.amazon.awssdk:s3")
    implementation("software.amazon.awssdk:netty-nio-client")
    implementation("software.amazon.awssdk:s3-transfer-manager") {
        exclude(group = "software.amazon.awssdk", module = "aws-crt-client")
        exclude(group = "software.amazon.awssdk", module = "apache-client")
        exclude(group = "software.amazon.awssdk", module = "url-connection-client")
    }
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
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

tasks.test {
    useJUnitPlatform()
}
