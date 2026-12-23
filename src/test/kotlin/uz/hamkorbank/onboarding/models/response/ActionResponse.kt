package uz.hamkorbank.onboarding.models.response

/**
 * Ответ-обёртка шлюза: {"success": false, "result": {"actionType": "MUST_UPDATE", "code": 10101, "message": "..."}}
 * actionType: MUST_UPDATE, MISSING_REQUIRED_HEADER, ...
 */
data class ActionResponse(
    val success: Boolean?,
    val result: Result?,
) {
    data class Result(
        val actionType: String?,
        val code: Int?,
        val message: String?,
    )
}
