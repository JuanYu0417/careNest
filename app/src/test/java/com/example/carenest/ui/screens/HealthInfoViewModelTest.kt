package com.example.carenest.ui.screens

import com.example.carenest.data.FakeHealthApi
import com.example.carenest.data.HealthRepository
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

    // viewModelScope runs on Dispatchers.Main, which does not exist in plain unit tests.
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModelWith(api: FakeHealthApi) = HealthInfoViewModel(HealthRepository(api))

    @Test
    fun articlesLoaded_isSuccess() {
        val state = viewModelWith(FakeHealthApi(titles = listOf("Blood Sugar"))).uiState.value

        assertEquals(LoadState.SUCCESS, state.loadState)
        assertEquals("Blood Sugar", state.articles.first().title)
    }

    @Test
    fun emptyResponse_isNoData() {
        val state = viewModelWith(FakeHealthApi(titles = emptyList())).uiState.value

        assertEquals(LoadState.NO_DATA, state.loadState)
    }

    @Test
    fun networkFailure_isError() {
        val state = viewModelWith(FakeHealthApi(fail = true)).uiState.value

        assertEquals(LoadState.ERROR, state.loadState)
    }
}
