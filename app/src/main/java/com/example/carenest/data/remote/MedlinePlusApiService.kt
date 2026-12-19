package com.example.carenest.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * MedlinePlus Connect web service (U.S. National Library of Medicine).
 * Free, no API key. Given a LOINC lab test code it returns patient-friendly
 * health topics about that test.
 *
 * Docs: https://medlineplus.gov/medlineplus-connect/web-service/
 */
interface MedlinePlusApiService {

    @GET("service")
    suspend fun getHealthTopics(
        @Query("mainSearchCriteria.v.c") loincCode: String,
        @Query("mainSearchCriteria.v.cs") codeSystem: String = LOINC_CODE_SYSTEM,
        @Query("knowledgeResponseType") responseType: String = RESPONSE_TYPE_JSON,
        @Query("informationRecipient.languageCode.c") language: String = LANGUAGE_ENGLISH,
    ): MedlinePlusResponse

    companion object {
        const val BASE_URL = "https://connect.medlineplus.gov/"

        /** OID that tells MedlinePlus the code is a LOINC lab test code. */
        const val LOINC_CODE_SYSTEM = "2.16.840.1.113883.6.1"
        const val RESPONSE_TYPE_JSON = "application/json"
        const val LANGUAGE_ENGLISH = "en"
    }
}
