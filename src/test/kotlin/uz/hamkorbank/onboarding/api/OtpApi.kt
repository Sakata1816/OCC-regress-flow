package uz.hamkorbank.onboarding.api

import io.restassured.response.Response
import uz.hamkorbank.onboarding.core.http.RequestOptions

/** Одноразовый SMS-пароль для подписания ДКБО. */
class OtpApi(token: String?, options: RequestOptions) : BaseApi(token, options) {

    /** POST /otp/send — отправить SMS с кодом. */
    fun send(body: Any): Response = request().body(body).post(Endpoints.OTP_SEND)

    /** POST /otp/check — проверить введённый код. */
    fun check(body: Any): Response = request().body(body).post(Endpoints.OTP_CHECK)
}
