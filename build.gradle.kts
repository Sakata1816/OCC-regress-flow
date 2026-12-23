import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.1.20"
    id("io.qameta.allure") version "2.12.0"
}

group = "uz.hamkorbank.onboarding"
version = "1.0"

repositories {
    mavenCentral()
}

val allureVersion = "2.29.1"

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation("io.rest-assured:rest-assured:5.5.0")

    testImplementation(platform("com.fasterxml.jackson:jackson-bom:2.18.2"))
    testImplementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    testImplementation("org.assertj:assertj-core:3.27.3")

    testImplementation(platform("io.qameta.allure:allure-bom:$allureVersion"))
    testImplementation("io.qameta.allure:allure-junit5")
    testImplementation("io.qameta.allure:allure-rest-assured")

    testRuntimeOnly("org.slf4j:slf4j-simple:2.0.16")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

allure {
    version.set("2.32.0") // версия Allure Report (allureReport / allureServe)
    adapter {
        autoconfigure.set(false) // зависимости подключены вручную выше
        aspectjWeaver.set(false) // шаги пишутся через Allure.step { }, AspectJ не нужен
    }
}

/*
 * Какие тесты запускаются:
 *   ./gradlew test          — безопасный набор: без отправки SMS и без создания клиента в АБС
 *   ./gradlew test -Psms    — плюс тесты, которые шлют SMS (otp/send, otp/check, individuals, legal-entities, валидация client/create)
 *   ./gradlew test -Pall    — всё, включая e2e (client/create реально создаёт клиента и счёт на dev)
 *
 * При запуске одного класса/метода из IDE (--tests ...) теги sms не отсекаются,
 * а e2e — только если в фильтре явно указан E2E-класс.
 */
val testFilters: List<String> = gradle.startParameter.taskRequests
    .flatMap { req -> req.args.windowed(2).filter { it[0] == "--tests" }.map { it[1] } }

tasks.test {
    useJUnitPlatform {
        if (!project.hasProperty("all")) {
            if (testFilters.none { it.contains("E2E", ignoreCase = true) }) excludeTags("e2e")
            if (testFilters.isEmpty() && !project.hasProperty("sms")) excludeTags("sms")
        }
    }
    systemProperty("java.awt.headless", "true")
    systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)
    // Пробрасываем -Donb.xxx=... из командной строки в тесты (переопределение конфига)
    System.getProperties()
        .filterKeys { it.toString().startsWith("onb.") }
        .forEach { (k, v) -> systemProperty(k.toString(), v) }

    outputs.upToDateWhen { false } // API-тесты всегда перезапускаются
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = TestExceptionFormat.FULL
        showStandardStreams = true
    }
}
