package uz.hamkorbank.onboarding.api

import io.restassured.specification.RequestSpecification
import uz.hamkorbank.onboarding.core.http.RequestOptions
import uz.hamkorbank.onboarding.core.http.RestClient

/**
 * Базовый класс клиентов API. Клиенты только отправляют запросы и возвращают Response —
 * никаких проверок внутри, проверки делают тесты.
 * Body принимается как Any: data class, Map или сырая JSON-строка (для негативных тестов).
 */
abstract class BaseApi(
    private val token: String?,
    private val options: RequestOptions,
) {
    protected fun request(): RequestSpecification = RestClient.request(token, options)
}
