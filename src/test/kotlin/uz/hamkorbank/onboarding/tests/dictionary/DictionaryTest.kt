package uz.hamkorbank.onboarding.tests.dictionary

import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import uz.hamkorbank.onboarding.api.DictionaryApi.Dictionary
import uz.hamkorbank.onboarding.api.OnboardingApi
import uz.hamkorbank.onboarding.assertions.Patterns
import uz.hamkorbank.onboarding.assertions.assertStatus
import uz.hamkorbank.onboarding.core.config.Config
import uz.hamkorbank.onboarding.core.http.RequestOptions
import uz.hamkorbank.onboarding.core.json.body
import uz.hamkorbank.onboarding.core.json.json
import uz.hamkorbank.onboarding.models.response.ActionResponse
import uz.hamkorbank.onboarding.models.response.DictionaryItem
import uz.hamkorbank.onboarding.models.response.Filial
import uz.hamkorbank.onboarding.models.response.Tariff
import uz.hamkorbank.onboarding.tests.BaseTest

@Feature("Справочники")
@DisplayName("GET /dictionary/*")
class DictionaryTest : BaseTest() {

    @ParameterizedTest(name = "{0}: 200 и непустой список")
    @EnumSource(Dictionary::class)
    @DisplayName("Справочник возвращает непустой список")
    fun `dictionary returns non-empty list`(dictionary: Dictionary) {
        val body = publicApi.dictionaries.get(dictionary).assertStatus(200).json()
        assertThat(body.isArray).describedAs("ответ — массив").isTrue()
        assertThat(body.size()).describedAs("количество элементов").isPositive()
    }

    @ParameterizedTest(name = "{0}: id уникальны, value заполнено")
    @EnumSource(value = Dictionary::class, names = ["INCOME_SOURCES", "USAGE_PURPOSES"])
    @DisplayName("Простые справочники: id и value")
    fun `simple dictionary items are valid`(dictionary: Dictionary) {
        val items = publicApi.dictionaries.get(dictionary).assertStatus(200).body<List<DictionaryItem>>()
        assertThat(items.map { it.id }).doesNotHaveDuplicates()
        assertThat(items).allSatisfy { assertThat(it.value).isNotBlank() }
    }

    @Test
    @DisplayName("tariffs: id уникальны, есть тариф из конфига (используется в client/create)")
    fun `tariffs contain configured tariff`() {
        val tariffs = publicApi.dictionaries.get(Dictionary.TARIFFS).assertStatus(200).body<List<Tariff>>()
        assertThat(tariffs.map { it.id }).doesNotHaveDuplicates().contains(Config.Client.tariffId)
        assertThat(tariffs).allSatisfy { assertThat(it.value).isNotBlank() }
    }

    @Test
    @DisplayName("filials: id в формате UUID, есть филиал из конфига (используется в client/create)")
    fun `filials have uuid ids`() {
        val filials = publicApi.dictionaries.get(Dictionary.FILIALS).assertStatus(200).body<List<Filial>>()
        assertThat(filials).allSatisfy {
            assertThat(it.id).matches(Patterns.UUID)
            assertThat(it.name).isNotBlank()
        }
        assertThat(filials.map { it.id }).doesNotHaveDuplicates().contains(Config.Client.filialId)
    }

    @Test
    @DisplayName("без обязательного заголовка X-Device-Type — 400 MISSING_REQUIRED_HEADER")
    fun `missing device type header`() {
        val api = OnboardingApi(options = RequestOptions(skipHeaders = setOf("X-Device-Type")))
        val result = api.dictionaries.get(Dictionary.TARIFFS).assertStatus(400).body<ActionResponse>().result
        assertThat(result?.actionType).isEqualTo("MISSING_REQUIRED_HEADER")
        assertThat(result?.message).contains("X-Device-Type")
    }
}
