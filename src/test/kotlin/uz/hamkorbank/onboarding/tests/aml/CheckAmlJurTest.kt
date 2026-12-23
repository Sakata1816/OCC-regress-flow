package uz.hamkorbank.onboarding.tests.aml

import io.qameta.allure.Feature
import io.qameta.allure.Story
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import uz.hamkorbank.onboarding.assertions.assertError
import uz.hamkorbank.onboarding.assertions.assertStatus
import uz.hamkorbank.onboarding.core.config.Config
import uz.hamkorbank.onboarding.data.TestData
import uz.hamkorbank.onboarding.tests.BaseTest

/**
 * POST /check-aml-jur — один метод для ИП и ЮЛ, отличается тело запроса.
 * Бэкенд вызывает ABS GET /esbaml/is-in-blacklist-jur:
 *   400 code -5 «не найден»  → клиента нет в чёрном списке → проверка пройдена
 *   200 + совпадение          → проверка не пройдена
 */
@Feature("POST /check-aml-jur")
@DisplayName("POST /check-aml-jur")
class CheckAmlJurTest : BaseTest() {

    @Nested
    @Story("Ветка ИП")
    @DisplayName("Ветка ИП")
    inner class Individual {

        @Test
        @DisplayName("клиента нет в чёрном списке — 200")
        fun `individual passes aml`() {
            newSession().api.aml.checkAmlJur(TestData.amlIndividual()).assertStatus(200)
        }

        @Test
        @DisplayName("без requestId — 400 INVALID_REQUEST")
        fun `individual without request id`() {
            newSession().api.aml.checkAmlJur(TestData.amlIndividual().copy(requestId = null))
                .assertError(400, "INVALID_REQUEST")
        }
    }

    @Nested
    @Story("Ветка ЮЛ")
    @DisplayName("Ветка ЮЛ")
    inner class Legal {

        @Test
        @DisplayName("ИНН не в чёрном списке — 200")
        fun `legal entity passes aml`() {
            newSession().api.aml.checkAmlJur(TestData.amlLegal(Config.Aml.legalCleanTin)).assertStatus(200)
        }

        @Test
        @DisplayName("ИНН, на котором AML не проходит — 417")
        fun `legal entity fails aml`() {
            newSession().api.aml.checkAmlJur(TestData.amlLegal(Config.Aml.legalBlockedTin)).assertStatus(417)
        }

        @Test
        @DisplayName("без tin — 400 INVALID_REQUEST")
        fun `legal entity without tin`() {
            newSession().api.aml.checkAmlJur(TestData.amlLegal().copy(tin = null))
                .assertError(400, "INVALID_REQUEST")
        }

        @ParameterizedTest(name = "tin = \"{0}\" — 417 (ABS: innPin пустой / неверный формат)")
        @ValueSource(strings = ["", "abc", "12345"])
        @DisplayName("Невалидный tin")
        fun `legal entity with invalid tin`(tin: String) {
            newSession().api.aml.checkAmlJur(TestData.amlLegal(tin)).assertStatus(417)
        }
    }

    @Nested
    @Story("Валидация запроса")
    @DisplayName("Валидация запроса")
    inner class Validation {

        @Test
        @DisplayName("пустое тело — 400 INVALID_REQUEST")
        fun `empty body`() {
            newSession().api.aml.checkAmlJur("{}").assertError(400, "INVALID_REQUEST")
        }

        @Test
        @DisplayName("без clientType — 400 INVALID_REQUEST")
        fun `without client type`() {
            newSession().api.aml.checkAmlJur(TestData.amlIndividual().copy(clientType = null))
                .assertError(400, "INVALID_REQUEST")
        }

        @ParameterizedTest(name = "clientType = \"{0}\" — 400 INVALID_REQUEST")
        @ValueSource(strings = ["UNKNOWN", "individual_entrepreneur", ""])
        @DisplayName("Неизвестный clientType")
        fun `unknown client type`(clientType: String) {
            newSession().api.aml.checkAmlJur(TestData.amlIndividual().copy(clientType = clientType))
                .assertError(400, "INVALID_REQUEST")
        }
    }
}
