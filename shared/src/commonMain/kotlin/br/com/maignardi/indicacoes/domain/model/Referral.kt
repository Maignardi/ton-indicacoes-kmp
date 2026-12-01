package br.com.maignardi.indicacoes.domain.model

import kotlin.time.Instant

data class Referral(
    val id: String,
    val name: String,
    val product: String,
    val channel: ReferralChannel,
    val paymentMethod: PaymentMethod,
    val amountCents: Long,
    val status: ReferralStatus,
    val createdAt: Instant,
)

enum class ReferralStatus {
    VALID,
    PENDING,
    IN_REVIEW,
    REVERSED,
    INVALID,
}

enum class ReferralChannel {
    REFERRAL_LINK,
    READY_DELIVERY,
    TON_IN_HAND,
}

enum class PaymentMethod {
    BOLETO,
    CARD,
}
