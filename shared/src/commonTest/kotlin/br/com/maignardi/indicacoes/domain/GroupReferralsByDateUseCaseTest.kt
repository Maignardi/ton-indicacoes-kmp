package br.com.maignardi.indicacoes.domain

import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.usecase.GroupReferralsByDateUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

class GroupReferralsByDateUseCaseTest {

    private val useCase = GroupReferralsByDateUseCase()
    private val brt = TimeZone.of("America/Sao_Paulo")
    private val referenceDate = LocalDate(2026, 3, 12)

    private fun referral(id: String, createdAt: String) = Referral(
        id = id,
        name = "Partner $id",
        product = "T3 Ton Max",
        channel = ReferralChannel.REFERRAL_LINK,
        paymentMethod = PaymentMethod.BOLETO,
        amountCents = 31000L,
        status = ReferralStatus.VALID,
        createdAt = Instant.parse(createdAt),
    )

    @Test
    fun groupsByLocalDateInBrtAndSortsDescending() {
        val items = listOf(
            referral("ind_007", "2026-03-11T20:32:00Z"),
            referral("ind_001", "2026-03-12T14:42:10Z"),
            referral("ind_005", "2026-03-12T01:40:12Z"),
            referral("ind_004", "2026-03-12T03:20:05Z"),
            referral("ind_006", "2026-03-12T00:15:50Z"),
            referral("ind_009", "2026-03-10T19:21:09Z"),
        )

        val groups = useCase(
            referrals = items,
            referenceDate = referenceDate,
            timeZone = brt,
        )

        assertEquals(3, groups.size)

        assertEquals(LocalDate(2026, 3, 12), groups[0].date)
        assertTrue(groups[0].isToday)
        assertFalse(groups[0].isYesterday)
        assertEquals(listOf("ind_001", "ind_004"), groups[0].items.map { it.id })

        assertEquals(LocalDate(2026, 3, 11), groups[1].date)
        assertFalse(groups[1].isToday)
        assertTrue(groups[1].isYesterday)
        assertEquals(listOf("ind_005", "ind_006", "ind_007"), groups[1].items.map { it.id })

        assertEquals(LocalDate(2026, 3, 10), groups[2].date)
        assertFalse(groups[2].isToday)
        assertFalse(groups[2].isYesterday)
        assertEquals(listOf("ind_009"), groups[2].items.map { it.id })
    }

    @Test
    fun returnsEmptyListWhenInputIsEmpty() {
        val groups = useCase(
            referrals = emptyList(),
            referenceDate = referenceDate,
            timeZone = brt,
        )

        assertTrue(groups.isEmpty())
    }
}
