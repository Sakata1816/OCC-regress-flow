package uz.hamkorbank.onboarding.tests.auth

import io.qameta.allure.Feature
import io.restassured.response.Response
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import uz.hamkorbank.onboarding.api.OnboardingApi
import uz.hamkorbank.onboarding.assertions.assertStatus
import uz.hamkorbank.onboarding.core.json.Json
import uz.hamkorbank.onboarding.core.json.body
import uz.hamkorbank.onboarding.data.TestData
import uz.hamkorbank.onboarding.models.response.TokenResponse
import uz.hamkorbank.onboarding.steps.AuthSteps
import uz.hamkorbank.onboarding.tests.BaseTest
import java.util.Base64

@Feature("Авторизация")
@DisplayName("Авторизация: dev/token и Bearer-токен")
class AuthTest : BaseTest() {

    @Test
    @DisplayName("dev/token: 200, JWT, sub = ПИНФЛ клиента")
    fun `dev token is issued for client pinfl`() {
        val request = Json.mapper.readTree(TestData.devTokenRequest)
        val token = publicApi.auth.devToken(TestData.devTokenRequest).assertStatus(200).body<TokenResponse>().token

        assertThat(token).isNotBlank()
        val parts = token!!.split(".")
        assertThat(parts).describedAs("JWT из трёх частей").hasSize(3)
        val payload = Json.mapper.readTree(Base64.getUrlDecoder().decode(parts[1]))
        assertThat(payload["sub"].asText()).isEqualTo(request["pinfl"].asText())
        assertThat(payload["exp"].asLong()).isGreaterThan(payload["iat"].asLong())
    }

    @Test
    @DisplayName("dev/token: каждый вызов выдаёт новый токен (новая сессия)")
    fun `each dev token is unique`() {
        assertThat(AuthSteps.newToken()).isNotEqualTo(AuthSteps.newToken())
    }

    @Test
    @DisplayName("dev/token: пустое тело — токен не выдаётся")
    fun `dev token with empty body`() {
        val response = publicApi.auth.devToken("{}")
        assertThat(response.statusCode).isNotEqualTo(200)
        assertThat(response.asString()).doesNotContain("\"token\"")
    }

    @ParameterizedTest(name = "{0}: без токена — 401")
    @MethodSource("protectedEndpoints")
    @DisplayName("Защищённые методы без токена")
    fun `protected endpoint without token`(name: String, call: (OnboardingApi) -> Response) {
        call(OnboardingApi()).assertStatus(401)
    }

    @ParameterizedTest(name = "{0}: с невалидным токеном — 401")
    @MethodSource("protectedEndpoints")
    @DisplayName("Защищённые методы с невалидным токеном")
    fun `protected endpoint with invalid token`(name: String, call: (OnboardingApi) -> Response) {
        call(OnboardingApi(token = "invalid.jwt.token")).assertStatus(401)
    }

    companion object {
        @JvmStatic
        fun protectedEndpoints(): List<Arguments> = listOf(
            endpoint("POST /check-aml-jur") { it.aml.checkAmlJur(TestData.amlIndividual()) },
            endpoint("POST /otp/send") { it.otp.send(TestData.otpSend()) },
            endpoint("POST /otp/check") { it.otp.check(TestData.otpCheck()) },
            endpoint("GET /individuals") { it.clientInfo.individuals() },
            endpoint("GET /legal-entities/{tin}") { it.clientInfo.legalEntity("518100667") },
            endpoint("POST /client/create") { it.client.create(TestData.clientCreate(signature = "x")) },
        )

        private fun endpoint(name: String, call: (OnboardingApi) -> Response) = Arguments.of(name, call)
    }
}
