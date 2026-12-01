package br.com.maignardi.indicacoes.presentation.preview

import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import br.com.maignardi.indicacoes.domain.model.DateRange
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralGroup
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.model.ReferralSummary
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Celular pequeno", widthDp = 360, heightDp = 740, showBackground = true)
@Preview(name = "Celular", device = Devices.PHONE, showBackground = true)
@Preview(name = "Celular - Fonte grande", widthDp = 390, heightDp = 844, fontScale = 1.3f, showBackground = true)
@Preview(name = "Dobrável", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "Tablet Retrato", device = "spec:width=800dp,height=1280dp,dpi=240", showBackground = true)
@Preview(name = "Tablet Paisagem", device = Devices.TABLET, showBackground = true)
annotation class ScreenSizePreviews

@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Compacto", widthDp = 340, showBackground = true)
@Preview(name = "Celular", widthDp = 390, showBackground = true)
@Preview(name = "Fonte grande", widthDp = 390, fontScale = 1.3f, showBackground = true)
@Preview(name = "Tablet", widthDp = 720, showBackground = true)
annotation class ComponentPreviews

internal object PreviewFixtures {
    val timeZone: TimeZone = TimeZone.of("America/Sao_Paulo")
    val referenceDate: LocalDate = LocalDate(2026, 3, 12)
    val customRange: DateRange = DateRange(
        start = LocalDate(2026, 2, 1),
        end = LocalDate(2026, 3, 12),
    )

    val validReferral = Referral(
        id = "ind_001",
        name = "Gabrielle V",
        product = "T3 Ton Max",
        channel = ReferralChannel.REFERRAL_LINK,
        paymentMethod = PaymentMethod.BOLETO,
        amountCents = 31000L,
        status = ReferralStatus.VALID,
        createdAt = Instant.parse("2026-03-12T14:42:10Z"),
    )

    val pendingReferral = Referral(
        id = "ind_002",
        name = "Joca C",
        product = "T3 Ton Max",
        channel = ReferralChannel.REFERRAL_LINK,
        paymentMethod = PaymentMethod.CARD,
        amountCents = 31000L,
        status = ReferralStatus.PENDING,
        createdAt = Instant.parse("2026-03-12T13:15:33Z"),
    )

    val pendingBoletoReferral = Referral(
        id = "ind_003",
        name = "Thay S",
        product = "T3 Ton Max",
        channel = ReferralChannel.REFERRAL_LINK,
        paymentMethod = PaymentMethod.BOLETO,
        amountCents = 31000L,
        status = ReferralStatus.PENDING,
        createdAt = Instant.parse("2026-03-12T12:05:48Z"),
    )

    val inReviewReferral = Referral(
        id = "ind_004",
        name = "Uira S",
        product = "T3 Ton Max",
        channel = ReferralChannel.READY_DELIVERY,
        paymentMethod = PaymentMethod.CARD,
        amountCents = 31000L,
        status = ReferralStatus.IN_REVIEW,
        createdAt = Instant.parse("2026-03-12T03:20:05Z"),
    )

    val reversedReferral = Referral(
        id = "ind_005",
        name = "Igor C",
        product = "T3 Ton Max",
        channel = ReferralChannel.READY_DELIVERY,
        paymentMethod = PaymentMethod.BOLETO,
        amountCents = 31000L,
        status = ReferralStatus.REVERSED,
        createdAt = Instant.parse("2026-03-12T01:40:12Z"),
    )

    val reversedCardReferral = Referral(
        id = "ind_006",
        name = "Maria A",
        product = "T3 Ton Max",
        channel = ReferralChannel.READY_DELIVERY,
        paymentMethod = PaymentMethod.CARD,
        amountCents = 31000L,
        status = ReferralStatus.REVERSED,
        createdAt = Instant.parse("2026-03-12T00:15:50Z"),
    )

    val validTonInHandReferral = Referral(
        id = "ind_007",
        name = "João B",
        product = "T3 Ton Max",
        channel = ReferralChannel.TON_IN_HAND,
        paymentMethod = PaymentMethod.BOLETO,
        amountCents = 31000L,
        status = ReferralStatus.VALID,
        createdAt = Instant.parse("2026-03-11T20:32:00Z"),
    )

    val invalidReferral = Referral(
        id = "ind_008",
        name = "Lucas D",
        product = "T3 Ton Max",
        channel = ReferralChannel.TON_IN_HAND,
        paymentMethod = PaymentMethod.CARD,
        amountCents = 31000L,
        status = ReferralStatus.INVALID,
        createdAt = Instant.parse("2026-03-11T17:08:27Z"),
    )

    val sampleSummary = ReferralSummary(validCount = 4, validTotalCents = 366000L)

    val sampleGroups: List<ReferralGroup> = listOf(
        ReferralGroup(
            date = LocalDate(2026, 3, 12),
            isToday = true,
            isYesterday = false,
            items = listOf(
                validReferral,
                pendingReferral,
                pendingBoletoReferral,
                inReviewReferral,
            ),
        ),
        ReferralGroup(
            date = LocalDate(2026, 3, 11),
            isToday = false,
            isYesterday = true,
            items = listOf(
                reversedReferral,
                reversedCardReferral,
                validTonInHandReferral,
                invalidReferral,
            ),
        ),
    )
}
