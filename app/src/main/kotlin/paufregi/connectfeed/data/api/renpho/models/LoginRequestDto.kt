package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class LoginRequestDto(
    @SerialName("questionnaire")
    val questionnaire: JsonObject,
    @SerialName("login")
    val login: LoginDto,
    @SerialName("bindingList")
    val bindingList: BindingListDto,
)

@Serializable
data class LoginDto(
    @SerialName("email")
    val email: String,
    @SerialName("password")
    val password: String,
    @SerialName("areaCode")
    val areaCode: String = "US",
    @SerialName("appRevision")
    val appRevision: String,
    @SerialName("cellphoneType")
    val cellphoneType: String = "GarminConnectFeed",
    @SerialName("systemType")
    val systemType: String = "11",
    @SerialName("platform")
    val platform: String,
)

@Serializable
data class BindingListDto(
    @SerialName("deviceTypes")
    val deviceTypes: List<String>,
)
