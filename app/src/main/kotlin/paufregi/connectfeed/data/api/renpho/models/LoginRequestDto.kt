package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.Serializable
import paufregi.connectfeed.data.api.renpho.RenphoAuth

@Serializable
data object EmptyRequestDto

@Serializable
data class LoginRequestDto(
    val login: LoginDto,
    val questionnaire: EmptyRequestDto = EmptyRequestDto,
    val bindingList: BindingRequestDto = BindingRequestDto(),
)

@Serializable
data class LoginDto(
    val email: String,
    val password: String,
    val areaCode: String = "US",
    val appRevision: String = RenphoAuth.APP_VERSION,
    val cellphoneType: String = "GarminRenphoSync",
    val systemType: String = "11",
    val platform: String = RenphoAuth.PLATFORM,
)

@Serializable
data class BindingRequestDto(
    val deviceTypes: List<String> = listOf(
        "00002", "00003", "00007", "00008", "00009",
        "00016", "00026", "00034", "00038", "00051",
    ),
)
