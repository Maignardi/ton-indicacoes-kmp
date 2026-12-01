package br.com.maignardi.indicacoes.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.com.maignardi.indicacoes.platform.LocaleFormatter
import br.com.maignardi.indicacoes.presentation.detail.ReferralDetailRouteScreen
import br.com.maignardi.indicacoes.presentation.detail.ReferralDetailViewModel
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsRouteScreen
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsUiEvent
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data object ReferralsDestination

@Serializable
data class ReferralDetailDestination(val referralId: String)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val localeFormatter: LocaleFormatter = koinInject()
    val referenceDate: LocalDate = koinInject()
    val timeZone: TimeZone = koinInject()
    val referralsViewModel: ReferralsViewModel = koinViewModel()

    val navigateToDetail = remember(navController) {
        { referralId: String ->
            navController.navigate(ReferralDetailDestination(referralId = referralId))
        }
    }
    val navigateBack = remember(navController) {
        {
            navController.popBackStack()
            Unit
        }
    }

    NavHost(
        navController = navController,
        startDestination = ReferralsDestination,
    ) {
        composable<ReferralsDestination> {
            ReferralsRouteScreen(
                viewModel = referralsViewModel,
                localeFormatter = localeFormatter,
                referenceDate = referenceDate,
                onReferralClick = navigateToDetail,
            )
        }

        composable<ReferralDetailDestination> { backStackEntry ->
            val destination = remember(backStackEntry) {
                backStackEntry.toRoute<ReferralDetailDestination>()
            }
            val detailViewModel: ReferralDetailViewModel = koinViewModel(
                viewModelStoreOwner = backStackEntry,
                key = destination.referralId,
                parameters = { parametersOf(destination.referralId) },
            )
            val isValuesVisibleFlow = remember(referralsViewModel) {
                referralsViewModel.uiState
                    .map { it.isValuesVisible }
                    .distinctUntilChanged()
            }
            val isValuesVisible by isValuesVisibleFlow.collectAsStateWithLifecycle(
                initialValue = referralsViewModel.uiState.value.isValuesVisible,
            )
            val toggleVisibility = remember(referralsViewModel) {
                { referralsViewModel.onEvent(ReferralsUiEvent.ToggleValuesVisibility) }
            }

            ReferralDetailRouteScreen(
                viewModel = detailViewModel,
                isValuesVisible = isValuesVisible,
                localeFormatter = localeFormatter,
                timeZone = timeZone,
                onBackClick = navigateBack,
                onToggleValuesVisibility = toggleVisibility,
            )
        }
    }
}
