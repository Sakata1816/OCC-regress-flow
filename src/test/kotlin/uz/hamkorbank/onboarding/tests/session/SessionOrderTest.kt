package uz.hamkorbank.onboarding.tests.session

import io.qameta.allure.Feature
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import uz.hamkorbank.onboarding.assertions.assertError
import uz.hamkorbank.onboarding.core.config.Config
import uz.hamkorbank.onboarding.data.TestData
import uz.hamkorbank.onboarding.tests.BaseTest

/**
 * Порядок шагов по sequence-диаграмме: AML → otp/send → otp/check → individuals|legal-entities → client/create.
 * Перескочить шаг нельзя: 417 "Session data incomplete: <ключ> not found".
 * SMS в этих тестах не отправляются.
 */
@Feature("Порядок шагов (сессия)")
@DisplayName("Порядок шагов: нельзя пропустить предыдущий шаг")
class SessionOrderTest : BaseTest() {

    @Test
    @DisplayName("individuals без AML — 417 aml:result not found")
    fun `individuals before aml`() {
        newSession().api.clientInfo.individuals()
            .assertError(417, "INVALID_REQUEST", "aml:result not found")
    }

    @Test
    @DisplayName("legal-entities без AML — 417 aml:result not found")
    fun `legal entity before aml`() {
        newSession().api.clientInfo.legalEntity(Config.Aml.legalCleanTin)
            .assertError(417, "INVALID_REQUEST", "aml:result not found")
    }

    @Test
    @DisplayName("individuals после AML, но без OTP — 417 otp:data not found")
    fun `individuals before otp`() {
        newSession().passAmlAsIndividual().api.clientInfo.individuals()
            .assertError(417, "INVALID_REQUEST", "otp:data not found")
    }

    @Test
    @DisplayName("legal-entities после AML, но без OTP — 417 otp:data not found")
    fun `legal entity before otp`() {
        newSession().passAmlAsLegal().api.clientInfo.legalEntity(Config.Aml.legalCleanTin)
            .assertError(417, "INVALID_REQUEST", "otp:data not found")
    }

    @Test
    @DisplayName("otp/check без otp/send — 417 Invalid or expired OTP code")
    fun `otp check before otp send`() {
        newSession().passAmlAsIndividual().api.otp.check(TestData.otpCheck())
            .assertError(417, messageContains = "Invalid or expired OTP code")
    }

    @Test
    @DisplayName("client/create после AML, но без OTP — 417 otp:data not found")
    fun `client create before otp`() {
        newSession().passAmlAsIndividual().api.client.create(TestData.clientCreate())
            .assertError(417, "INVALID_REQUEST", "otp:data not found")
    }
}
