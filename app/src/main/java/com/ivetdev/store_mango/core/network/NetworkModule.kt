package com.ivetdev.store_mango.core.network

import com.ivetdev.store_mango.feature.products.data.remote.ProductApi
import com.ivetdev.store_mango.feature.profile.data.remote.ProfileApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory


/**
 * Provides the network dependencies used by the application.
 *
 * Configures Retrofit, OkHttp and Kotlin Serialization
 *
 * Dependencies are initialized lazily to avoid creating
 * network objects until they are first needed.
 */
object NetworkModule {

    private const val BASE_URL = "https://fakestoreapi.com/"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }


    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .build()
    }


    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }


    val productApi: ProductApi by lazy { retrofit.create(ProductApi::class.java) }
    val profileApi: ProfileApi by lazy { retrofit.create(ProfileApi::class.java) }
}
