package paufregi.connectfeed.data.api.renpho.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import paufregi.connectfeed.data.api.renpho.utils.RenphoDefaults
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RenphoInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(
            chain.request().newBuilder()
                .header("appVersion", RenphoDefaults.APP_VERSION)
                .header("platform", RenphoDefaults.PLATFORM)
                .build()
        )
}