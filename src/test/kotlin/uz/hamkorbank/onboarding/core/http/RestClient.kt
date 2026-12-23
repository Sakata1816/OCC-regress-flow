package uz.hamkorbank.onboarding.core.http

import io.qameta.allure.restassured.AllureRestAssured
import io.restassured.RestAssured
import io.restassured.builder.RequestSpecBuilder
import io.restassured.config.ObjectMapperConfig
import io.restassured.config.RestAssuredConfig
import io.restassured.http.ContentType
import io.restassured.specification.RequestSpecification
import uz.hamkorbank.onboarding.core.config.Config
import uz.hamkorbank.onboarding.core.json.Json

/**
 * Базовая настройка HTTP: baseUrl, JSON, заголовки устройства, токен, логирование.
 * Используется только слоем api (BaseApi).
 */
object RestClient {

    //тут собирает данные (тело запроса) - базовые параметры
    private val baseSpec: RequestSpecification by lazy {
        RestAssured.config = RestAssuredConfig.config().objectMapperConfig(
            ObjectMapperConfig().jackson2ObjectMapperFactory { _, _ -> Json.mapper }
        )
        RequestSpecBuilder()
            .setBaseUri(Config.baseUrl)
            .setContentType(ContentType.JSON)
            .addFilter(AllureRestAssured()) // запрос и ответ — вложения в Allure-отчёте
            .addFilter(ConsoleLogFilter)    // короткий лог в консоль IDE
            .build()
    }


    //формирует данные для запроса(домен, хэдеры, токен)
    fun request(token: String?, options: RequestOptions): RequestSpecification {
        val headers = Config.headers.filterKeys { it !in options.skipHeaders } + options.extraHeaders
        return RestAssured.given()
            .spec(baseSpec)
            .headers(headers)
            .apply { token?.let { header("Authorization", "Bearer $it") } }
    }
}
