package br.com.maignardi.indicacoes.presentation.referrals

import androidx.compose.ui.graphics.Color
import br.com.maignardi.indicacoes.domain.model.DateRange
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

val ReferralFilter.hasActiveStatusFilter: Boolean
    get() = statuses.isNotEmpty()

val ReferralFilter.activeExtraFiltersCount: Int
    get() = channels.size + paymentMethods.size

fun PeriodFilter.label(): String = when (this) {
    PeriodFilter.CURRENT_MONTH -> "Mês atual"
    PeriodFilter.PREVIOUS_MONTH -> "Mês anterior"
    PeriodFilter.LAST_30_DAYS -> "Últimos 30 dias"
    PeriodFilter.CUSTOM -> "Personalizado"
    PeriodFilter.ALL -> "Todo o período"
}

fun DateRange.formatShort(): String = "${start.formatDayMonth()} – ${end.formatDayMonth()}"

fun DateRange.formatFull(): String = "${start.formatDayMonthYear()} – ${end.formatDayMonthYear()}"

private fun LocalDate.formatDayMonth(): String {
    val d = day.toString().padStart(2, '0')
    val m = month.number.toString().padStart(2, '0')
    return "$d/$m"
}

private fun LocalDate.formatDayMonthYear(): String {
    val d = day.toString().padStart(2, '0')
    val m = month.number.toString().padStart(2, '0')
    return "$d/$m/$year"
}

fun ReferralStatus.label(): String = when (this) {
    ReferralStatus.VALID -> "Válida"
    ReferralStatus.PENDING -> "Pendente"
    ReferralStatus.IN_REVIEW -> "Em análise"
    ReferralStatus.REVERSED -> "Estornada"
    ReferralStatus.INVALID -> "Inválida"
}

fun ReferralStatus.detailHeadline(): String = when (this) {
    ReferralStatus.VALID -> "Comissão confirmada"
    ReferralStatus.PENDING -> "Aguardando confirmação"
    ReferralStatus.IN_REVIEW -> "Validação em andamento"
    ReferralStatus.REVERSED -> "Compra estornada"
    ReferralStatus.INVALID -> "Indicação não elegível"
}

fun ReferralStatus.description(): String = when (this) {
    ReferralStatus.VALID -> "Indicação confirmada. Este valor compõe o total a receber no período."
    ReferralStatus.PENDING -> "Aguardando confirmação do pagamento ou ativação do produto pelo cliente."
    ReferralStatus.IN_REVIEW -> "Em verificação de segurança e elegibilidade antes da liberação da comissão."
    ReferralStatus.REVERSED -> "A compra foi cancelada ou estornada e a comissão não será creditada."
    ReferralStatus.INVALID -> "A indicação não atendeu aos critérios do programa de parceiros."
}

fun ReferralStatus.badgeColors(): Pair<Color, Color> = when (this) {
    ReferralStatus.VALID -> TonColors.BadgeValidBg to TonColors.BadgeValidText
    ReferralStatus.PENDING -> TonColors.BadgePendingBg to TonColors.BadgePendingText
    ReferralStatus.IN_REVIEW -> TonColors.BadgeReviewBg to TonColors.BadgeReviewText
    ReferralStatus.REVERSED -> TonColors.BadgeErrorBg to TonColors.BadgeErrorText
    ReferralStatus.INVALID -> TonColors.BadgeErrorBg to TonColors.BadgeErrorText
}

fun ReferralChannel.label(): String = when (this) {
    ReferralChannel.REFERRAL_LINK -> "Link de indicação"
    ReferralChannel.READY_DELIVERY -> "Pronta entrega"
    ReferralChannel.TON_IN_HAND -> "Ton na mão"
}

fun PaymentMethod.label(): String = when (this) {
    PaymentMethod.BOLETO -> "Boleto"
    PaymentMethod.CARD -> "Cartão"
}

const val HIDDEN_CURRENCY_MASK = "R$ •••••"
