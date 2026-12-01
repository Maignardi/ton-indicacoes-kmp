package br.com.maignardi.indicacoes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralGroup
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.model.ReferralSummary
import br.com.maignardi.indicacoes.platform.LocaleFormatter
import br.com.maignardi.indicacoes.presentation.referrals.HIDDEN_CURRENCY_MASK
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsContentState
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsScreen
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsUiEvent
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsUiState
import br.com.maignardi.indicacoes.presentation.theme.TonTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

@OptIn(ExperimentalTestApi::class)
class ReferralsScreenUiTest {

    private val fakeFormatter = object : LocaleFormatter {
        override fun formatCurrency(amountCents: Long): String {
            val whole = amountCents / 100
            val cents = (amountCents % 100).toString().padStart(2, '0')
            return "R$ $whole,$cents"
        }

        override fun formatGroupHeaderDate(
            date: LocalDate,
            isToday: Boolean,
            isYesterday: Boolean,
        ): String = if (isToday) "HOJE, 12 MARÇO 2026" else "11 MARÇO 2026"

        override fun formatDateTime(instant: Instant, timeZone: TimeZone): String = "12/03/2026 11:42"
    }

    private val sampleGroup = ReferralGroup(
        date = LocalDate(2026, 3, 12),
        isToday = true,
        isYesterday = false,
        items = listOf(
            Referral(
                id = "ind_001",
                name = "Gabrielle V",
                product = "T3 Ton Max",
                channel = ReferralChannel.REFERRAL_LINK,
                paymentMethod = PaymentMethod.BOLETO,
                amountCents = 31000L,
                status = ReferralStatus.VALID,
                createdAt = Instant.parse("2026-03-12T14:42:10Z"),
            ),
        ),
    )

    @Test
    fun displaysSummaryAndMasksValuesWhenVisibilityToggled() = runComposeUiTest {
        var state by mutableStateOf(
            ReferralsUiState(
                content = ReferralsContentState.Loaded(listOf(sampleGroup)),
                summary = ReferralSummary(validCount = 4, validTotalCents = 366000L),
                isValuesVisible = true,
            ),
        )

        setContent {
            TonTheme {
                ReferralsScreen(
                    uiState = state,
                    localeFormatter = fakeFormatter,
                    onEvent = { event ->
                        if (event == ReferralsUiEvent.ToggleValuesVisibility) {
                            state = state.copy(isValuesVisible = !state.isValuesVisible)
                        }
                    },
                    onReferralClick = {},
                )
            }
        }

        onNodeWithTag("summary_valid_count", useUnmergedTree = true).assertTextEquals("4")
        onNodeWithTag("summary_total_amount", useUnmergedTree = true).assertTextEquals("R$ 3660,00")
        onNodeWithTag("referral_item_ind_001").assertIsDisplayed()

        onNodeWithTag("toggle_visibility_button").performClick()

        onNodeWithTag("summary_total_amount", useUnmergedTree = true).assertTextEquals(HIDDEN_CURRENCY_MASK)
    }

    @Test
    fun statusFilterSheetEmitsToggleStatusEvent() = runComposeUiTest {
        var lastEvent: ReferralsUiEvent? = null

        setContent {
            TonTheme {
                ReferralsScreen(
                    uiState = ReferralsUiState(
                        content = ReferralsContentState.Loaded(listOf(sampleGroup)),
                        summary = ReferralSummary(validCount = 1, validTotalCents = 31000L),
                    ),
                    localeFormatter = fakeFormatter,
                    onEvent = { lastEvent = it },
                    onReferralClick = {},
                )
            }
        }

        onNodeWithTag("filter_status_chip").performClick()
        onNodeWithTag("status_option_VALID").performClick()

        assertEquals(ReferralsUiEvent.ToggleStatus(ReferralStatus.VALID), lastEvent)
    }

    @Test
    fun invokesCallbackWhenReferralCardClicked() = runComposeUiTest {
        var clickedId: String? = null

        setContent {
            TonTheme {
                ReferralsScreen(
                    uiState = ReferralsUiState(
                        content = ReferralsContentState.Loaded(listOf(sampleGroup)),
                        summary = ReferralSummary(validCount = 1, validTotalCents = 31000L),
                    ),
                    localeFormatter = fakeFormatter,
                    onEvent = {},
                    onReferralClick = { clickedId = it },
                )
            }
        }

        onNodeWithTag("referral_item_ind_001").performClick()
        assertEquals("ind_001", clickedId)
    }

    @Test
    fun emptyFilterStateTriggersClearFiltersEvent() = runComposeUiTest {
        var lastEvent: ReferralsUiEvent? = null

        setContent {
            TonTheme {
                ReferralsScreen(
                    uiState = ReferralsUiState(
                        content = ReferralsContentState.EmptyFilterResult,
                        summary = ReferralSummary(validCount = 0, validTotalCents = 0L),
                    ),
                    localeFormatter = fakeFormatter,
                    onEvent = { lastEvent = it },
                    onReferralClick = {},
                )
            }
        }

        onNodeWithText("Nenhuma indicação encontrada").assertIsDisplayed()
        onNodeWithTag("empty_filter_state_action").performClick()
        assertEquals(ReferralsUiEvent.ClearFilters, lastEvent)
    }
}
