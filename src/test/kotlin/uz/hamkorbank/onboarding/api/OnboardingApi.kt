package uz.hamkorbank.onboarding.api

import uz.hamkorbank.onboarding.core.http.RequestOptions

/**
 * Точка входа в API: все клиенты от имени одного пользователя (одного токена).
 *
 *   val api = OnboardingApi(token)
 *   api.aml.checkAmlJur(...)
 *   api.otp.send(...)
 *
 * Без токена — OnboardingApi() (для справочников, dev/token и проверок 401).
 */
class OnboardingApi(
    token: String? = null,
    options: RequestOptions = RequestOptions(),
) {
    val auth = AuthApi(token, options)
    val myId = MyIdApi(token, options)
    val aml = AmlApi(token, options)
    val otp = OtpApi(token, options)
    val clientInfo = ClientInfoApi(token, options)
    val client = ClientApi(token, options)
    val dictionaries = DictionaryApi(token, options)
}
