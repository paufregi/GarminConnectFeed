package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BodyScaleMeasurementDto(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("timeStamp")
    val timestamp: Long? = null,
    @SerialName("weight")
    val weight: Float? = null,
    @SerialName("bmi")
    val bmi: Float? = null,
    @SerialName("bodyfat")
    val bodyFat: Float? = null,
    @SerialName("visfat")
    val visceralFat: Float? = null,
    @SerialName("water")
    val water: Float? = null,
    @SerialName("muscle")
    val muscle: Float? = null,
    @SerialName("bone")
    val bone: Float? = null,
    @SerialName("bmr")
    val bmr: Int? = null,
    @SerialName("bodyage")
    val bodyAge: Int? = null,
)
