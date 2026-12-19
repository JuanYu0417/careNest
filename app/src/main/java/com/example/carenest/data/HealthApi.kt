package com.example.carenest.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

/**
 * MedlinePlus Connect (U.S. National Library of Medicine). Free, no API key.
 * The one fixed request asks for articles about the fasting blood glucose test
 * (LOINC code 1558-6) in English, as JSON.
 */
interface HealthApi {
    @GET(
        "service?mainSearchCriteria.v.cs=2.16.840.1.113883.6.1" +
            "&mainSearchCriteria.v.c=1558-6" +
            "&knowledgeResponseType=application/json" +
            "&informationRecipient.languageCode.c=en"
    )
    suspend fun getGlucoseArticles(): HealthResponse
}

/**
 * The JSON response. Only the fields we need are declared:
 * { "feed": { "entry": [ { "title": { "_value": "..." }, "summary": { "_value": "..." } } ] } }
 */
@Serializable
data class HealthResponse(val feed: Feed) {
    @Serializable
    data class Feed(val entry: List<Entry> = emptyList())

    @Serializable
    data class Entry(val title: Text, val summary: Text = Text(""))

    @Serializable
    data class Text(@SerialName("_value") val value: String)
}

/** Creates the Retrofit API once for the whole app. */
object ApiClient {
    private const val BASE_URL = "https://connect.medlineplus.gov/"

    val api: HealthApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // The response has many fields we do not use, so unknown keys are ignored.
            .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(HealthApi::class.java)
    }
}
