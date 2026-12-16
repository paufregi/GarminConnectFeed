package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import okhttp3.Headers.Companion.toHeaders
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Test
import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.models.BodyCompositionScaleCountResponseDto
import paufregi.connectfeed.data.api.renpho.models.BindingListDto
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.GetDeviceInfoResponseDto
import paufregi.connectfeed.data.api.renpho.models.LoginDto
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.renpho.models.LoginResponseDto
import paufregi.connectfeed.data.api.renpho.models.QueryMeasurementDataRequestDto
import paufregi.connectfeed.data.api.renpho.models.TokenTimeDto
import java.io.File
import kotlin.math.max

class RenphoFixtureGeneratorTest {

    @Test
    fun `generate renpho raw json fixtures`() = runTest {
        val username = requiredEnv("RENPHO_USERNAME")
        val password = requiredEnv("RENPHO_PASSWORD")
        val encryptionSecret = requiredEnv("RENPHO_ENCRYPTION_SECRET")
        val appVersion = System.getenv("RENPHO_APP_VERSION") ?: "6.6.0-GarminSync"
        val platform = System.getenv("RENPHO_PLATFORM") ?: "android-GarminSync"

        val client = OkHttpClient.Builder()
            .addInterceptor(EncryptionInterceptor(encryptionSecret))
            .build()

        val baseUrl = Renpho.BASE_URL.trimEnd('/')
        val loginRaw = postEncrypted(
            client = client,
            url = "$baseUrl/renpho-aggregation/user/login",
            payload = compactJson.encodeToString(
                LoginRequestDto(
                    questionnaire = buildJsonObject { },
                    login = LoginDto(
                        email = username,
                        password = password,
                        appRevision = appVersion,
                        platform = platform,
                    ),
                    bindingList = BindingListDto(DEFAULT_BODY_SCALE_DEVICE_TYPES),
                ),
            ),
            headers = mapOf(
                "appVersion" to appVersion,
                "platform" to platform,
            ),
        )
        val login = compactJson.decodeFromString(LoginResponseDto.serializer(), loginRaw)
        val loginUser = requireNotNull(login.login) { "Renpho login returned no user info" }
        val loginToken = loginUser.token?.takeIf { it.isNotBlank() }
            ?: error("Renpho login returned empty token")

        val tokenTimeRaw = postEncrypted(
            client = client,
            url = "$baseUrl/RenphoHealth/app/sync/getTokenTime",
            payload = compactJson.encodeToString(EmptyRequestDto),
            headers = mapOf(
                "token" to loginToken,
                "userId" to loginUser.id.toString(),
                "appVersion" to appVersion,
                "platform" to platform,
            ),
        )
        val tokenTime = compactJson.decodeFromString(TokenTimeDto.serializer(), tokenTimeRaw)

        val authedHeaders = mapOf(
            "token" to loginToken,
            "userId" to loginUser.id.toString(),
            "appVersion" to appVersion,
            "platform" to platform,
        )

        val deviceInfoRaw = postEncrypted(
            client = client,
            url = "$baseUrl/renpho-aggregation/device/count",
            payload = "",
            headers = authedHeaders,
        )
        val deviceInfo = compactJson.decodeFromString(GetDeviceInfoResponseDto.serializer(), deviceInfoRaw)

        val familyMembersRaw = postEncrypted(
            client = client,
            url = "$baseUrl/RenphoHealth/centerUser/queryFamilyMemberList",
            payload = compactJson.encodeToString(EmptyRequestDto),
            headers = authedHeaders,
        )

        val bodyCompositionScaleCountRaw = postEncrypted(
            client = client,
            url = "$baseUrl/RenphoHealth/scale/bodyCompositionScaleCount",
            payload = compactJson.encodeToString(EmptyRequestDto),
            headers = authedHeaders,
        )
        val bodyCompositionScaleCount = compactJson.decodeFromString(
            BodyCompositionScaleCountResponseDto.serializer(),
            bodyCompositionScaleCountRaw,
        )

        val selectedScale = deviceInfo.scale.firstOrNull { loginUser.id in it.userIds }
            ?: deviceInfo.scale.firstOrNull()
            ?: error("No Renpho scale table found in device info")

        val bodyCompositionTableName = bodyCompositionScaleCount.scale
            .firstOrNull { loginUser.id in it.userIds && !it.tableName.isNullOrBlank() }
            ?.tableName
            ?: bodyCompositionScaleCount.scale
                .firstOrNull { !it.tableName.isNullOrBlank() }
                ?.tableName
            ?: selectedScale.tableName

        val bodyCompositionMeasurementsPage1Raw = postEncrypted(
            client = client,
            url = "$baseUrl/RenphoHealth/scale/queryBodyCompositionMeasureData",
            payload = compactJson.encodeToString(
                QueryMeasurementDataRequestDto(
                    pageNum = 1,
                    pageSize = 50,
                    userIds = listOf(loginUser.id.toString()),
                    tableName = bodyCompositionTableName,
                ),
            ),
            headers = authedHeaders,
        )

        assertThat(tokenTime.userId).isEqualTo(loginUser.id)
        assertThat(deviceInfo.scale).isNotEmpty()

        val scriptDir = resolveScriptDir()
        scriptDir.mkdirs()
        val allMeasurementsPages = fetchAllMeasurementPages(
            client = client,
            url = "$baseUrl/RenphoHealth/scale/queryAllMeasureDataList",
            headers = authedHeaders,
            userId = loginUser.id,
            tableName = selectedScale.tableName,
            outputDir = File(scriptDir, "allMeasurementPages"),
            pageSize = 100,
        )

        writeRawJson(scriptDir, "login", loginRaw)
        writeRawJson(scriptDir, "getTokenTime", tokenTimeRaw)
        writeRawJson(scriptDir, "getDeviceInfo", deviceInfoRaw)
        writeRawJson(scriptDir, "queryFamilyMemberList", familyMembersRaw)
        writeRawJson(scriptDir, "bodyCompositionScaleCount", bodyCompositionScaleCountRaw)
        writeRawJson(
            scriptDir,
            "queryAllMeasureDataList",
            allMeasurementsPages.firstOrNull() ?: "[]",
        )
        writeRawJson(scriptDir, "queryBodyCompositionMeasureData", bodyCompositionMeasurementsPage1Raw)
    }

    private fun fetchAllMeasurementPages(
        client: OkHttpClient,
        url: String,
        headers: Map<String, String>,
        userId: Long,
        tableName: String,
        outputDir: File,
        pageSize: Int,
    ): List<String> {
        outputDir.mkdirs()
        outputDir.listFiles()?.forEach { file -> if (file.isFile) file.delete() }

        val pages = mutableListOf<String>()
        val callDurationsMs = mutableListOf<Long>()
        var pageNum = 1
        val totalStart = System.nanoTime()

        while (true) {
            val payload = compactJson.encodeToString(
                QueryMeasurementDataRequestDto(
                    pageNum = pageNum,
                    pageSize = pageSize,
                    userIds = listOf(userId.toString()),
                    tableName = tableName,
                )
            )
            val callStart = System.nanoTime()
            val rawPage = postEncrypted(
                client = client,
                url = url,
                payload = payload,
                headers = headers,
            )
            val elapsedMs = nanosToMillis(System.nanoTime() - callStart)
            callDurationsMs += elapsedMs

            val rowCount = compactJson.parseToJsonElement(rawPage).let { element ->
                when {
                    element is kotlinx.serialization.json.JsonArray -> element.size
                    element is kotlinx.serialization.json.JsonObject ->
                        element["list"]?.jsonArray?.size ?: element["data"]?.jsonArray?.size ?: 0
                    else -> 0
                }
            }

            if (rowCount == 0) {
                break
            }

            pages += rawPage
            File(outputDir, "page-${pageNum.toString().padStart(4, '0')}.json")
                .writeText("${rawPage.trim()}\n")
            pageNum++
        }

        val totalMs = nanosToMillis(System.nanoTime() - totalStart)
        File(outputDir, "info.txt").writeText(
            buildString {
                appendLine("api=queryAllMeasureDataList")
                appendLine("tableName=$tableName")
                appendLine("userId=$userId")
                appendLine("calls=${callDurationsMs.size}")
                appendLine("pagesSaved=${pages.size}")
                appendLine("totalMs=$totalMs")
                appendLine()
                appendLine("perCallMs:")
                callDurationsMs.forEachIndexed { index, ms ->
                    appendLine("call${index + 1}=$ms")
                }
            }
        )

        return pages
    }

    private fun nanosToMillis(nanos: Long): Long =
        max(0L, nanos / 1_000_000L)

    private fun postEncrypted(
        client: OkHttpClient,
        url: String,
        payload: String,
        headers: Map<String, String>,
    ): String {
        val request = Request.Builder()
            .url(url)
            .headers(headers.toHeaders())
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        client.newCall(request).execute().use { response ->
            val body = response.body.string()
            check(response.isSuccessful) { "Request failed for $url: HTTP ${response.code} $body" }
            check(body.isNotBlank()) { "Request returned empty body for $url" }
            return body
        }
    }

    private fun writeRawJson(scriptDir: File, apiName: String, rawJson: String) {
        File(scriptDir, "$apiName.json").writeText("${rawJson.trim()}\n")
    }

    private fun requiredEnv(key: String): String =
        System.getenv(key)?.takeIf { it.isNotBlank() }
            ?: error("Missing required environment variable: $key")

    private fun resolveScriptDir(): File {
        val configured = System.getenv("RENPHO_FIXTURE_OUTPUT_DIR")?.takeIf { it.isNotBlank() }
        if (configured != null) {
            return File(configured)
        }

        val repoRelative = File("scripts")
        if (repoRelative.exists()) {
            return repoRelative
        }

        val moduleRelative = File("../scripts")
        if (moduleRelative.exists()) {
            return moduleRelative
        }

        return repoRelative
    }

    private companion object {
        private val compactJson = Json {
            explicitNulls = false
            ignoreUnknownKeys = true
        }

        private val JSON_MEDIA_TYPE = "application/json".toMediaType()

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
