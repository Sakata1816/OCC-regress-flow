package uz.hamkorbank.onboarding.tests.client

import io.qameta.allure.Feature
import io.qameta.allure.Story
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.NullSource
import org.junit.jupiter.params.provider.ValueSource
import uz.hamkorbank.onboarding.assertions.assertBodyContains
import uz.hamkorbank.onboarding.assertions.assertStatus
import uz.hamkorbank.onboarding.core.Tags
import uz.hamkorbank.onboarding.data.Signatures
import uz.hamkorbank.onboarding.data.TestData
import uz.hamkorbank.onboarding.models.request.ClientCreateRequest
import uz.hamkorbank.onboarding.steps.OnboardingSession
import uz.hamkorbank.onboarding.tests.BaseTest

/**
 * POST /client/create — Шаг 0 (до генерации PDF и любых записей):
 *  - signature отсутствует или пустое                      → 417 INCOMPLETE_IABS_PAYLOAD
 *  - signature не base64 / не PNG / больше 5 МБ            → 417 rSIGNATURE_DATA_INVALID
 *  - expectedTurnover не положительное целое,
 *    sourceOfFunds / purposeOfFunds пустые после trim      → 417 INCOMPLETE_IABS_PAYLOAD с именами полей
 *
 * Одна сессия (1 SMS) на весь класс: ошибки шага 0 не должны менять состояние.
 * Если валидация на бэкенде НЕ реализована, запрос пойдёт дальше и может создать клиента.
 */
@Tag(Tags.SMS)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Feature("POST /client/create")
@Story("Шаг 0: валидация запроса")
@DisplayName("POST /client/create — валидация (шаг 0)")
class ClientCreateValidationTest : BaseTest() {

    private lateinit var session: OnboardingSession

    @BeforeAll
    fun prepareSession() {
        session = OnboardingSession.individualReadyForCreate()
    }

    private fun create(request: ClientCreateRequest) = session.api.client.create(request)

    // ---------- signature ----------

    @ParameterizedTest(name = "signature = \"{0}\" — 417 INCOMPLETE_IABS_PAYLOAD")
    @NullSource
    @ValueSource(strings = ["", "   "])
    @DisplayName("signature отсутствует или пустая")
    fun `signature missing or empty`(signature: String?) {
        create(TestData.clientCreate(signature = signature))
            .assertStatus(417)
            .assertBodyContains("INCOMPLETE_IABS_PAYLOAD")
    }

    @ParameterizedTest(name = "signature: {0} — 417 SIGNATURE_DATA_INVALID")
    @MethodSource("invalidSignatures")
    @DisplayName("signature невалидная")
    fun `signature invalid`(case: String, signature: String) {
        create(TestData.clientCreate(signature = signature))
            .assertStatus(417)
            .assertBodyContains("SIGNATURE_DATA_INVALID")
    }

    // ---------- identificationData ----------

    @ParameterizedTest(name = "expectedTurnover = {0} — 417 INCOMPLETE_IABS_PAYLOAD")
    @MethodSource("invalidTurnovers")
    @DisplayName("expectedTurnover не положительное целое")
    fun `expected turnover not positive integer`(turnover: Any?) {
        create(TestData.clientCreate().copy(expectedTurnover = turnover))
            .assertStatus(417)
            .assertBodyContains("INCOMPLETE_IABS_PAYLOAD", "expectedTurnover")
    }

    @ParameterizedTest(name = "sourceOfFunds = \"{0}\" — 417 INCOMPLETE_IABS_PAYLOAD")
    @NullSource
    @ValueSource(strings = ["", "   "])
    @DisplayName("sourceOfFunds пустое")
    fun `source of funds blank`(value: String?) {
        create(TestData.clientCreate().copy(sourceOfFunds = value))
            .assertStatus(417)
            .assertBodyContains("INCOMPLETE_IABS_PAYLOAD", "sourceOfFunds")
    }

    @ParameterizedTest(name = "purposeOfFunds = \"{0}\" — 417 INCOMPLETE_IABS_PAYLOAD")
    @NullSource
    @ValueSource(strings = ["", "   "])
    @DisplayName("purposeOfFunds пустое")
    fun `purpose of funds blank`(value: String?) {
        create(TestData.clientCreate().copy(purposeOfFunds = value))
            .assertStatus(417)
            .assertBodyContains("INCOMPLETE_IABS_PAYLOAD", "purposeOfFunds")
    }

    @Test
    @DisplayName("пустые sourceOfFunds и purposeOfFunds — в ошибке перечислены оба поля")
    fun `several fields missing are all listed`() {
        create(TestData.clientCreate().copy(sourceOfFunds = " ", purposeOfFunds = ""))
            .assertStatus(417)
            .assertBodyContains("INCOMPLETE_IABS_PAYLOAD", "sourceOfFunds", "purposeOfFunds")
    }

    @Test
    @DisplayName("подпись проверяется первой: невалидная подпись + пустые поля — SIGNATURE_DATA_INVALID")
    fun `signature is checked before other fields`() {
        create(TestData.clientCreate(signature = Signatures.NOT_BASE64).copy(sourceOfFunds = ""))
            .assertStatus(417)
            .assertBodyContains("SIGNATURE_DATA_INVALID")
    }

    companion object {
        @JvmStatic
        fun invalidSignatures(): List<Arguments> = listOf(
            Arguments.of("не base64", Signatures.NOT_BASE64),
            Arguments.of("base64, но не картинка", Signatures.base64OfText),
            Arguments.of("JPEG вместо PNG", Signatures.jpeg),
            Arguments.of("PNG больше 5 МБ", Signatures.pngOver5Mb),
            Arguments.of("PNG с префиксом data:image/png;base64,", Signatures.pngWithDataUriPrefix),
        )

        @JvmStatic
        fun invalidTurnovers(): List<Any?> = listOf(null, 0, -1, 1.5, "abc")
    }
}
