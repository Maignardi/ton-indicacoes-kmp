package br.com.maignardi.indicacoes.data.mapper

import br.com.maignardi.indicacoes.data.dto.StatementDto
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import kotlin.math.roundToLong
import kotlin.time.Instant

class StatementMapper {

    fun toDomainOrNull(dto: StatementDto): Referral? {
        val id = dto.id.trim().ifEmpty { return null }
        val name = dto.name.trim().ifEmpty { return null }
        val product = dto.product.trim().ifEmpty { return null }

        if (!dto.amount.isFinite() || dto.amount < 0.0) return null
        val amountCents = (dto.amount * 100.0).roundToLong()

        val channel = ReferralChannel.entries.firstOrNull { it.name == dto.channel.trim() }
            ?: return null
        val paymentMethod = PaymentMethod.entries.firstOrNull { it.name == dto.paymentMethod.trim() }
            ?: return null
        val status = ReferralStatus.entries.firstOrNull { it.name == dto.status.trim() }
            ?: return null
        val createdAt = runCatching { Instant.parse(dto.createdAt.trim()) }.getOrNull()
            ?: return null

        return Referral(
            id = id,
            name = name,
            product = product,
            channel = channel,
            paymentMethod = paymentMethod,
            amountCents = amountCents,
            status = status,
            createdAt = createdAt,
        )
    }
}
