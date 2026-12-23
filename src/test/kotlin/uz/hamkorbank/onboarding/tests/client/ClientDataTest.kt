package uz.hamkorbank.onboarding.tests.client

import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import uz.hamkorbank.onboarding.assertions.assertStatus
import uz.hamkorbank.onboarding.core.Tags
import uz.hamkorbank.onboarding.core.config.Config
import uz.hamkorbank.onboarding.core.json.json
import uz.hamkorbank.onboarding.tests.BaseTest

/**
 * GET /individuals и GET /legal-entities/{tin} — данные клиента из iHamkor.
 * Формат ответа фронту в требованиях не описан (описаны только ответы iHamkor),
 * поэтому проверяем статус и что пришёл непустой JSON-объект.
 * Ветка 423 → окно OneID не автоматизируется: зависит от состояния iHamkor.
 */
@Tag(Tags.SMS)
@Feature("Данные клиента из iHamkor")
@DisplayName("GET /individuals, GET /legal-entities/{tin}")
class ClientDataTest : BaseTest() {

    @Test
    @DisplayName("individuals: после AML и OTP — 200, данные ИП")
    fun `individuals returns data`() {
        val session = newSession().passAmlAsIndividual().sendOtp().confirmOtp()
        val body = session.api.clientInfo.individuals().assertStatus(200).json()
        assertThat(body.isObject).describedAs("ответ — JSON-объект").isTrue()
        assertThat(body.size()).describedAs("количество полей").isPositive()
    }

    @Test
    @DisplayName("legal-entities/{tin}: после AML и OTP — 200, данные ЮЛ")
    fun `legal entity returns data`() {
        val tin = Config.Aml.legalCleanTin
        val session = newSession().passAmlAsLegal(tin).sendOtp().confirmOtp()
        val body = session.api.clientInfo.legalEntity(tin).assertStatus(200).json()
        assertThat(body.isObject).describedAs("ответ — JSON-объект").isTrue()
        assertThat(body.size()).describedAs("количество полей").isPositive()
    }
}
