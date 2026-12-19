package com.example.carenest.ui.healthinfo

import com.example.carenest.data.HealthInfoRepository
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.HealthInfoError
import com.example.carenest.domain.model.HealthInfoResult
import com.example.carenest.domain.model.HealthTopic
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HealthInfoViewModelTest {

    private val topic = HealthTopic("Blood Glucose", "<p>Text</p>", "https://medlineplus.gov/bloodglucose.html")

    /** Each request waits until the test completes it, so the loading state can be observed. */
    private class FakeRepository : HealthInfoRepository {
        val requests = mutableListOf<Pair<BloodTestField, CompletableDeferred<HealthInfoResult>>>()
        override suspend fun getHealthTopics(field: BloodTestField): HealthInfoResult {
            val answer = CompletableDeferred<HealthInfoResult>()
            requests += field to answer
            return answer.await()
        }
        fun completeLast(result: HealthInfoResult) = requests.last().second.complete(result)
    }

    private lateinit var repository: FakeRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeRepository()
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = HealthInfoViewModel(repository)

    @Test
    fun startsLoadingDefaultField_thenShowsTopics() {
        val vm = viewModel()
        assertEquals(HealthInfoViewModel.DEFAULT_FIELD, repository.requests.single().first)
        assertEquals(HealthTopicsState.Loading, vm.uiState.value.topics)

        repository.completeLast(HealthInfoResult.Success(listOf(topic)))
        assertEquals(HealthTopicsState.Success(listOf(topic)), vm.uiState.value.topics)
    }

    @Test
    fun emptyResult_showsEmptyState() {
        val vm = viewModel()
        repository.completeLast(HealthInfoResult.Success(emptyList()))
        assertEquals(HealthTopicsState.Empty, vm.uiState.value.topics)
    }

    @Test
    fun failure_showsError_andRetryLoadsAgain() {
        val vm = viewModel()
        repository.completeLast(HealthInfoResult.Failure(HealthInfoError.NO_CONNECTION))
        assertEquals(HealthTopicsState.Error(HealthInfoError.NO_CONNECTION), vm.uiState.value.topics)

        vm.onRetry()
        assertEquals(HealthTopicsState.Loading, vm.uiState.value.topics)
        assertEquals(2, repository.requests.size)

        repository.completeLast(HealthInfoResult.Success(listOf(topic)))
        assertEquals(HealthTopicsState.Success(listOf(topic)), vm.uiState.value.topics)
    }

    @Test
    fun selectingField_loadsThatField_andIgnoresStaleAnswer() {
        val vm = viewModel()
        vm.onFieldSelected(BloodTestField.HBA1C)
        assertEquals(BloodTestField.HBA1C, vm.uiState.value.selectedField)
        assertEquals(BloodTestField.HBA1C, repository.requests.last().first)

        // The first (cancelled) request finishing late must not overwrite the new state.
        repository.requests.first().second.complete(HealthInfoResult.Success(listOf(topic)))
        assertEquals(HealthTopicsState.Loading, vm.uiState.value.topics)
    }
}
