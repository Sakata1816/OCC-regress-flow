package uz.hamkorbank.onboarding.api

import io.restassured.response.Response
import uz.hamkorbank.onboarding.core.http.RequestOptions

/** Справочники. Доступны без токена. */
class DictionaryApi(token: String?, options: RequestOptions) : BaseApi(token, options) {

    /** GET /dictionary/{name} */
    fun get(dictionary: Dictionary): Response = request().get(Endpoints.DICTIONARY, dictionary.path)

    enum class Dictionary(val path: String) {
        INCOME_SOURCES("income-sources"),
        USAGE_PURPOSES("usage-purposes"),
        TARIFFS("tariffs"),
        FILIALS("filials"),
    }
}
