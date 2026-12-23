package uz.hamkorbank.onboarding.api

import io.restassured.response.Response
import uz.hamkorbank.onboarding.core.http.RequestOptions

/** AML-проверка по чёрному списку. Один метод для ИП и ЮЛ, отличается только тело запроса. */
class AmlApi(token: String?, options: RequestOptions) : BaseApi(token, options) {

    /** POST /check-aml-jur */
    fun checkAmlJur(body: Any): Response = request().body(body).post(Endpoints.CHECK_AML_JUR)
}
