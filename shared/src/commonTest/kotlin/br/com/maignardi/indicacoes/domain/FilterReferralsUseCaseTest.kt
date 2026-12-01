package br.com.maignardi.indicacoes.domain

import br.com.maignardi.indicacoes.domain.model.DateRange
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.usecase.FilterReferralsUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

class FilterReferralsUseCaseTest {

    private val useCase = FilterReferralsUseCase()
    private val brt = TimeZone.of("America/Sao_Paulo")
    private val referenceDate = LocalDate(2026, 3, 12)

    private fun referral(
        id: String,
        createdAt: String,
        status: ReferralStatus = ReferralStatus.VALID,
        channel: ReferralChannel = ReferralChannel.REFERRAL_LINK,
        paymentMethod: PaymentMethod = PaymentMethod.BOLETO,
        amountCents: Long = 31000L,
    ) = Referral(
        id = id,
        name = "Partner $id",
        product = "T3 Ton Max",
        channel = channel,
        paymentMethod = paymentMethod,
        amountCents = amountCents,
        status = status,
        createdAt = Instant.parse(createdAt),
    )

    @Test
    fun currentMonthRespectsTimezoneBoundary() {
        val marchItem = referral("ind_018", "2026-03-01T14:05:52Z")
        val lateFebInBrt = referral("ind_019", "2026-03-01T01:30:17Z")
        val febItem = referral("ind_020", "2026-02-27T13:12:08Z")

        val result = useCase(
            referrals = listOf(marchItem, lateFebInBrt, febItem),
            filter = ReferralFilter(period = PeriodFilter.CURRENT_MONTH),
            referenceDate = referenceDate,
            timeZone = brt,
        )

        assertEquals(listOf("ind_018"), result.map { it.id })
    }

    @Test
    fun previousMonthIncludesUtcMidnightRolloverIntoFebruary() {
        val marchItem = referral("ind_018", "2026-03-01T14:05:52Z")
        val lateFebInBrt = referral("ind_019", "2026-03-01T01:30:17Z")
        val febItem = referral("ind_020", "2026-02-27T13:12:08Z")

        val result = useCase(
            referrals = listOf(marchItem, lateFebInBrt, febItem),
            filter = ReferralFilter(period = PeriodFilter.PREVIOUS_MONTH),
            referenceDate = referenceDate,
            timeZone = brt,
        )

        assertEquals(listOf("ind_019", "ind_020"), result.map { it.id })
    }

    @Test
    fun previousMonthHandlesYearTransitionFromJanuaryToDecember() {
        val decItem = referral("dec_1", "2025-12-20T15:00:00Z")
        val janItem = referral("jan_1", "2026-01-05T15:00:00Z")

        val result = useCase(
            referrals = listOf(decItem, janItem),
            filter = ReferralFilter(period = PeriodFilter.PREVIOUS_MONTH),
            referenceDate = LocalDate(2026, 1, 10),
            timeZone = brt,
        )

        assertEquals(listOf("dec_1"), result.map { it.id })
    }

    @Test
    fun last30DaysFiltersCorrectWindow() {
        val items = listOf(
            referral("in_window", "2026-02-11T18:22:31Z"),
            referral("out_window", "2026-02-10T16:05:44Z"),
        )

        val result = useCase(
            referrals = items,
            filter = ReferralFilter(period = PeriodFilter.LAST_30_DAYS),
            referenceDate = referenceDate,
            timeZone = brt,
        )

        assertEquals(listOf("in_window"), result.map { it.id })
    }

    @Test
    fun customDateRangeFiltersInclusivelyAndRespectsTimezone() {
        val items = listOf(
            referral("march_12_in", "2026-03-12T03:20:05Z"),
            referral("march_11_in", "2026-03-12T01:40:12Z"),
            referral("march_10_out", "2026-03-10T19:21:09Z"),
        )

        val result = useCase(
            referrals = items,
            filter = ReferralFilter(
                period = PeriodFilter.CUSTOM,
                customDateRange = DateRange(
                    start = LocalDate(2026, 3, 11),
                    end = LocalDate(2026, 3, 12),
                ),
            ),
            referenceDate = referenceDate,
            timeZone = brt,
        )

        assertEquals(listOf("march_12_in", "march_11_in"), result.map { it.id })
    }

    @Test
    fun dateRangeRejectsStartAfterEnd() {
        assertFailsWith<IllegalArgumentException> {
            DateRange(
                start = LocalDate(2026, 3, 12),
                end = LocalDate(2026, 3, 10),
            )
        }
    }

    @Test
    fun filtersByMultipleStatusesChannelsAndPaymentMethods() {
        val items = listOf(
            referral("1", "2026-03-12T14:00:00Z", ReferralStatus.VALID, ReferralChannel.REFERRAL_LINK, PaymentMethod.BOLETO),
            referral("2", "2026-03-12T13:00:00Z", ReferralStatus.PENDING, ReferralChannel.REFERRAL_LINK, PaymentMethod.CARD),
            referral("3", "2026-03-12T12:00:00Z", ReferralStatus.IN_REVIEW, ReferralChannel.READY_DELIVERY, PaymentMethod.BOLETO),
            referral("4", "2026-03-12T11:00:00Z", ReferralStatus.REVERSED, ReferralChannel.TON_IN_HAND, PaymentMethod.CARD),
        )

        val result = useCase(
            referrals = items,
            filter = ReferralFilter(
                period = PeriodFilter.ALL,
                statuses = setOf(ReferralStatus.VALID, ReferralStatus.PENDING),
                channels = setOf(ReferralChannel.REFERRAL_LINK),
                paymentMethods = setOf(PaymentMethod.CARD),
            ),
            referenceDate = referenceDate,
            timeZone = brt,
        )

        assertEquals(listOf("2"), result.map { it.id })
    }

    @Test
    fun returnsEmptyWhenNoReferralMatchesCombinedFilters() {
        val items = listOf(
            referral("1", "2026-03-12T14:00:00Z", ReferralStatus.VALID),
        )

        val result = useCase(
            referrals = items,
            filter = ReferralFilter(
                period = PeriodFilter.PREVIOUS_MONTH,
                statuses = setOf(ReferralStatus.INVALID),
            ),
            referenceDate = referenceDate,
            timeZone = brt,
        )

        assertTrue(result.isEmpty())
    }
}
