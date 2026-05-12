package com.vitalflow.app.di

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiService
import com.vitalflow.app.data.api.BearerTokenInterceptor
import com.vitalflow.app.data.datastore.UserPreferencesManager
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.data.domain_repository.ICommonRepository
import com.vitalflow.app.data.domain_repository.IEvaluationRepository
import com.vitalflow.app.data.domain_repository.IOmniRomRepository
import com.vitalflow.app.data.repository.CommonRepository
import com.vitalflow.app.data.repository.EvaluationRepository
import com.vitalflow.app.data.repository.OmniRomRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton
import com.vitalflow.app.BuildConfig
import com.vitalflow.app.data.api.NetworkConnectionInterceptor
import com.vitalflow.app.data.model.response.CoordinatesDeserializer
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {


    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .registerTypeAdapter(
                object : TypeToken<List<OmniRomExerciseResponse.Coordinate>>() {}.type,
                CoordinatesDeserializer()
            )
            .create()
    }

    @Provides
    @Singleton
    fun provideNetworkConnectionInterceptor(@ApplicationContext context: Context): NetworkConnectionInterceptor {
        return NetworkConnectionInterceptor(context)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(application: Application,  userPreferencesManager: UserPreferencesManager,
                            networkConnectionInterceptor: NetworkConnectionInterceptor ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = when (BuildConfig.LOG_LEVEL) {
                "BODY" -> HttpLoggingInterceptor.Level.BODY
                "HEADERS" -> HttpLoggingInterceptor.Level.HEADERS
                else -> HttpLoggingInterceptor.Level.NONE
            }
        }

        val baseUrl = application.getString(R.string.base_url)

        val tokenInterceptor = BearerTokenInterceptor(
            userPreferencesManager,
            baseUrl = baseUrl
        )

        return OkHttpClient.Builder()
            .addInterceptor(networkConnectionInterceptor)
            .addInterceptor(tokenInterceptor)
//            .addInterceptor(loggingInterceptor)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @ApiService1
    fun provideRetrofit1(
        application: Application,
        okHttpClient: OkHttpClient,
        gson: Gson,
        userPreferencesManager: UserPreferencesManager
    ): Retrofit {
        val baseUrl = application.getString(R.string.base_url)

        val interceptor = BearerTokenInterceptor(
            userPreferencesManager,
            baseUrl,
            false
        )

        val modifiedOkHttpClient = okHttpClient.newBuilder()
            .addInterceptor(interceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(modifiedOkHttpClient)
            .build()
    }


    @Singleton
    @Provides
    @ApiService1
    fun provideApiService1(@ApiService1 retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(@ApiService1 apiService: ApiService,
                              userPreferencesManager: UserPreferencesManager
    ): IAuthRepository {
        return AuthRepository(apiService,userPreferencesManager)
    }

    @Provides
    @Singleton
    fun provideEvaluationepository(@ApiService1 apiService: ApiService,

                                   ): IEvaluationRepository {
        return EvaluationRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideOmniRomepository(@ApiService1 apiService: ApiService,

                                   ): IOmniRomRepository {
        return OmniRomRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideCommonRepository(@ApiService1 apiService: ApiService,
                                  ): ICommonRepository {
        return CommonRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(application: Application): SharedPreferences {
        return application.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
    }
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiService1

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiService2

