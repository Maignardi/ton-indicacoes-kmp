package br.com.maignardi.indicacoes.presentation.referrals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import br.com.maignardi.indicacoes.domain.model.ReferralSummary
import br.com.maignardi.indicacoes.domain.repository.ReferralRepository
import br.com.maignardi.indicacoes.domain.usecase.CalculateReferralSummaryUseCase
import br.com.maignardi.indicacoes.domain.usecase.FilterReferralsUseCase
import br.com.maignardi.indicacoes.domain.usecase.GroupReferralsByDateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

class ReferralsViewModel(
    private val repository: ReferralRepository,
    private val filterReferrals: FilterReferralsUseCase,
    private val groupReferralsByDate: GroupReferralsByDateUseCase,
    private val calculateSummary: CalculateReferralSummaryUseCase,
    private val referenceDate: LocalDate,
    private val timeZone: TimeZone,
) : ViewModel() {

    private var allReferrals: List<Referral> = emptyList()
    private var hasLoadedOnce: Boolean = false

    private val _uiState = MutableStateFlow(ReferralsUiState())
    val uiState: StateFlow<ReferralsUiState> = _uiState.asStateFlow()

    init {
        loadReferrals(forceRefresh = false)
    }

    fun onEvent(event: ReferralsUiEvent) {
        when (event) {
            is ReferralsUiEvent.SelectPeriod -> updateFilter {
                it.copy(
                    period = event.period,
                    customDateRange = if (event.period == PeriodFilter.CUSTOM) it.customDateRange else null,
                )
            }

            is ReferralsUiEvent.SelectCustomDateRange -> updateFilter {
                it.copy(
                    period = PeriodFilter.CUSTOM,
                    customDateRange = event.range,
                )
            }

            is ReferralsUiEvent.ToggleStatus -> updateFilter { current ->
                val updated = if (event.status in current.statuses) {
                    current.statuses - event.status
                } else {
                    current.statuses + event.status
                }
                current.copy(statuses = updated)
            }

            ReferralsUiEvent.ClearStatuses -> updateFilter {
                it.copy(statuses = emptySet())
            }

            is ReferralsUiEvent.ApplyExtraFilters -> updateFilter {
                it.copy(
                    channels = event.channels,
                    paymentMethods = event.paymentMethods,
                )
            }

            ReferralsUiEvent.ClearExtraFilters -> updateFilter {
                it.copy(
                    channels = emptySet(),
                    paymentMethods = emptySet(),
                )
            }

            ReferralsUiEvent.ClearFilters -> updateFilter { ReferralFilter() }

            ReferralsUiEvent.ToggleValuesVisibility -> {
                _uiState.update { it.copy(isValuesVisible = !it.isValuesVisible) }
            }

            ReferralsUiEvent.Refresh -> refreshReferrals()
            ReferralsUiEvent.Retry -> loadReferrals(forceRefresh = true)
        }
    }

    private fun updateFilter(transform: (ReferralFilter) -> ReferralFilter) {
        val currentFilter = _uiState.value.filter
        val updatedFilter = transform(currentFilter)
        if (updatedFilter == currentFilter) return

        if (hasLoadedOnce) {
            applyFilter(allReferrals, updatedFilter)
        } else {
            _uiState.update { it.copy(filter = updatedFilter) }
        }
    }

    private fun loadReferrals(forceRefresh: Boolean) {
        _uiState.update {
            it.copy(
                content = ReferralsContentState.Loading,
                summary = ReferralSummary(validCount = 0, validTotalCents = 0L),
                isRefreshing = false,
            )
        }

        viewModelScope.launch {
            repository.getReferrals(forceRefresh = forceRefresh)
                .onSuccess { referrals ->
                    allReferrals = referrals
                    hasLoadedOnce = true
                    applyFilter(referrals, _uiState.value.filter)
                }
                .onFailure {
                    hasLoadedOnce = false
                    allReferrals = emptyList()
                    _uiState.update {
                        it.copy(
                            content = ReferralsContentState.Error(
                                message = "Não foi possível carregar suas indicações. Verifique os dados e tente novamente.",
                            ),
                            summary = ReferralSummary(validCount = 0, validTotalCents = 0L),
                            isRefreshing = false,
                        )
                    }
                }
        }
    }

    private fun refreshReferrals() {
        if (_uiState.value.isRefreshing) return

        _uiState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            repository.getReferrals(forceRefresh = true)
                .onSuccess { referrals ->
                    allReferrals = referrals
                    hasLoadedOnce = true
                    applyFilter(referrals, _uiState.value.filter)
                }
                .onFailure {
                    if (!hasLoadedOnce) {
                        _uiState.update {
                            it.copy(
                                content = ReferralsContentState.Error(
                                    message = "Não foi possível carregar suas indicações. Verifique os dados e tente novamente.",
                                ),
                                summary = ReferralSummary(validCount = 0, validTotalCents = 0L),
                            )
                        }
                    }
                }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    private fun applyFilter(referrals: List<Referral>, filter: ReferralFilter) {
        val filtered = filterReferrals(
            referrals = referrals,
            filter = filter,
            referenceDate = referenceDate,
            timeZone = timeZone,
        )
        val summary = calculateSummary(filtered)
        val content = when {
            referrals.isEmpty() -> ReferralsContentState.EmptyDataset
            filtered.isEmpty() -> ReferralsContentState.EmptyFilterResult
            else -> ReferralsContentState.Loaded(
                groups = groupReferralsByDate(
                    referrals = filtered,
                    referenceDate = referenceDate,
                    timeZone = timeZone,
                ),
            )
        }

        _uiState.update {
            it.copy(
                filter = filter,
                content = content,
                summary = summary,
                isRefreshing = false,
            )
        }
    }
}
