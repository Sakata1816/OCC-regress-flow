package uz.hamkorbank.onboarding.assertions

import io.restassured.response.Response
import org.assertj.core.api.Assertions.assertThat
import uz.hamkorbank.onboarding.core.json.body
import uz.hamkorbank.onboarding.models.response.ErrorResponse

/** HTTP-статус ответа. В сообщении об ошибке — тело ответа. */
fun Response.assertStatus(expected: Int): Response = also {
    assertThat(statusCode)
        .describedAs("HTTP-статус. Тело ответа: ${asString().take(1000)}")
        .isEqualTo(expected)
}

/** Ошибка вида {"code": "...", "message": "..."}: статус, код и (часть) сообщения. */
fun Response.assertError(status: Int, code: String? = null, messageContains: String? = null): ErrorResponse {
    assertStatus(status)
    val error = body<ErrorResponse>()
    code?.let {
        assertThat(error.code).describedAs("code в теле ошибки. Тело: ${asString()}").isEqualTo(it)
    }
    messageContains?.let {
        assertThat(error.message).describedAs("message в теле ошибки").containsIgnoringCase(it)
    }
    return error
}

/** Тело ответа содержит каждую из строк (где угодно: в code или message). */
fun Response.assertBodyContains(vararg parts: String): Response = also {
    val text = asString()
    parts.forEach { assertThat(text).describedAs("Тело ответа").contains(it) }
}

/** Проверка шага-предусловия: если шаг не прошёл, тест падает с понятным сообщением. */
fun Response.requireStep(status: Int, stepName: String): Response = also {
    assertThat(statusCode)
        .describedAs("Предусловие '$stepName' не выполнено: $statusCode вместо $status. Тело: ${asString().take(500)}")
        .isEqualTo(status)
}
