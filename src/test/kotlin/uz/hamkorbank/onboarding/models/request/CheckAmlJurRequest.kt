package uz.hamkorbank.onboarding.models.request

/**
 * POST /check-aml-jur
 *   ИП: {requestId, clientType: INDIVIDUAL_ENTREPRENEUR}  — проверяется ПИНФЛ из токена
 *   ЮЛ: {requestId, clientType: LEGAL_ENTITY, tin}         — проверяется ИНН
 * Поля nullable, чтобы в негативных тестах их можно было не передавать.
 */
data class CheckAmlJurRequest(
    val requestId: String?,
    val clientType: String?,
    val tin: String? = null,
)
