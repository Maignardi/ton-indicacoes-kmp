package br.com.maignardi.indicacoes.presentation.referrals

import androidx.compose.runtime.Immutable
import br.com.maignardi.indicacoes.domain.model.DateRange
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import br.com.maignardi.indicacoes.domain.model.ReferralGroup
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.model.ReferralSummary

@Immutable
sealed interface ReferralsContentState {
    data object Loading : ReferralsContentState
    data class Error(val message: String) : ReferralsContentState
    data object EmptyDataset : ReferralsContentState
    data object EmptyFilterResult : ReferralsContentState
    data class Loaded(val groups: List<ReferralGroup>) : ReferralsContentState
}

@Immutable
data class ReferralsUiState(
    val content: ReferralsContentState = ReferralsContentState.Loading,
    val filter: ReferralFilter = ReferralFilter(),
    val summary: ReferralSummary = ReferralSummary(validCount = 0, validTotalCents = 0L),
    val isValuesVisible: Boolean = true,
    val isRefreshing: Boolean = false,
)

sealed interface ReferralsUiEvent {
    data class SelectPeriod(val period: PeriodFilter) : ReferralsUiEvent
    data class SelectCustomDateRange(val range: DateRange) : ReferralsUiEvent
    data class ToggleStatus(val status: ReferralStatus) : ReferralsUiEvent
    data object ClearStatuses : ReferralsUiEvent
    data class ApplyExtraFilters(
        val channels: Set<ReferralChannel>,
        val paymentMethods: Set<PaymentMethod>,
    ) : ReferralsUiEvent
    data object ClearExtraFilters : ReferralsUiEvent
    data object ClearFilters : ReferralsUiEvent
    data object ToggleValuesVisibility : ReferralsUiEvent
    data object Refresh : ReferralsUiEvent
    data object Retry : ReferralsUiEvent
}
