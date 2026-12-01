package br.com.maignardi.indicacoes.presentation.referrals.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.presentation.components.TonIcons
import br.com.maignardi.indicacoes.presentation.preview.ComponentPreviews
import br.com.maignardi.indicacoes.presentation.preview.PreviewFixtures
import br.com.maignardi.indicacoes.presentation.referrals.HIDDEN_CURRENCY_MASK
import br.com.maignardi.indicacoes.presentation.referrals.badgeColors
import br.com.maignardi.indicacoes.presentation.referrals.label
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import br.com.maignardi.indicacoes.presentation.theme.TonTheme

private val CardShape = RoundedCornerShape(14.dp)
private val BadgeShape = RoundedCornerShape(50)

private val CardNameStyle = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.SemiBold,
    lineHeight = 20.sp,
    color = TonColors.TextPrimary,
)

private val CardProductStyle = TextStyle(
    fontSize = 12.sp,
    fontWeight = FontWeight.Normal,
    lineHeight = 16.sp,
    color = TonColors.TextSecondary,
)

private val CardChannelStyle = TextStyle(
    fontSize = 12.sp,
    fontWeight = FontWeight.Normal,
    lineHeight = 16.sp,
    color = TonColors.TextMuted,
)

private val CardAmountStyle = TextStyle(
    fontSize = 13.5.sp,
    fontWeight = FontWeight.SemiBold,
    lineHeight = 20.sp,
    color = TonColors.TextPrimary,
)

private val BadgeTextStyle = TextStyle(
    fontSize = 11.sp,
    fontWeight = FontWeight.SemiBold,
    lineHeight = 16.sp,
)

@Composable
fun ReferralItemCard(
    referral: Referral,
    formattedAmount: String,
    isValuesVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayedAmount = if (isValuesVisible) formattedAmount else HIDDEN_CURRENCY_MASK
    val spokenAmount = if (isValuesVisible) formattedAmount else "Valor oculto"
    val paymentIcon = when (referral.paymentMethod) {
        PaymentMethod.BOLETO -> TonIcons.Barcode
        PaymentMethod.CARD -> TonIcons.CreditCard
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("referral_item_${referral.id}")
            .semantics(mergeDescendants = true) {
                contentDescription = "${referral.name}, ${referral.product}, ${referral.channel.label()}, " +
                    "${referral.paymentMethod.label()}, $spokenAmount, status ${referral.status.label()}"
            }
            .clip(CardShape)
            .background(TonColors.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = paymentIcon,
            contentDescription = null,
            tint = TonColors.IconMuted,
            modifier = Modifier.size(20.dp),
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = referral.name,
                style = CardNameStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = referral.product,
                style = CardProductStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = referral.channel.label(),
                style = CardChannelStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = displayedAmount,
                style = CardAmountStyle,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(5.dp))
            ReferralStatusBadge(status = referral.status)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = TonIcons.ChevronRight,
            contentDescription = null,
            tint = TonColors.ChevronMuted,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
fun ReferralStatusBadge(
    status: ReferralStatus,
    modifier: Modifier = Modifier,
) {
    val (bgColor, textColor) = status.badgeColors()
    Box(
        modifier = modifier
            .clip(BadgeShape)
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = status.label(),
            style = BadgeTextStyle,
            color = textColor,
            maxLines = 1,
        )
    }
}

@ComponentPreviews
@Composable
private fun ReferralItemCardStatusesPreview() {
    TonTheme {
        Column(
            modifier = Modifier
                .background(TonColors.Background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf(
                PreviewFixtures.validReferral,
                PreviewFixtures.pendingReferral,
                PreviewFixtures.inReviewReferral,
                PreviewFixtures.reversedReferral,
                PreviewFixtures.invalidReferral,
            ).forEach { referral ->
                ReferralItemCard(
                    referral = referral,
                    formattedAmount = "R$ 310,00",
                    isValuesVisible = true,
                    onClick = {},
                )
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun ReferralItemCardHiddenPreview() {
    TonTheme {
        Column(
            modifier = Modifier
                .background(TonColors.Background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ReferralItemCard(
                referral = PreviewFixtures.validReferral,
                formattedAmount = "R$ 310,00",
                isValuesVisible = false,
                onClick = {},
            )
            ReferralItemCard(
                referral = PreviewFixtures.inReviewReferral,
                formattedAmount = "R$ 310,00",
                isValuesVisible = false,
                onClick = {},
            )
        }
    }
}
