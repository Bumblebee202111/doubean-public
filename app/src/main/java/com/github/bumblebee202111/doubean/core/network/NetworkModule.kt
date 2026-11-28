package com.github.bumblebee202111.doubean.core.network

import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubject
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectModule
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectWithInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectWithRank
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectWithRankAndInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkUnknownSubject
import com.github.bumblebee202111.doubean.core.network.model.NetworkUnknownSubjectWithInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkUnknownSubjectWithRank
import com.github.bumblebee202111.doubean.core.network.model.NetworkUnknownSubjectWithRankAndInterest
import com.github.bumblebee202111.doubean.core.network.model.common.NetworkFeedContent
import com.github.bumblebee202111.doubean.core.network.model.subject.elessar.NetworkElessarModule
import com.github.bumblebee202111.doubean.util.AppAndDeviceInfoProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.plugins.cookies.CookiesStorage
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.plus
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class NetworkModule {

    @Singleton
    @Provides
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            serializersModule += SerializersModule {
                polymorphicDefaultDeserializer(
                    NetworkFeedContent::class
                ) {
                    NetworkFeedContent.Unknown.serializer()
                }
                polymorphicDefaultDeserializer(
                    NetworkSubject::class
                ) {
                    NetworkUnknownSubject.serializer()
                }
                polymorphicDefaultDeserializer(
                    NetworkSubjectWithInterest::class
                ) {
                    NetworkUnknownSubjectWithInterest.serializer()
                }
                polymorphicDefaultDeserializer(
                    NetworkSubjectWithRank::class
                ) {
                    NetworkUnknownSubjectWithRank.serializer()
                }
                polymorphicDefaultDeserializer(
                    NetworkSubjectWithRankAndInterest::class
                ) {
                    NetworkUnknownSubjectWithRankAndInterest.serializer()
                }
                polymorphicDefaultDeserializer(NetworkSubjectModule::class) {
                    NetworkSubjectModule.SubjectOtherModule.serializer()
                }
                polymorphicDefaultDeserializer(NetworkElessarModule::class) {
                    NetworkElessarModule.OtherModule.serializer()
                }
                polymorphicDefaultDeserializer(NetworkFeedContent.Subject.Subject::class) {
                    NetworkFeedContent.Subject.UnknownSubject.serializer()
                }
            }
        }

    @Singleton
    @Provides
    fun provideCookieStorage(
        resettableCookiesStorage: ResettableCookiesStorage,
    ): CookiesStorage = resettableCookiesStorage

    @Provides
    @Singleton
    fun imageLoader(
        @ApplicationContext application: Context,
        appAndDeviceInfoProvider: AppAndDeviceInfoProvider,
    ): ImageLoader =
        ImageLoader.Builder(application)
            .components {
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = {
                            OkHttpClient.Builder().addInterceptor { chain ->
                                return@addInterceptor chain.proceed(
                                    chain.request().newBuilder()
                                        .addHeader(
                                            "User-Agent",
                                            appAndDeviceInfoProvider.getImageUA()
                                        ).build()
                                )
                            }.build()
                        }
                    )
                )
            }
            .build()

    private fun AppAndDeviceInfoProvider.getImageUA(): String {
        val udid = getUdidBlocking()
        return "api-client/$apiClient com.douban.frodo/$doubanVersion Android/$android product/$product vendor/$vendor model/$model brand/$brand  rom/$rom  network/$network  udid/$udid  platform/$platform udid/$udid"
    }
}