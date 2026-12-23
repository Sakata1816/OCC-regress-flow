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
 * POST /otp/send — SMS с OTP для подписания ДКБО.
 *  - SMS-сервис (esbcrm send-sms / get-sms) вернул code > 0 или 400 → фронту 417
 *  - checks.otp_send = 2, каждый следующий otp/send уменьшает счётчик; при нуле → 406, сессия удаляется
 * ВНИМАНИЕ: тесты реально отправляют SMS на номер otp.phone.
 */
@Tag(Tags.SMS)
@Feature("POST /otp/send")
@DisplayName("POST /otp/send")
class OtpSendTest : BaseTest() {

    @Test
    @DisplayName("после AML — 200, SMS отправлена")
    fun `otp send success`() {
        newSession().passAmlAsIndividual().api.otp.send(TestData.otpSend()).assertStatus(200)
    }

    @Test
    @DisplayName("без phone — 400 INVALID_REQUEST")
    fun `otp send without phone`() {
        newSession().passAmlAsIndividual().api.otp.send(TestData.otpSend(phone = null))
            .assertError(400, "INVALID_REQUEST")
    }

    @Test
    @DisplayName("SMS-сервис вернул ошибку (несуществующий номер) — 417 SMS_SEND_FAILED")
    fun `otp send sms service error`() {
        newSession().passAmlAsIndividual().api.otp.send(TestData.otpSend(phone = 998000000000))
            .assertError(417, "SMS_SEND_FAILED")
    }

    @Test
    @DisplayName("лимит повторной отправки: после otp.send.limit отправок — 406, сессия удалена")
    fun `otp send limit`() {
        val session = newSession().passAmlAsIndividual()
        val limit = Config.Otp.sendLimit

        repeat(limit) { i ->
            step("Отправка №${i + 1} из $limit — 200") {
                session.api.otp.send(TestData.otpSend()).assertStatus(200)
            }
        }
        step("Отправка №${limit + 1} — 406") {
            session.api.otp.send(TestData.otpSend()).assertStatus(406)
        }
        step("После 406 сессия удалена: верный OTP больше не принимается") {
            assertThat(session.api.otp.check(TestData.otpCheck()).statusCode).isNotEqualTo(200)
        }
    }
}
