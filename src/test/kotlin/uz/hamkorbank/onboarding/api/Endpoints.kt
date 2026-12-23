package uz.hamkorbank.onboarding.api

/** Пути методов client-onboarding (относительно baseUrl). */
object Endpoints {
    // Авторизация / MyID
    const val DEV_TOKEN = "/dev/token"
    const val MYID_SESSION = "/myid/session"

    // Проверки
    const val CHECK_AML_JUR = "/check-aml-jur"
    const val OTP_SEND = "/otp/send"
    const val OTP_CHECK = "/otp/check"
    const val INDIVIDUALS = "/individuals"
    const val LEGAL_ENTITY = "/legal-entities/{tin}"

    // Карточка клиента
    const val CLIENT_CREATE = "/client/create"

    // Справочники
    const val DICTIONARY = "/dictionary/{name}"
}
