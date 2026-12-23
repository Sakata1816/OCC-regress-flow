package uz.hamkorbank.onboarding.core.http

import io.restassured.filter.Filter
import io.restassured.filter.FilterContext
import io.restassured.response.Response
import io.restassured.specification.FilterableRequestSpecification
import io.restassured.specification.FilterableResponseSpecification

/** Короткий лог каждого запроса в консоль: метод, URL, статус и начало тела ответа. */
object ConsoleLogFilter : Filter {

    private const val MAX_BODY = 300

    override fun filter(
        request: FilterableRequestSpecification,
        responseSpec: FilterableResponseSpecification,
        context: FilterContext,
    ): Response {
        val response = context.next(request, responseSpec)
        val body = response.asString().replace(Regex("\\s+"), " ").take(MAX_BODY)
        println("→ ${request.method} ${request.uri}\n← ${response.statusCode} $body")
        return response
    }
}
