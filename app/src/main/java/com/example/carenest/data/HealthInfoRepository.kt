package com.example.carenest.data

import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.HealthInfoResult

/** Source of educational health information about blood tests. */
interface HealthInfoRepository {

    /** Loads articles about [field]. Never throws (except cancellation): failures are returned as a result. */
    suspend fun getHealthTopics(field: BloodTestField): HealthInfoResult
}
