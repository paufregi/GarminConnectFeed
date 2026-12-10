package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.Serializable

@Serializable
data class RenphoResponse<T>(
    val code: Int,
    val msg: String,
    val data: T? = null,
) {
    val isSuccessful: Boolean get() = code == 101
}
