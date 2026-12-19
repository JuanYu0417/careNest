package com.example.carenest.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.carenest.ui.bloodtest.form.BloodTestFormRoute
import com.example.carenest.ui.bloodtest.list.BloodTestListRoute
import com.example.carenest.ui.bloodtest.trend.BloodTestTrendRoute
import com.example.carenest.ui.healthinfo.HealthInfoRoute
import com.example.carenest.ui.info.InfoScreen

/** Route names for every CareNest screen. Add new destinations here. */
object CareNestDestinations {
    const val BLOOD_TEST_RECORDS = "blood_test_records"
    const val BLOOD_TEST_TRENDS = "blood_test_trends"
    const val HEALTH_INFO = "health_info"
    const val INFO = "info"

    const val ARG_RECORD_ID = "recordId"
    const val BLOOD_TEST_FORM = "blood_test_form?$ARG_RECORD_ID={$ARG_RECORD_ID}"

    /** Form route; pass a record id to edit, or null to add a new record. */
    fun bloodTestForm(recordId: Long? = null) = "blood_test_form?$ARG_RECORD_ID=${recordId ?: -1L}"
}

@Composable
fun CareNestNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    // navigateUp() does nothing on the start screen, so a quick double tap on "Back" cannot close the main screen.
    val goBack: () -> Unit = { navController.navigateUp() }

    NavHost(
        navController = navController,
        startDestination = CareNestDestinations.BLOOD_TEST_RECORDS,
        modifier = modifier,
    ) {
        composable(CareNestDestinations.BLOOD_TEST_RECORDS) {
            BloodTestListRoute(
                onAddRecord = { navController.navigate(CareNestDestinations.bloodTestForm()) },
                onEditRecord = { id -> navController.navigate(CareNestDestinations.bloodTestForm(id)) },
                onViewTrends = { navController.navigate(CareNestDestinations.BLOOD_TEST_TRENDS) },
                onLearnAboutTests = { navController.navigate(CareNestDestinations.HEALTH_INFO) },
                onOpenInfo = { navController.navigate(CareNestDestinations.INFO) },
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
        ) {
            BloodTestFormRoute(onExit = goBack)
        }

        composable(CareNestDestinations.BLOOD_TEST_TRENDS) {
            BloodTestTrendRoute(onBack = goBack)
        }

        composable(CareNestDestinations.HEALTH_INFO) {
            HealthInfoRoute(onBack = goBack)
        }

        composable(CareNestDestinations.INFO) {
            InfoScreen(onBack = goBack)
        }
    }
}
