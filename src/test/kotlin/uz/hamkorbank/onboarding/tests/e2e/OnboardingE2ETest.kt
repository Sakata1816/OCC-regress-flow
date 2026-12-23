package uz.hamkorbank.onboarding.tests.e2e

import io.qameta.allure.Feature
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import uz.hamkorbank.onboarding.assertions.assertStatus
import uz.hamkorbank.onboarding.core.Tags
import uz.hamkorbank.onboarding.core.allure.step
import uz.hamkorbank.onboarding.data.TestData
import uz.hamkorbank.onboarding.steps.OnboardingSession
import uz.hamkorbank.onboarding.tests.BaseTest

/**
 * Сквозной сценарий открытия счёта по sequence-диаграмме.
 * ВНИМАНИЕ: client/create реально создаёт клиента и счёт в АБС dev-стенда.
 * Повторный запуск с тем же ПИНФЛ/ИНН даст 409 уже на первом create — нужен новый тестовый клиент.
 * Запуск: ./gradlew test -Pall  или из IDE по этому классу.
 */
@Tag(Tags.E2E)
@Feature("E2E: открытие счёта")
@DisplayName("E2E: открытие счёта")
class OnboardingE2ETest : BaseTest() {

    @Test
    @DisplayName("ИП: AML → OTP → individuals → client/create 201 → повторный create 409")
    fun `individual entrepreneur opens account`() {
        val session = OnboardingSession.individualReadyForCreate()
        step("client/create — 201") {
            session.api.client.create(TestData.clientCreate()).assertStatus(201)
        }
        step("Повторный client/create — 409 (запись в ДБО уже есть)") {
            session.api.client.create(TestData.clientCreate()).assertStatus(409)
        }
    }

    @Test
    @DisplayName("ЮЛ: AML → OTP → legal-entities → client/create 201 → повторный create 409")
    fun `legal entity opens account`() {
        val session = OnboardingSession.legalReadyForCreate()
        step("client/create — 201") {
            session.api.client.create(TestData.clientCreate()).assertStatus(201)
        }
        step("Повторный client/create — 409 (запись в ДБО уже есть)") {
            session.api.client.create(TestData.clientCreate()).assertStatus(409)
        }
    }
}
