package uz.hamkorbank.onboarding.api

import io.restassured.response.Response
import uz.hamkorbank.onboarding.core.http.RequestOptions

/**
 * MyID. identification-status не покрыт: работает только из мобильного MyID SDK.
 */
class MyIdApi(token: String?, options: RequestOptions) : BaseApi(token, options) {

    /** GET /myid/session — создать SDK-сессию MyID, вернуть sessionId. */
    fun session(): Response = request().get(Endpoints.MYID_SESSION)
}
