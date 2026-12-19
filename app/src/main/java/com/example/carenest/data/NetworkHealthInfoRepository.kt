package com.example.carenest.data

import com.example.carenest.data.remote.EntryDto
import com.example.carenest.data.remote.MedlinePlusApiService
import com.example.carenest.data.remote.loincCode
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.HealthInfoError
import com.example.carenest.domain.model.HealthInfoResult
import com.example.carenest.domain.model.HealthTopic
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** [HealthInfoRepository] backed by the MedlinePlus Connect web service. */
class NetworkHealthInfoRepository(
    private val api: MedlinePlusApiService,
) : HealthInfoRepository {

    override suspend fun getHealthTopics(field: BloodTestField): HealthInfoResult =
        try {
            val response = api.getHealthTopics(loincCode = field.loincCode)
            HealthInfoResult.Success(response.feed.entry.mapNotNull { it.toHealthTopic() })
        } catch (e: CancellationException) {
            throw e // Never swallow coroutine cancellation.
        } catch (e: IOException) {
            HealthInfoResult.Failure(HealthInfoError.NO_CONNECTION)
        } catch (e: HttpException) {
            HealthInfoResult.Failure(HealthInfoError.SERVER_ERROR)
        } catch (e: Exception) {
            HealthInfoResult.Failure(HealthInfoError.UNEXPECTED)
        }

    /** Entries without a title are useless to show, so they are dropped. */
    private fun EntryDto.toHealthTopic(): HealthTopic? {
        val title = title?.value?.trim().orEmpty()
        if (title.isEmpty()) return null
        return HealthTopic(
            title = title,
            summaryHtml = summary?.value?.trim().orEmpty(),
            url = link.firstOrNull { it.href.isNotBlank() }?.href,
        )
    }
}
