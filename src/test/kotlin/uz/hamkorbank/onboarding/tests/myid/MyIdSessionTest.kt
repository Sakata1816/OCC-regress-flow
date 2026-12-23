package uz.hamkorbank.onboarding.tests.myid

import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import uz.hamkorbank.onboarding.assertions.Patterns
import uz.hamkorbank.onboarding.assertions.assertStatus
import uz.hamkorbank.onboarding.core.json.body
import uz.hamkorbank.onboarding.models.response.MyIdSessionResponse
import uz.hamkorbank.onboarding.tests.BaseTest

/**
 * GET /myid/session: бэкенд получает access_token у MyID и создаёт SDK-сессию.
 * Требование: session_id в формате uuid4 (фронту приходит как sessionId).
 * myid/identification-status не тестируется — работает только из мобильного MyID SDK.
 */
@Feature("MyID")
@DisplayName("GET /myid/session")
class MyIdSessionTest : BaseTest() {

    @Test
    @DisplayName("200, sessionId в формате UUID v4")
    fun `session id is uuid v4`() {
        val sessionId = publicApi.myId.session().assertStatus(200).body<MyIdSessionResponse>().sessionId
        assertThat(sessionId).matches(Patterns.UUID_V4)
    }

    @Test
    @DisplayName("каждый вызов создаёт новую сессию")
    fun `session id is unique per call`() {
        val first = publicApi.myId.session().assertStatus(200).body<MyIdSessionResponse>().sessionId
        val second = publicApi.myId.session().assertStatus(200).body<MyIdSessionResponse>().sessionId
        assertThat(first).isNotEqualTo(second)
    }
}
