package uz.hamkorbank.onboarding.core.allure

import io.qameta.allure.Allure

/** Шаг в Allure-отчёте:  step("Отправить OTP") { ... } */
fun <T> step(name: String, block: () -> T): T = Allure.step(name, Allure.ThrowableRunnable { block() })
