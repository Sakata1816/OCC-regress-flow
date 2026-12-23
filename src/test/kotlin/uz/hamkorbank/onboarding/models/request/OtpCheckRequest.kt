package uz.hamkorbank.onboarding.models.request

/** POST /otp/check */
data class OtpCheckRequest(
    val otpCode: String?,
)
