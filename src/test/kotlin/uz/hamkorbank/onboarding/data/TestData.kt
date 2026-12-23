package uz.hamkorbank.onboarding.data

import uz.hamkorbank.onboarding.core.config.Config
import uz.hamkorbank.onboarding.models.request.CheckAmlJurRequest
import uz.hamkorbank.onboarding.models.request.ClientCreateRequest
import uz.hamkorbank.onboarding.models.request.ClientType
import uz.hamkorbank.onboarding.models.request.OtpCheckRequest
import uz.hamkorbank.onboarding.models.request.OtpSendRequest
import java.util.UUID

/**
 * Фабрика валидных запросов. Негативные варианты получаются через copy():
 *   TestData.clientCreate().copy(expectedTurnover = 0)
 */
object TestData {

    fun uuid(): String = UUID.randomUUID().toString()

    /** Тело dev/token из testdata/dev-token-request.json. */
    val devTokenRequest: String get() = Config.devTokenRequestFile.readText()

    // ---------- AML ----------

    fun amlIndividual() = CheckAmlJurRequest(
        requestId = uuid(),
        clientType = ClientType.INDIVIDUAL_ENTREPRENEUR.name,
    )

    fun amlLegal(tin: String = Config.Aml.legalCleanTin) = CheckAmlJurRequest(
        requestId = uuid(),
        clientType = ClientType.LEGAL_ENTITY.name,
        tin = tin,
    )

    // ---------- OTP ----------

    fun otpSend(phone: Long? = Config.Otp.phone) = OtpSendRequest(
        phone = phone,
        geoLocation = Config.Otp.geoLocation,
    )

    fun otpCheck(code: String? = Config.Otp.code) = OtpCheckRequest(otpCode = code)

    /** Заведомо неверный код (отличается от otp.code). */
    val wrongOtpCode: String get() = if (Config.Otp.code == "000000") "111111" else "000000"

    // ---------- client/create ----------

    fun clientCreate(signature: String? = Signatures.validPng) = ClientCreateRequest(
        requestId = uuid(),
        secretWord = Config.Client.secretWord,
        expectedTurnover = Config.Client.expectedTurnover,
        tariffId = Config.Client.tariffId,
        filialId = Config.Client.filialId,
        sourceOfFunds = "Выручка от предпринимательской деятельности",
        purposeOfFunds = "Расчеты с поставщиками и подрядчиками",
        signature = signature,
    )
}
