package br.com.maignardi.indicacoes.presentation.referrals

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.model.ReferralSummary
import br.com.maignardi.indicacoes.platform.LocaleFormatter
import br.com.maignardi.indicacoes.platform.createLocaleFormatter
import br.com.maignardi.indicacoes.presentation.preview.PreviewFixtures
import br.com.maignardi.indicacoes.presentation.preview.ScreenSizePreviews
import br.com.maignardi.indicacoes.presentation.referrals.components.AllFiltersSheet
import br.com.maignardi.indicacoes.presentation.referrals.components.CustomDateRangeDialog
import br.com.maignardi.indicacoes.presentation.referrals.components.PeriodFilterSheet
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralItemCard
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralsFeedbackState
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralsFilterBar
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralsLoadingSkeleton
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralsSummaryCard
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralsTopBar
import br.com.maignardi.indicacoes.presentation.referrals.components.StatusFilterSheet
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import br.com.maignardi.indicacoes.presentation.theme.TonTheme
import kotlinx.datetime.LocalDate

private enum class ActiveSheet {
    PERIOD,
    CUSTOM_DATE_RANGE,
    STATUS,
    ALL_FILTERS,
}

@Composable
fun ReferralsRouteScreen(
    viewModel: ReferralsViewModel,
    localeFormatter: LocaleFormatter,
    referenceDate: LocalDate,
    onReferralClick: (String) -> Unit,
    onBackClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReferralsScreen(
        uiState = uiState,
        localeFormatter = localeFormatter,
        referenceDate = referenceDate,
        onEvent = viewModel::onEvent,
        onReferralClick = onReferralClick,
        onBackClick = onBackClick,
    )
}

@Composable
fun ReferralsScreen(
    uiState: ReferralsUiState,
    localeFormatter: LocaleFormatter,
    onEvent: (ReferralsUiEvent) -> Unit,
    onReferralClick: (String) -> Unit,
    referenceDate: LocalDate = LocalDate(2026, 3, 12),
    onBackClick: () -> Unit = {},
) {
    var activeSheet by remember { mutableStateOf<ActiveSheet?>(null) }
    val listState = rememberLazyListState()
    val dateHeaderStyle = MaterialTheme.typography.labelSmall

    LaunchedEffect(uiState.filter) {
        if (listState.firstVisibleItemIndex > 0) {
            listState.scrollToItem(0)
        }
    }

    Scaffold(
        containerColor = TonColors.Background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TonColors.Surface),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ReferralsTopBar(
                    title = "Indicações",
                    onBackClick = onBackClick,
                )
                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                ) {
                    ReferralsFilterBar(
                        filter = uiState.filter,
                        isValuesVisible = uiState.isValuesVisible,
                        onPeriodClick = { activeSheet = ActiveSheet.PERIOD },
                        onStatusClick = { activeSheet = ActiveSheet.STATUS },
                        onAllFiltersClick = { activeSheet = ActiveSheet.ALL_FILTERS },
                        onToggleValuesVisibility = { onEvent(ReferralsUiEvent.ToggleValuesVisibility) },
                    )
                    ReferralsSummaryCard(
                        summary = uiState.summary,
                        formattedTotal = localeFormatter.formatCurrency(uiState.summary.validTotalCents),
                        isValuesVisible = uiState.isValuesVisible,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                    )
                }
            }
        },
    ) { innerPadding ->
        val pullToRefreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onEvent(ReferralsUiEvent.Refresh) },
            state = pullToRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullToRefreshState,
                    isRefreshing = uiState.isRefreshing,
                    containerColor = TonColors.Surface,
                    color = TonColors.GreenBrand,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            },
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .testTag("referrals_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (val content = uiState.content) {
                    ReferralsContentState.Loading -> {
                        item(key = "loading", contentType = "loading") {
                            ReferralsLoadingSkeleton(modifier = Modifier.padding(top = 8.dp))
                        }
                    }

                    is ReferralsContentState.Error -> {
                        item(key = "error", contentType = "feedback") {
                            ReferralsFeedbackState(
                                title = "Erro ao carregar indicações",
                                description = content.message,
                                actionLabel = "Tentar novamente",
                                onActionClick = { onEvent(ReferralsUiEvent.Retry) },
                                testTag = "error_state",
                                isError = true,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }

                    ReferralsContentState.EmptyDataset -> {
                        item(key = "empty_dataset", contentType = "feedback") {
                            ReferralsFeedbackState(
                                title = "Você ainda não tem indicações",
                                description = "Compartilhe seu link ou indique uma maquininha para acompanhar seus ganhos por aqui.",
                                actionLabel = null,
                                onActionClick = null,
                                testTag = "empty_dataset_state",
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }

                    ReferralsContentState.EmptyFilterResult -> {
                        item(key = "empty_filter", contentType = "feedback") {
                            ReferralsFeedbackState(
                                title = "Nenhuma indicação encontrada",
                                description = "Não encontramos registros para os filtros selecionados.",
                                actionLabel = "Limpar filtros",
                                onActionClick = { onEvent(ReferralsUiEvent.ClearFilters) },
                                testTag = "empty_filter_state",
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }

                    is ReferralsContentState.Loaded -> {
                        content.groups.forEachIndexed { index, group ->
                            item(
                                key = "header_${group.date}",
                                contentType = "date_header",
                            ) {
                                val headerText = localeFormatter.formatGroupHeaderDate(
                                    date = group.date,
                                    isToday = group.isToday,
                                    isYesterday = group.isYesterday,
                                )
                                Text(
                                    text = headerText,
                                    style = dateHeaderStyle,
                                    color = TonColors.TextSecondary,
                                    modifier = Modifier
                                        .padding(
                                            top = if (index == 0) 8.dp else 14.dp,
                                            bottom = 2.dp,
                                            start = 2.dp,
                                        )
                                        .semantics { heading() }
                                        .testTag("date_header_${group.date}"),
                                )
                            }

                            items(
                                items = group.items,
                                key = { it.id },
                                contentType = { "referral_item" },
                            ) { referral ->
                                val itemClick = remember(referral.id, onReferralClick) {
                                    { onReferralClick(referral.id) }
                                }
                                ReferralItemCard(
                                    referral = referral,
                                    formattedAmount = localeFormatter.formatCurrency(referral.amountCents),
                                    isValuesVisible = uiState.isValuesVisible,
                                    onClick = itemClick,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    when (activeSheet) {
        ActiveSheet.PERIOD -> {
            PeriodFilterSheet(
                selectedPeriod = uiState.filter.period,
                customDateRange = uiState.filter.customDateRange,
                onSelect = { onEvent(ReferralsUiEvent.SelectPeriod(it)) },
                onSelectCustom = { activeSheet = ActiveSheet.CUSTOM_DATE_RANGE },
                onDismiss = { activeSheet = null },
            )
        }

        ActiveSheet.CUSTOM_DATE_RANGE -> {
            CustomDateRangeDialog(
                initialRange = uiState.filter.customDateRange,
                referenceDate = referenceDate,
                onConfirm = { range -> onEvent(ReferralsUiEvent.SelectCustomDateRange(range)) },
                onDismiss = { activeSheet = null },
            )
        }

        ActiveSheet.STATUS -> {
            StatusFilterSheet(
                selectedStatuses = uiState.filter.statuses,
                onToggleStatus = { onEvent(ReferralsUiEvent.ToggleStatus(it)) },
                onClearStatuses = { onEvent(ReferralsUiEvent.ClearStatuses) },
                onDismiss = { activeSheet = null },
            )
        }

        ActiveSheet.ALL_FILTERS -> {
            AllFiltersSheet(
                currentFilter = uiState.filter,
                onApply = { channels, paymentMethods ->
                    onEvent(
                        ReferralsUiEvent.ApplyExtraFilters(
                            channels = channels,
                            paymentMethods = paymentMethods,
                        ),
                    )
                },
                onClearAll = { onEvent(ReferralsUiEvent.ClearExtraFilters) },
                onDismiss = { activeSheet = null },
            )
        }

        null -> Unit
    }
}

@ScreenSizePreviews
@Composable
private fun ReferralsScreenLoadedPreview() {
    TonTheme {
        ReferralsScreen(
            uiState = ReferralsUiState(
                content = ReferralsContentState.Loaded(PreviewFixtures.sampleGroups),
                summary = PreviewFixtures.sampleSummary,
                isValuesVisible = true,
            ),
            localeFormatter = createLocaleFormatter(),
            onEvent = {},
            onReferralClick = {},
        )
    }
}

@Preview(name = "Valores ocultos", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ReferralsScreenHiddenValuesPreview() {
    TonTheme {
        ReferralsScreen(
            uiState = ReferralsUiState(
                content = ReferralsContentState.Loaded(PreviewFixtures.sampleGroups),
                summary = PreviewFixtures.sampleSummary,
                isValuesVisible = false,
            ),
            localeFormatter = createLocaleFormatter(),
            onEvent = {},
            onReferralClick = {},
        )
    }
}

@Preview(name = "Filtros ativos", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ReferralsScreenFilteredPreview() {
    TonTheme {
        ReferralsScreen(
            uiState = ReferralsUiState(
                filter = ReferralFilter(
                    period = PeriodFilter.CUSTOM,
                    customDateRange = PreviewFixtures.customRange,
                    statuses = setOf(ReferralStatus.VALID),
                    channels = setOf(ReferralChannel.REFERRAL_LINK),
                    paymentMethods = setOf(PaymentMethod.BOLETO),
                ),
                content = ReferralsContentState.Loaded(PreviewFixtures.sampleGroups.take(1)),
                summary = ReferralSummary(validCount = 1, validTotalCents = 31000L),
                isValuesVisible = true,
            ),
            localeFormatter = createLocaleFormatter(),
            onEvent = {},
            onReferralClick = {},
        )
    }
}

@Preview(name = "Carregando", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ReferralsScreenLoadingPreview() {
    TonTheme {
        ReferralsScreen(
            uiState = ReferralsUiState(
                content = ReferralsContentState.Loading,
                summary = ReferralSummary(validCount = 0, validTotalCents = 0L),
            ),
            localeFormatter = createLocaleFormatter(),
            onEvent = {},
            onReferralClick = {},
        )
    }
}

@Preview(name = "Sem resultados no filtro", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ReferralsScreenEmptyFilterPreview() {
    TonTheme {
        ReferralsScreen(
            uiState = ReferralsUiState(
                filter = ReferralFilter(
                    period = PeriodFilter.LAST_30_DAYS,
                    statuses = setOf(ReferralStatus.INVALID),
                ),
                content = ReferralsContentState.EmptyFilterResult,
                summary = ReferralSummary(validCount = 0, validTotalCents = 0L),
            ),
            localeFormatter = createLocaleFormatter(),
            onEvent = {},
            onReferralClick = {},
        )
    }
}

@Preview(name = "Sem indicações", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ReferralsScreenEmptyDatasetPreview() {
    TonTheme {
        ReferralsScreen(
            uiState = ReferralsUiState(
                content = ReferralsContentState.EmptyDataset,
                summary = ReferralSummary(validCount = 0, validTotalCents = 0L),
            ),
            localeFormatter = createLocaleFormatter(),
            onEvent = {},
            onReferralClick = {},
        )
    }
}

@Preview(name = "Erro ao carregar", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ReferralsScreenErrorPreview() {
    TonTheme {
        ReferralsScreen(
            uiState = ReferralsUiState(
                content = ReferralsContentState.Error("Não foi possível carregar os dados das indicações."),
                summary = ReferralSummary(validCount = 0, validTotalCents = 0L),
            ),
            localeFormatter = createLocaleFormatter(),
            onEvent = {},
            onReferralClick = {},
        )
    }
}
