package uz.hamkorbank.onboarding.tests

import io.qameta.allure.Epic
import uz.hamkorbank.onboarding.api.OnboardingApi
import uz.hamkorbank.onboarding.steps.OnboardingSession

/**
 * Базовый класс всех тестов.
 *  publicApi    — клиент без токена (справочники, dev/token, проверки 401)
 *  newSession() — новый клиент с чистой сессией онбординга
 */
@Epic("Онбординг ИП/ЮЛ: открытие счёта")
abstract class BaseTest {

    protected val publicApi = OnboardingApi()

    protected fun newSession() = OnboardingSession()
}
