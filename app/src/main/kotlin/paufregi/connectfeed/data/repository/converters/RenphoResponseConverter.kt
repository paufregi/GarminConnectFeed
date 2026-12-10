package paufregi.connectfeed.data.repository.converters

import kotlinx.coroutines.CancellationException
import paufregi.connectfeed.data.api.renpho.models.RenphoResponse
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class RenphoException(val code: Int, message: String) : IOException("Renpho error $code: $message")

internal fun <T> Response<RenphoResponse<T>>.renphoData(): T {
    if (!isSuccessful) {
        errorBody()?.close()
        throw HttpException(this)
    }
    val response = body() ?: throw IOException("Missing Renpho response body")
    if (!response.isSuccessful) throw RenphoException(response.code, response.msg)
    return response.data ?: throw IOException("Missing Renpho response data")
}

internal inline fun <T> renphoResult(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (error: CancellationException) {
    throw error
} catch (error: Exception) {
    Result.failure(error)
}
