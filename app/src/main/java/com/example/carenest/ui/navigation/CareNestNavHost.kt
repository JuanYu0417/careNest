package com.example.carenest.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.carenest.ui.bloodtest.form.BloodTestFormRoute
import com.example.carenest.ui.bloodtest.list.BloodTestListRoute
import com.example.carenest.ui.bloodtest.list.SavedMessage
import com.example.carenest.ui.bloodtest.trend.BloodTestTrendRoute

/** Route names for every CareNest screen. Add new destinations here. */
object CareNestDestinations {
    const val BLOOD_TEST_RECORDS = "blood_test_records"
    const val BLOOD_TEST_TRENDS = "blood_test_trends"

    const val ARG_RECORD_ID = "recordId"
    const val BLOOD_TEST_FORM = "blood_test_form?$ARG_RECORD_ID={$ARG_RECORD_ID}"

    /** Form route; pass a record id to edit, or null to add a new record. */
    fun bloodTestForm(recordId: Long? = null) = "blood_test_form?$ARG_RECORD_ID=${recordId ?: -1L}"
}

/** Key used to pass the "saved" confirmation from the form back to the list. */
private const val KEY_SAVED_MESSAGE = "blood_test_saved_message"

@Composable
fun CareNestNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = CareNestDestinations.BLOOD_TEST_RECORDS,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(CareNestDestinations.BLOOD_TEST_RECORDS) { entry ->
            val savedMessageName by entry.savedStateHandle
                .getStateFlow<String?>(KEY_SAVED_MESSAGE, null)
                .collectAsStateWithLifecycle()

            BloodTestListRoute(
                onAddRecord = {
                    if (entry.isResumed()) navController.navigate(CareNestDestinations.bloodTestForm())
                },
                onEditRecord = { id ->
                    if (entry.isResumed()) navController.navigate(CareNestDestinations.bloodTestForm(id))
                },
                onViewTrends = {
                    if (entry.isResumed()) navController.navigate(CareNestDestinations.BLOOD_TEST_TRENDS)
                },
                savedMessage = savedMessageName?.let { SavedMessage.valueOf(it) },
                onSavedMessageShown = { entry.savedStateHandle[KEY_SAVED_MESSAGE] = null },
            )
        }

        composable(
            route = CareNestDestinations.BLOOD_TEST_FORM,
            arguments = listOf(
                navArgument(CareNestDestinations.ARG_RECORD_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                },
            ),
        ) { entry ->
            BloodTestFormRoute(
                onSaved = { wasUpdate ->
                    if (entry.isResumed()) {
                        val message = if (wasUpdate) SavedMessage.UPDATED else SavedMessage.SAVED
                        navController.previousBackStackEntry?.savedStateHandle?.set(KEY_SAVED_MESSAGE, message.name)
                        navController.popBackStack()
                    }
                },
                onExit = {
                    if (entry.isResumed()) navController.popBackStack()
                },
            )
        }

        composable(CareNestDestinations.BLOOD_TEST_TRENDS) { entry ->
            BloodTestTrendRoute(
                onBack = {
                    if (entry.isResumed()) navController.popBackStack()
                },
            )
        }
    }
}

/** Guards against double taps triggering navigation twice during transitions. */
private fun NavBackStackEntry.isResumed() = lifecycle.currentState == Lifecycle.State.RESUMED
