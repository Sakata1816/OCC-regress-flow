package uz.hamkorbank.onboarding.models.response

/** Ошибка бэкенда: {"code": "INVALID_REQUEST", "message": "..."} */
data class ErrorResponse(
    val code: String?,
    val message: String?,
)
