package paufregi.connectfeed.data.api.renpho

import kotlinx.serialization.json.buildJsonObject
import paufregi.connectfeed.data.api.renpho.models.BindingListDto
import paufregi.connectfeed.data.api.renpho.models.LoginDto
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto

internal object RenphoDefaults {
    val bodyScaleDeviceTypes = listOf(
        "00002",
        "00003",
        "00034",
        "00051",
        "00038",
        "00007",
        "00008",
        "00009",
        "00026",
        "00016",
    )

    fun loginRequest(
        username: String,
        password: String,
        appVersion: String,
        platform: String,
    ): LoginRequestDto = LoginRequestDto(
        questionnaire = buildJsonObject { },
        login = LoginDto(
            email = username,
            password = password,
            appRevision = appVersion,
            platform = platform,
        ),
        bindingList = BindingListDto(bodyScaleDeviceTypes),
    )
}
