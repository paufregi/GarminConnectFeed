package paufregi.connectfeed.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import paufregi.connectfeed.data.api.garmin.GarminAuth
import paufregi.connectfeed.data.api.garmin.GarminConnect
import paufregi.connectfeed.data.api.garmin.GarminSSO
import paufregi.connectfeed.data.api.github.Github
import paufregi.connectfeed.data.api.renpho.Renpho
import paufregi.connectfeed.data.api.renpho.RenphoAuth
import paufregi.connectfeed.data.api.renpho.RenphoClient
import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import paufregi.connectfeed.data.api.strava.Strava
import paufregi.connectfeed.data.api.strava.StravaAuth
import paufregi.connectfeed.data.api.strava.interceptors.AuthInterceptor
import paufregi.connectfeed.data.repository.AuthRepository
import javax.inject.Named
import javax.inject.Singleton
import paufregi.connectfeed.data.api.garmin.interceptors.AuthInterceptor as GarminAuthInterceptor
import paufregi.connectfeed.data.api.renpho.interceptors.AuthInterceptor as RenphoAuthInterceptor

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideGarminSSO(
        @Named("GarminSSOUrl") url: String,
    ): GarminSSO = GarminSSO.client(url)

    @Provides
    @Singleton
    fun provideGarminAuth(
        @Named("GarminAuthUrl") url: String,
    ): GarminAuth = GarminAuth.client(url)

    @Provides
    @Singleton
    fun provideGarminConnect(
        authInterceptor: GarminAuthInterceptor,
        @Named("GarminConnectUrl") url: String,
    ): GarminConnect = GarminConnect.client(authInterceptor, url)

    @Provides
    @Singleton
    fun provideStravaAuth(
        @Named("StravaAuthUrl") url: String,
    ): StravaAuth = StravaAuth.client(url)

    @Provides
    @Singleton
    fun provideStrava(
        authInterceptor: AuthInterceptor,
        @Named("StravaUrl") url: String,
    ): Strava = Strava.client(authInterceptor, url)

    @Provides
    @Singleton
    fun provideGithub(
        @Named("GithubUrl") url: String,
    ): Github = Github.client(url)

    @Provides
    @Singleton
    fun provideRenphoAuth(
        @Named("RenphoAuthUrl") url: String,
        encryptionInterceptor: EncryptionInterceptor,
    ): RenphoAuth = RenphoAuth.client(url, encryptionInterceptor)

    @Provides
    @Singleton
    fun provideRenpho(
        @Named("RenphoUrl") url: String,
        authInterceptor: RenphoAuthInterceptor,
        encryptionInterceptor: EncryptionInterceptor,
    ): Renpho = Renpho.client(url, authInterceptor, encryptionInterceptor)

    @Provides
    @Singleton
    fun provideRenphoEncryptionInterceptor(
        @Named("RenphoEncryptionSecret") encryptionSecret: String,
    ): EncryptionInterceptor = EncryptionInterceptor(encryptionSecret)

    @Provides
    @Singleton
    fun provideRenphoClient(
        renphoAuth: RenphoAuth,
        renpho: Renpho,
        authRepository: AuthRepository,
        @Named("RenphoAppVersion") appVersion: String,
        @Named("RenphoPlatform") platform: String,
    ): RenphoClient = RenphoClient(renphoAuth, renpho, authRepository, appVersion, platform)
}
