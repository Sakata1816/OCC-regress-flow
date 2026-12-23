package uz.hamkorbank.onboarding.steps

import uz.hamkorbank.onboarding.api.OnboardingApi
import uz.hamkorbank.onboarding.assertions.requireStep
import uz.hamkorbank.onboarding.core.allure.step
import uz.hamkorbank.onboarding.core.config.Config
import uz.hamkorbank.onboarding.data.TestData

/**
 * Сессия онбординга одного клиента (один токен).
 *
 * Бэкенд хранит состояние в Redis и пускает шаги только по порядку:
 *   dev/token → check-aml-jur → otp/send → otp/check → individuals | legal-entities/{tin} → client/create
 * Пропущенный шаг → 417 "Session data incomplete: <ключ> not found".
 *
 * Шаги здесь — предусловия для тестов: при неуспехе тест падает с понятным сообщением.
 *
 *   val session = OnboardingSession().passAmlAsIndividual().sendOtp().confirmOtp()
 *   session.api.clientInfo.individuals()
 */
class OnboardingSession(val token: String = AuthSteps.newToken()) {

    val api = OnboardingApi(token)

    fun passAmlAsIndividual() = apply {
        step("Предусловие: AML-проверка ИП пройдена") {
            api.aml.checkAmlJur(TestData.amlIndividual()).requireStep(200, "check-aml-jur (ИП)")
        }
    }

    fun passAmlAsLegal(tin: String = Config.Aml.legalCleanTin) = apply {
        step("Предусловие: AML-проверка ЮЛ (ИНН $tin) пройдена") {
            api.aml.checkAmlJur(TestData.amlLegal(tin)).requireStep(200, "check-aml-jur (ЮЛ)")
        }
    }

    fun sendOtp() = apply {
        step("Предусловие: SMS с OTP отправлена") {
            api.otp.send(TestData.otpSend()).requireStep(200, "otp/send")
        }
    }

    fun confirmOtp(code: String = Config.Otp.code) = apply {
        step("Предусловие: OTP подтверждён") {
            api.otp.check(TestData.otpCheck(code)).requireStep(200, "otp/check")
        }
    }

    fun loadIndividual() = apply {
        step("Предусловие: данные ИП получены") {
            api.clientInfo.individuals().requireStep(200, "individuals")
        }
    }

    fun loadLegalEntity(tin: String = Config.Aml.legalCleanTin) = apply {
        step("Предусловие: данные ЮЛ получены") {
            api.clientInfo.legalEntity(tin).requireStep(200, "legal-entities/$tin")
        }
    }

    companion object {
        /** ИП прошёл всё до client/create. Отправляет 1 SMS. */
        fun individualReadyForCreate() =
            OnboardingSession().passAmlAsIndividual().sendOtp().confirmOtp().loadIndividual()

        /** ЮЛ прошло всё до client/create. Отправляет 1 SMS. */
        fun legalReadyForCreate(tin: String = Config.Aml.legalCleanTin) =
            OnboardingSession().passAmlAsLegal(tin).sendOtp().confirmOtp().loadLegalEntity(tin)
    }
}
