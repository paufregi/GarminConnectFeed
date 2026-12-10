package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import org.junit.Test
import paufregi.connectfeed.core.utils.toResult
import paufregi.connectfeed.data.api.renpho.interceptors.AuthInterceptor
import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.models.BindingListDto
import paufregi.connectfeed.data.api.renpho.models.LoginDto
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.renpho.models.QueryMeasurementDataRequestDto
import paufregi.connectfeed.data.repository.AuthRepository
import java.io.File

class RenphoFixtureGeneratorTest {

    @Test
    fun `generate renpho helper fixtures`() = runTest {
        val username = requiredEnv("RENPHO_USERNAME")
        val password = requiredEnv("RENPHO_PASSWORD")
        val encryptionSecret = requiredEnv("RENPHO_ENCRYPTION_SECRET")
        val appVersion = System.getenv("RENPHO_APP_VERSION") ?: "6.6.0-GarminSync"
        val platform = System.getenv("RENPHO_PLATFORM") ?: "android-GarminSync"

        val interceptor = EncryptionInterceptor(encryptionSecret)
        val authApi = RenphoAuth.client(RenphoAuth.BASE_URL, interceptor)
        val tokenFlow = MutableStateFlow<paufregi.connectfeed.data.api.renpho.models.AuthTokenDto?>(null)
        val authRepository = mockk<AuthRepository>()
        every { authRepository.getRenphoToken() } returns tokenFlow
        val authHeaderInterceptor = AuthInterceptor(authRepository, authApi, appVersion, platform)
        val renphoApi = Renpho.client(Renpho.BASE_URL, authHeaderInterceptor, interceptor)

        val login = authApi.login(
            request = LoginRequestDto(
                questionnaire = buildJsonObject { },
                login = LoginDto(
                    email = username,
                    password = password,
                    appRevision = appVersion,
                    platform = platform,
                ),
                bindingList = BindingListDto(DEFAULT_BODY_SCALE_DEVICE_TYPES),
            ),
            appVersion = appVersion,
            platform = platform,
        ).toResult().getOrThrow()

        val loginUser = requireNotNull(login.login) { "Renpho login returned no user info" }
        val tokenTime = authApi.getTokenTime(
            token = loginUser.token,
            userId = loginUser.id,
            appVersion = appVersion,
        ).toResult().getOrThrow()
        tokenFlow.value = paufregi.connectfeed.data.api.renpho.models.AuthTokenDto(
            token = loginUser.token,
            userId = loginUser.id,
            expiresAt = tokenTime.expiresAt?.toEpochMilliseconds() ?: Long.MAX_VALUE,
        )

        val deviceInfo = renphoApi.getDeviceInfo().toResult().getOrThrow()

        val selectedScale = deviceInfo.scale.firstOrNull { loginUser.id in it.userIds }
            ?: deviceInfo.scale.firstOrNull()
            ?: error("No Renpho scale table found in device info")

        val firstPageMeasurements = renphoApi.queryMeasurementData(
            request = QueryMeasurementDataRequestDto(
                pageNum = 1,
                pageSize = 50,
                userIds = listOf(loginUser.id.toString()),
                tableName = selectedScale.tableName,
            ),
        ).toResult(emptyList()).getOrThrow()

        assertThat(tokenTime.userId).isEqualTo(loginUser.id)
        assertThat(deviceInfo.scale).isNotEmpty()

        val outputFile = resolveRenphoHelperPath()
        outputFile.parentFile?.mkdirs()
        outputFile.writeText(
            buildString {
                appendLine("package paufregi.connectfeed")
                appendLine()
                appendLine("val renphoLoginJson = ${tripleQuoted(prettyJson.encodeToString(login.copy(login = loginUser.copy(token = "<redacted>"))))}")
                appendLine()
                appendLine("val renphoTokenTimeJson = ${tripleQuoted(prettyJson.encodeToString(tokenTime))}")
                appendLine()
                appendLine("val renphoDeviceInfoJson = ${tripleQuoted(prettyJson.encodeToString(deviceInfo))}")
                appendLine()
                appendLine("val renphoMeasurementsPage1Json = ${tripleQuoted(prettyJson.encodeToString(firstPageMeasurements))}")
            }
        )
    }

    private fun requiredEnv(key: String): String =
        System.getenv(key)?.takeIf { it.isNotBlank() }
            ?: error("Missing required environment variable: $key")

    private fun resolveRenphoHelperPath(): File {
        val moduleRelative = File("src/testFixtures/kotlin/paufregi/connectfeed/RenphoHelper.kt")
        if (moduleRelative.parentFile?.exists() == true) {
            return moduleRelative
        }

        return File("app/src/testFixtures/kotlin/paufregi/connectfeed/RenphoHelper.kt")
    }

    private fun tripleQuoted(value: String): String =
        "\"\"\"\n${value.trim()}\n\"\"\".trimIndent()"

    private companion object {
        private val prettyJson = Json {
            prettyPrint = true
            explicitNulls = false
        }

        private val DEFAULT_BODY_SCALE_DEVICE_TYPES = listOf(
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
    }
}
