package com.example.carenest.ui.bloodtest.form

import androidx.lifecycle.SavedStateHandle
import com.example.carenest.data.InMemoryBloodTestRepository
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.ui.navigation.CareNestDestinations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class BloodTestFormViewModelTest {

    private val today = LocalDate.of(2026, 11, 28)
    private lateinit var repository: InMemoryBloodTestRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = InMemoryBloodTestRepository()
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(recordId: Long = -1L) = BloodTestFormViewModel(
        SavedStateHandle(mapOf(CareNestDestinations.ARG_RECORD_ID to recordId)),
        repository,
        today = { today },
    )

    @Test
    fun pages_goDateThenGlucoseThenOther_andBack() {
        val vm = viewModel()
        assertEquals(FormStep.DATE, vm.uiState.value.step)
        vm.onNext()
        assertEquals(FormStep.GLUCOSE, vm.uiState.value.step)
        vm.onNext() // "Other Tests"
        assertEquals(FormStep.OTHER, vm.uiState.value.step)
        assertTrue(vm.onBack())
        assertEquals(FormStep.GLUCOSE, vm.uiState.value.step)
        assertTrue(vm.onBack())
        assertFalse(vm.onBack()) // first page: caller leaves the flow
    }

    @Test
    fun futureDate_blocksNext() {
        val vm = viewModel()
        vm.onDateSelected(today.plusDays(1))
        vm.onNext()
        assertEquals(FormStep.DATE, vm.uiState.value.step)
        assertEquals(FormError.FUTURE_DATE, vm.uiState.value.formError)
    }

    @Test
    fun saveFromGlucosePage_storesOnlyGlucose() = runTest {
        val vm = viewModel()
        vm.onNext()
        vm.onValueChange(BloodTestField.FASTING_GLUCOSE, "5,6")
        vm.onSave()

        val saved = repository.observeRecords().first().single()
        assertEquals(5.6, saved.fastingGlucose!!, 0.0001)
        assertNull(saved.totalCholesterol)
        assertEquals(today, saved.testDate)
    }

    @Test
    fun saveWithNothingEntered_showsError() = runTest {
        val vm = viewModel()
        vm.onNext()
        vm.onSave()
        assertEquals(FormError.NO_VALUES, vm.uiState.value.formError)
        assertTrue(repository.observeRecords().first().isEmpty())
    }

    @Test
    fun invalidGlucose_blocksOtherTests() {
        val vm = viewModel()
        vm.onNext()
        vm.onValueChange(BloodTestField.POST_MEAL_GLUCOSE, "99")
        vm.onNext()
        assertEquals(FormStep.GLUCOSE, vm.uiState.value.step)
        assertEquals(FieldError.OUT_OF_RANGE, vm.uiState.value.fieldErrors[BloodTestField.POST_MEAL_GLUCOSE])
    }

    @Test
    fun edit_loadsRecordAndUpdatesInPlace() = runTest {
        repository.upsert(
            BloodTestRecord(testDate = LocalDate.of(2026, 5, 1), fastingGlucose = 5.0, hba1c = 6.0)
        )
        val id = repository.observeRecords().first().single().id

        val vm = viewModel(recordId = id)
        assertTrue(vm.uiState.value.isEditing)
        assertEquals(LocalDate.of(2026, 5, 1), vm.uiState.value.testDate)
        assertEquals("6.0", vm.uiState.value.input(BloodTestField.HBA1C).replace(',', '.'))

        vm.onNext()
        vm.onValueChange(BloodTestField.FASTING_GLUCOSE, "5.8")
        vm.onSave() // from the glucose page: HbA1c from page 3 is kept

        val updated = repository.observeRecords().first().single()
        assertEquals(id, updated.id)
        assertEquals(5.8, updated.fastingGlucose!!, 0.0001)
        assertEquals(6.0, updated.hba1c!!, 0.0001)
    }
}
