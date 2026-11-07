plugins {
    kotlin("jvm") version "2.4.10" apply false
    kotlin("plugin.allopen") version "2.4.10" apply false
    id("io.quarkus") apply false
}

allprojects {
    group = "com.soy"
    version = "1.0-SNAPSHOT"

    repositories {
        mavenCentral()
        mavenLocal()
    }
}

subprojects {
    description = "Soy Plus backend module"
}
