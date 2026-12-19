package com.example.carenest.di

import android.content.Context
import com.example.carenest.data.BloodTestRepository
import com.example.carenest.data.HealthInfoRepository
import com.example.carenest.data.NetworkHealthInfoRepository
import com.example.carenest.data.RoomBloodTestRepository
import com.example.carenest.data.local.CareNestDatabase
import com.example.carenest.data.remote.MedlinePlusApiService
import com.example.carenest.data.remote.MedlinePlusJson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Minimal manual dependency container, created once by
 * [com.example.carenest.CareNestApplication].
 */
class AppContainer(context: Context) {

    private val database: CareNestDatabase by lazy { CareNestDatabase.create(context) }

    val bloodTestRepository: BloodTestRepository by lazy {
        RoomBloodTestRepository(database.bloodTestDao())
    }

    private val medlinePlusApi: MedlinePlusApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(MedlinePlusApiService.BASE_URL)
            .client(client)
            .addConverterFactory(MedlinePlusJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MedlinePlusApiService::class.java)
    }

    val healthInfoRepository: HealthInfoRepository by lazy {
        NetworkHealthInfoRepository(medlinePlusApi)
    }

    private companion object {
        const val NETWORK_TIMEOUT_SECONDS = 15L
    }
}
