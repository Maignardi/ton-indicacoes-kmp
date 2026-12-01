package br.com.maignardi.indicacoes.presentation.referrals

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.model.ReferralSummary
import br.com.maignardi.indicacoes.platform.createLocaleFormatter
import br.com.maignardi.indicacoes.presentation.detail.ReferralDetailScreen
import br.com.maignardi.indicacoes.presentation.preview.ComponentPreviews
import br.com.maignardi.indicacoes.presentation.preview.PreviewFixtures
import br.com.maignardi.indicacoes.presentation.preview.ScreenSizePreviews
import br.com.maignardi.indicacoes.presentation.referrals.components.AllFiltersSheetContent
import br.com.maignardi.indicacoes.presentation.referrals.components.PeriodFilterSheetContent
import br.com.maignardi.indicacoes.presentation.referrals.components.StatusFilterSheetContent
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import br.com.maignardi.indicacoes.presentation.theme.TonTheme

@ScreenSizePreviews
@Composable
fun ReferralsMockupPreview() {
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

@Preview(name = "Lista - Valores ocultos", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
fun ReferralsHiddenValuesPreview() {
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

@Preview(name = "Lista - Vazia no filtro", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
fun ReferralsEmptyFilterPreview() {
    TonTheme {
        ReferralsScreen(
            uiState = ReferralsUiState(
                filter = ReferralFilter(
                    period = PeriodFilter.CUSTOM,
                    customDateRange = PreviewFixtures.customRange,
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

@Preview(name = "Lista - Carregando", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
fun ReferralsLoadingPreview() {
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

@Preview(name = "Lista - Erro", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
fun ReferralsErrorPreview() {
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

@ScreenSizePreviews
@Composable
fun ReferralDetailMockupPreview() {
    TonTheme {
        ReferralDetailScreen(
            uiState = br.com.maignardi.indicacoes.presentation.detail.ReferralDetailUiState.Loaded(
                PreviewFixtures.inReviewReferral,
            ),
            isValuesVisible = true,
            localeFormatter = createLocaleFormatter(),
            timeZone = PreviewFixtures.timeZone,
            onBackClick = {},
        )
    }
}

@Preview(name = "Detalhe - Válida", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
fun ReferralDetailValidAndroidPreview() {
    TonTheme {
        ReferralDetailScreen(
            uiState = br.com.maignardi.indicacoes.presentation.detail.ReferralDetailUiState.Loaded(
                PreviewFixtures.validReferral,
            ),
            isValuesVisible = true,
            localeFormatter = createLocaleFormatter(),
            timeZone = PreviewFixtures.timeZone,
            onBackClick = {},
        )
    }
}

@Preview(name = "Detalhe - Estornada", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
fun ReferralDetailReversedAndroidPreview() {
    TonTheme {
        ReferralDetailScreen(
            uiState = br.com.maignardi.indicacoes.presentation.detail.ReferralDetailUiState.Loaded(
                PreviewFixtures.reversedReferral,
            ),
            isValuesVisible = true,
            localeFormatter = createLocaleFormatter(),
            timeZone = PreviewFixtures.timeZone,
            onBackClick = {},
        )
    }
}

@ComponentPreviews
@Composable
fun PeriodSheetAndroidPreview() {
    TonTheme {
        Surface(color = TonColors.Surface) {
            PeriodFilterSheetContent(
                selectedPeriod = PeriodFilter.LAST_30_DAYS,
                customDateRange = PreviewFixtures.customRange,
                onSelect = {},
                onSelectCustom = {},
                onDismiss = {},
            )
        }
    }
}

@ComponentPreviews
@Composable
fun StatusSheetAndroidPreview() {
    TonTheme {
        Surface(color = TonColors.Surface) {
            StatusFilterSheetContent(
                selectedStatuses = setOf(ReferralStatus.VALID, ReferralStatus.PENDING),
                onToggleStatus = {},
                onClearStatuses = {},
                onDismiss = {},
            )
        }
    }
}

@ComponentPreviews
@Composable
fun AllFiltersSheetAndroidPreview() {
    TonTheme {
        Surface(color = TonColors.Surface) {
            AllFiltersSheetContent(
                currentFilter = ReferralFilter(
                    channels = setOf(ReferralChannel.REFERRAL_LINK),
                    paymentMethods = setOf(PaymentMethod.BOLETO),
                ),
                onApply = { _, _ -> },
                onClearAll = {},
                onDismiss = {},
            )
        }
    }
}
