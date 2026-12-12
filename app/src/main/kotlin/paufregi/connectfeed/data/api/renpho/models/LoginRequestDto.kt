package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import paufregi.connectfeed.data.api.renpho.utils.RenphoDefaults
import java.util.Locale

@Serializable
data class LoginRequestDto(
    @SerialName("login")
    val login: LoginDto,
    @SerialName("questionnaire")
    val questionnaire: JsonObject = buildJsonObject { },
    @SerialName("bindingList")
    val bindingList: BindingListDto = BindingListDto(),
) {
    @Serializable
    data class LoginDto(
        @SerialName("email")
        val email: String,
        @SerialName("password")
        val password: String,
        @SerialName("appRevision")
        val appRevision: String = RenphoDefaults.APP_VERSION,
        @SerialName("platform")
        val platform: String = RenphoDefaults.PLATFORM,
        @SerialName("areaCode")
        val areaCode: String = Locale.getDefault().country.uppercase(),
        @SerialName("cellphoneType")
        val cellphoneType: String = "GarminConnectFeed",
        @SerialName("systemType")
        val systemType: String = "11",
    )

    @Serializable
    data class BindingListDto(
        @SerialName("deviceTypes")
        val deviceTypes: List<String> = RenphoDefaults.BODY_SCALE_DEVICE_TYPES
    )
}
