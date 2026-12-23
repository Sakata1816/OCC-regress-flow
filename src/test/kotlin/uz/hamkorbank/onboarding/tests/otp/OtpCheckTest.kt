package uz.hamkorbank.onboarding.tests.otp

import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import uz.hamkorbank.onboarding.assertions.assertError
import uz.hamkorbank.onboarding.assertions.assertStatus
import uz.hamkorbank.onboarding.core.Tags
import uz.hamkorbank.onboarding.core.allure.step
import uz.hamkorbank.onboarding.core.config.Config
import uz.hamkorbank.onboarding.data.TestData
import uz.hamkorbank.onboarding.tests.BaseTest

/**
 * POST /otp/check (в Confluence указан GET, в коллекции и на диаграмме — POST).
 *  - код совпал с checks.otp_code → 200
 *  - не совпал → checks.otp_check = 8, каждый неверный ввод уменьшает счётчик; при нуле → 406, сессия удаляется
 * Каждый тест отправляет 1 SMS (предусловие otp/send).
 */
@Tag(Tags.SMS)
@Feature("POST /otp/check")
@DisplayName("POST /otp/check")
class OtpCheckTest : BaseTest() {

    private fun sessionWithSentOtp() = newSession().passAmlAsIndividual().sendOtp()

    @Test
    @DisplayName("верный код — 200")
    fun `correct otp`() {
        sessionWithSentOtp().api.otp.check(TestData.otpCheck()).assertStatus(200)
    }

    @Test
    @DisplayName("неверный код — 417 Invalid or expired OTP code")
    fun `wrong otp`() {
        sessionWithSentOtp().api.otp.check(TestData.otpCheck(TestData.wrongOtpCode))
            .assertError(417, messageContains = "Invalid or expired OTP code")
    }

    @Test
    @DisplayName("без otpCode — 400 INVALID_REQUEST")
    fun `otp check without code`() {
        sessionWithSentOtp().api.otp.check(TestData.otpCheck(null)).assertError(400, "INVALID_REQUEST")
    }

    @Test
    @DisplayName("несколько неверных попыток, затем верный код — 200 (лимит не исчерпан)")
    fun `correct otp after several wrong attempts`() {
        val session = sessionWithSentOtp()
        repeat(3) { session.api.otp.check(TestData.otpCheck(TestData.wrongOtpCode)).assertStatus(417) }
        session.api.otp.check(TestData.otpCheck()).assertStatus(200)
    }

    @Test
    @DisplayName("лимит неверных попыток: после otp.check.limit ошибок — 406, сессия удалена")
    fun `otp check attempts limit`() {
        val session = sessionWithSentOtp()
        val limit = Config.Otp.checkLimit

        repeat(limit) { i ->
            step("Неверный код, попытка №${i + 1} из $limit — 417") {
                session.api.otp.check(TestData.otpCheck(TestData.wrongOtpCode)).assertStatus(417)
            }
        }
        step("Неверный код, попытка №${limit + 1} — 406") {
            session.api.otp.check(TestData.otpCheck(TestData.wrongOtpCode)).assertStatus(406)
        }
        step("После 406 сессия удалена: верный код больше не принимается") {
            assertThat(session.api.otp.check(TestData.otpCheck()).statusCode).isNotEqualTo(200)
        }
    }
}
