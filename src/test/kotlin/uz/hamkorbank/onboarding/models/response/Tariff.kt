package uz.hamkorbank.onboarding.models.response

import com.fasterxml.jackson.annotation.JsonProperty

/** Элемент справочника tariffs. */
data class Tariff(
    val id: Int,
    val value: String?,
    @JsonProperty("tariff_plan_subscription_fee") val subscriptionFee: String?,
    @JsonProperty("cash_withdrawal_fee") val cashWithdrawalFee: String?,
)
