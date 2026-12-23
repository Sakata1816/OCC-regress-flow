package uz.hamkorbank.onboarding.core.json

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import io.restassured.response.Response

/** Единый Jackson ObjectMapper для запросов и ответов. */
object Json {
    val mapper: ObjectMapper = jacksonObjectMapper()
        .setSerializationInclusion(JsonInclude.Include.NON_NULL) // null-поля в запрос не попадают
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
}

/** Тело ответа как объект:  response.body<TokenResponse>() */
inline fun <reified T> Response.body(): T = Json.mapper.readValue(asString())

/** Тело ответа как дерево JSON (когда схема заранее неизвестна). */
fun Response.json(): JsonNode = Json.mapper.readTree(asString().ifBlank { "null" })
