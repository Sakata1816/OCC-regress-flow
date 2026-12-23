package uz.hamkorbank.onboarding.api

import io.restassured.response.Response
import uz.hamkorbank.onboarding.core.http.RequestOptions

/** Получение токена. На dev через API доступен только dev/token. */
class AuthApi(token: String?, options: RequestOptions) : BaseApi(token, options) {

    /** POST /dev/token — выдаёт JWT по данным клиента (имитация ответа MyID). */
  /*  вызывает  request() - формируется объект запроса
    .body(body) - сеттер, дополняет спецификации запроса
    post(Endpoints.DEV_TOKEN) - метод RestAssured - отправлякт запрос*/
    fun devToken(body: Any): Response = request().body(body).post(Endpoints.DEV_TOKEN)
}
