package uz.hamkorbank.onboarding.api

import io.restassured.response.Response
import uz.hamkorbank.onboarding.core.http.RequestOptions

/** Карточка клиента в ДБО. */
class ClientApi(token: String?, options: RequestOptions) : BaseApi(token, options) {

    /** POST /client/create — создать клиента и открыть счёт (ВНИМАНИЕ: реально создаёт клиента в АБС). */
    fun create(body: Any): Response = request().body(body).post(Endpoints.CLIENT_CREATE)
}
