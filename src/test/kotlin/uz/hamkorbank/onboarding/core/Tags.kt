package uz.hamkorbank.onboarding.core

/**
 * JUnit-теги наборов тестов (см. build.gradle.kts):
 *  без тега — безопасные тесты, запускаются всегда (./gradlew test)
 *  SMS      — отправляют реальную SMS (./gradlew test -Psms)
 *  E2E      — создают клиента и счёт в АБС dev (./gradlew test -Pall)
 */
object Tags {
    const val SMS = "sms"
    const val E2E = "e2e"
}
