package com.example.carenest.data

import com.example.carenest.data.remote.MedlinePlusApiService
import com.example.carenest.data.remote.MedlinePlusJson
import com.example.carenest.data.remote.MedlinePlusResponse
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.HealthInfoError
import com.example.carenest.domain.model.HealthInfoResult
import com.example.carenest.domain.model.HealthTopic
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.UnknownHostException

class NetworkHealthInfoRepositoryTest {

    /** Trimmed real response from MedlinePlus Connect (LOINC 2093-3). */
    private val sampleJson = """
        {
          "feed": {
            "base": "https://medlineplus.gov/",
            "title": { "type": "text", "_value": "MedlinePlus Connect" },
            "entry": [
              {
                "title": { "_value": "Cholesterol", "type": "text" },
                "link": [ { "href": "https://medlineplus.gov/cholesterol.html", "rel": "alternate" } ],
                "summary": { "type": "html", "_value": "<p>Cholesterol is a waxy substance.</p>" }
              },
              { "title": { "_value": "  " }, "summary": { "_value": "dropped: no title" } },
              { "title": { "_value": "Cholesterol Levels" } }
            ]
          }
        }
    """.trimIndent()

    private class FakeApi(private val answer: suspend (String) -> MedlinePlusResponse) : MedlinePlusApiService {
        var requestedCode: String? = null
        override suspend fun getHealthTopics(
            loincCode: String,
            codeSystem: String,
            responseType: String,
            language: String,
        ): MedlinePlusResponse {
            requestedCode = loincCode
            return answer(loincCode)
        }
    }

    @Test
    fun success_parsesAndMapsEntries_skippingUntitled() = runTest {
        val api = FakeApi { MedlinePlusJson.decodeFromString<MedlinePlusResponse>(sampleJson) }
        val result = NetworkHealthInfoRepository(api).getHealthTopics(BloodTestField.TOTAL_CHOLESTEROL)

        assertEquals("2093-3", api.requestedCode)
        assertEquals(
            HealthInfoResult.Success(
                listOf(
                    HealthTopic("Cholesterol", "<p>Cholesterol is a waxy substance.</p>", "https://medlineplus.gov/cholesterol.html"),
                    HealthTopic("Cholesterol Levels", "", null),
                ),
            ),
            result,
        )
    }

    @Test
    fun noEntries_returnsEmptySuccess() = runTest {
        val api = FakeApi { MedlinePlusJson.decodeFromString<MedlinePlusResponse>("""{ "feed": { } }""") }
        assertEquals(
            HealthInfoResult.Success(emptyList()),
            NetworkHealthInfoRepository(api).getHealthTopics(BloodTestField.HBA1C),
        )
    }

    @Test
    fun offline_mapsToNoConnection() = runTest {
        val api = FakeApi { throw UnknownHostException("connect.medlineplus.gov") }
        assertEquals(
            HealthInfoResult.Failure(HealthInfoError.NO_CONNECTION),
            NetworkHealthInfoRepository(api).getHealthTopics(BloodTestField.HBA1C),
        )
    }

    @Test
    fun httpError_mapsToServerError() = runTest {
        val api = FakeApi { throw HttpException(Response.error<Any>(503, "".toResponseBody())) }
        assertEquals(
            HealthInfoResult.Failure(HealthInfoError.SERVER_ERROR),
            NetworkHealthInfoRepository(api).getHealthTopics(BloodTestField.HBA1C),
        )
    }

    @Test
    fun malformedResponse_mapsToUnexpected() = runTest {
        val api = FakeApi { throw SerializationException("bad json") }
        assertEquals(
            HealthInfoResult.Failure(HealthInfoError.UNEXPECTED),
            NetworkHealthInfoRepository(api).getHealthTopics(BloodTestField.HBA1C),
        )
    }
}
