package uz.hamkorbank.onboarding.api

import io.restassured.response.Response
import uz.hamkorbank.onboarding.core.http.RequestOptions

/** Данные клиента из iHamkor. */
class ClientInfoApi(token: String?, options: RequestOptions) : BaseApi(token, options) {

    /** GET /individuals — данные ИП (ПИНФЛ берётся из токена). */
    fun individuals(): Response = request().get(Endpoints.INDIVIDUALS)

    /** GET /legal-entities/{tin} — данные юрлица. */
    fun legalEntity(tin: String): Response = request().get(Endpoints.LEGAL_ENTITY, tin)
}
