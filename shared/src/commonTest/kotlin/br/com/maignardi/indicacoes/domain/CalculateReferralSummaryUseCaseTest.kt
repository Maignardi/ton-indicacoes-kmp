package br.com.maignardi.indicacoes.domain

import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.usecase.CalculateReferralSummaryUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class CalculateReferralSummaryUseCaseTest {

    private val useCase = CalculateReferralSummaryUseCase()

    private fun referral(id: String, status: ReferralStatus, amountCents: Long) = Referral(
        id = id,
        name = "Partner $id",
        product = "T3 Ton Max",
        channel = ReferralChannel.REFERRAL_LINK,
        paymentMethod = PaymentMethod.BOLETO,
        amountCents = amountCents,
        status = status,
        createdAt = Instant.parse("2026-03-12T12:00:00Z"),
    )

    @Test
    fun sumsOnlyValidReferralsMatchingMarchDataset() {
        val items = listOf(
            referral("ind_001", ReferralStatus.VALID, 31000L),
            referral("ind_002", ReferralStatus.PENDING, 31000L),
            referral("ind_004", ReferralStatus.IN_REVIEW, 31000L),
            referral("ind_005", ReferralStatus.REVERSED, 31000L),
            referral("ind_007", ReferralStatus.VALID, 31000L),
            referral("ind_008", ReferralStatus.INVALID, 31000L),
            referral("ind_012", ReferralStatus.VALID, 220000L),
            referral("ind_014", ReferralStatus.VALID, 84000L),
        )

        val summary = useCase(items)

        assertEquals(4, summary.validCount)
        assertEquals(366000L, summary.validTotalCents)
    }

    @Test
    fun maintainsExactCentsPrecisionWithoutFloatingPointDrift() {
        val items = listOf(
            referral("1", ReferralStatus.VALID, 10L),
            referral("2", ReferralStatus.VALID, 20L),
        )

        val summary = useCase(items)

        assertEquals(2, summary.validCount)
        assertEquals(30L, summary.validTotalCents)
    }

    @Test
    fun returnsZeroWhenNoValidReferralsExist() {
        val items = listOf(
            referral("1", ReferralStatus.PENDING, 31000L),
            referral("2", ReferralStatus.REVERSED, 84000L),
        )

        val summary = useCase(items)

        assertEquals(0, summary.validCount)
        assertEquals(0L, summary.validTotalCents)
    }
}
