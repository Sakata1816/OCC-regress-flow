package uz.hamkorbank.onboarding.core.http

/**
 * Изменения заголовков для конкретного клиента API — нужны в негативных тестах.
 *  extraHeaders — добавить или переопределить заголовки
 *  skipHeaders  — не отправлять заголовки из config.properties (например, X-Device-Type)
 */
data class RequestOptions(
    val extraHeaders: Map<String, String> = emptyMap(),
    val skipHeaders: Set<String> = emptySet(),
)
