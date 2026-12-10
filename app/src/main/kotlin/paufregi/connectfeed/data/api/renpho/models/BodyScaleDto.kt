package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BodyScaleDto(
    val id: Long? = null,
    val timeStamp: Long? = null,
    val localCreatedAt: String? = null,
    val timeZone: String? = null,
    val scaleName: String? = null,
    val weight: Double? = null,
    val weightUnit: Int? = null,
    @SerialName("bodyfat") val bodyFat: Double? = null,
    val water: Double? = null,
    val bmr: Int? = null,
    @SerialName("bodyage") val bodyAge: Int? = null,
    val muscle: Double? = null,
    val bone: Double? = null,
    @SerialName("subfat") val subFat: Double? = null,
    @SerialName("visfat") val visceralFat: Double? = null,
    val bmi: Double? = null,
    val sinew: Double? = null,
    val protein: Double? = null,
    val fatFreeWeight: Double? = null,
    val heartRate: Int? = null,
    val cardiacIndex: Double? = null,
    val subUserId: Long? = null,
    @SerialName("bUserId") val userId: Long? = null,
)
