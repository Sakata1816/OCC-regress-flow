package uz.hamkorbank.onboarding.models.response

import com.fasterxml.jackson.annotation.JsonProperty

/** Элемент справочника filials. */
data class Filial(
    val id: String,
    val name: String?,
    val mfo: String?,
    @JsonProperty("bxm_code") val bxmCode: String?,
    @JsonProperty("region_type") val region: String?,
    val phone: String?,
)
