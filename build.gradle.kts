plugins {
    kotlin("jvm") version "2.2.21"
    kotlin("plugin.serialization") version "2.2.21"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories { mavenCentral() }

dependencies {
    testImplementation(kotlin("test"))

    testImplementation(platform("org.junit:junit-bom:5.11.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.junit.jupiter:junit-jupiter-params")

    testImplementation("org.assertj:assertj-core:3.26.3")

    // coroutines
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")

    // ktor client
    testImplementation("io.ktor:ktor-client-core:2.3.12")
    testImplementation("io.ktor:ktor-client-cio:2.3.12")
    testImplementation("io.ktor:ktor-client-content-negotiation:2.3.12")
    testImplementation("io.ktor:ktor-serialization-kotlinx-json:2.3.12")
    testImplementation("io.ktor:ktor-client-logging:2.3.12")

    // logging backend
    testRuntimeOnly("ch.qos.logback:logback-classic:1.5.6")
}

kotlin { jvmToolchain(17) }

tasks.test {
    useJUnitPlatform {
        excludeTags("quarantine")
    }
    systemProperties(System.getProperties().mapKeys { it.key.toString() })
}

tasks.register<Test>("smokeTest") {
    useJUnitPlatform { includeTags("smoke") }
    systemProperties(System.getProperties().mapKeys { it.key.toString() })
}

tasks.register<Test>("regressionTest") {
    useJUnitPlatform {
        includeTags("pet", "store", "user")
        excludeTags("quarantine")
    }
    systemProperties(System.getProperties().mapKeys { it.key.toString() })
}
