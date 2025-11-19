// ===========================================
// Build script para Kotlin 2.2.20 + Ktor 3.3.2
// ===========================================

val kotlin_version: String by project
val ktor_version: String by project
val logback_version: String by project
val serialization_version: String by project

plugins {
    // Plugins con la versión directamente definida (evita errores)
    kotlin("jvm") version "2.2.20"
    id("io.ktor.plugin") version "3.3.2"
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.20"
}

group = "com.purificapp"
version = "0.0.1"

application {
    // Clase principal de tu aplicación Ktor
    mainClass.set("com.purificapp.ApplicationKt")

    // Configuración para modo desarrollo
    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

repositories {
    mavenCentral()
}

dependencies {
    // -------------------
    // Ktor Server
    // -------------------
    implementation("io.ktor:ktor-server-core-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-netty-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktor_version")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-cors-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-call-logging-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-default-headers-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-status-pages-jvm:$ktor_version")

    // -------------------
    // MySQL + Connection Pool
    // -------------------
    implementation("mysql:mysql-connector-java:8.0.32")
    implementation("com.zaxxer:HikariCP:5.1.0")

    // -------------------
    // Serialización JSON
    // -------------------
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$serialization_version")

    // -------------------
    // Logging
    // -------------------
    implementation("ch.qos.logback:logback-classic:$logback_version")

    // -------------------
    // Coroutines
    // -------------------
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

    // -------------------
    // Testing
    // -------------------
    testImplementation("io.ktor:ktor-server-test-host:$ktor_version")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:$kotlin_version")
}
