package uz.hamkorbank.onboarding.models.request

/** POST /otp/send */
data class OtpSendRequest(
    val phone: Long?,          // 998XXXXXXXXX
    val geoLocation: String?,  // "41.2995, 69.2401"
)
