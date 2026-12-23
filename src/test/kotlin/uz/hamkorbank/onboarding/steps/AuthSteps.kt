package uz.hamkorbank.onboarding.steps

import org.assertj.core.api.Assertions.assertThat
import uz.hamkorbank.onboarding.api.OnboardingApi
import uz.hamkorbank.onboarding.assertions.requireStep
import uz.hamkorbank.onboarding.core.allure.step
import uz.hamkorbank.onboarding.core.json.body
import uz.hamkorbank.onboarding.data.TestData
import uz.hamkorbank.onboarding.models.response.TokenResponse

object AuthSteps {

    /** Новый токен через dev/token. Каждый токен = новая чистая сессия онбординга. */
    fun newToken(): String = step("Получить токен через dev/token") {
        val token = OnboardingApi().auth.devToken(TestData.devTokenRequest)
            .requireStep(200, "dev/token")
            .body<TokenResponse>().token
        assertThat(token).describedAs("token в ответе dev/token").isNotBlank()
        token!!
    }
}
