package uz.hamkorbank.onboarding.models.request

/**
 * POST /client/create
 * expectedTurnover — Any?, чтобы в негативных тестах передавать 0, -1, 1.5, "abc".
 * signature — образец подписи: PNG с прозрачным фоном, base64 без префикса, ≤ 5 МБ (BR-02 v1.2).
 */
data class ClientCreateRequest(
    val requestId: String?,
    val secretWord: String?,
    val expectedTurnover: Any?,
    val tariffId: Int?,
    val filialId: String?,
    val sourceOfFunds: String?,
    val purposeOfFunds: String?,
    val signature: String?,
)
