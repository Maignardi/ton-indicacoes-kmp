package br.com.maignardi.indicacoes.data

import br.com.maignardi.indicacoes.data.dto.StatementDto
import br.com.maignardi.indicacoes.data.mapper.StatementMapper
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

class StatementMapperTest {

    private val mapper = StatementMapper()

    private fun validDto() = StatementDto(
        id = "ind_001",
        name = "Gabrielle V",
        product = "T3 Ton Max",
        channel = "REFERRAL_LINK",
        paymentMethod = "BOLETO",
        amount = 310.0,
        status = "VALID",
        createdAt = "2026-03-12T14:42:10Z",
    )

    @Test
    fun mapsValidDtoAndRoundsAmountToCents() {
        val result = mapper.toDomainOrNull(validDto().copy(amount = 310.55))

        assertNotNull(result)
        assertEquals("ind_001", result.id)
        assertEquals("Gabrielle V", result.name)
        assertEquals("T3 Ton Max", result.product)
        assertEquals(ReferralChannel.REFERRAL_LINK, result.channel)
        assertEquals(PaymentMethod.BOLETO, result.paymentMethod)
        assertEquals(31055L, result.amountCents)
        assertEquals(ReferralStatus.VALID, result.status)
        assertEquals(Instant.parse("2026-03-12T14:42:10Z"), result.createdAt)
    }

    @Test
    fun discardsNegativeAndNonFiniteAmounts() {
        assertNull(mapper.toDomainOrNull(validDto().copy(amount = -10.0)))
        assertNull(mapper.toDomainOrNull(validDto().copy(amount = Double.NaN)))
        assertNull(mapper.toDomainOrNull(validDto().copy(amount = Double.POSITIVE_INFINITY)))
    }

    @Test
    fun discardsBlankRequiredFields() {
        assertNull(mapper.toDomainOrNull(validDto().copy(id = "   ")))
        assertNull(mapper.toDomainOrNull(validDto().copy(name = "")))
        assertNull(mapper.toDomainOrNull(validDto().copy(product = " ")))
    }

    @Test
    fun discardsUnknownEnumsAndInvalidTimestamp() {
        assertNull(mapper.toDomainOrNull(validDto().copy(status = "UNKNOWN")))
        assertNull(mapper.toDomainOrNull(validDto().copy(channel = "UNKNOWN")))
        assertNull(mapper.toDomainOrNull(validDto().copy(paymentMethod = "PIX")))
        assertNull(mapper.toDomainOrNull(validDto().copy(createdAt = "not-a-date")))
    }
}
