package br.com.maignardi.indicacoes.presentation.referrals.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun ReferralsLoadingSkeleton(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("loading_state")
            .graphicsLayer { this.alpha = alpha },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(5) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = TonColors.Surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(TonColors.SurfaceSubtle),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(TonColors.SurfaceSubtle),
                        )
                        Box(
                            modifier = Modifier
                                .width(85.dp)
                                .height(11.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(TonColors.SurfaceSubtle),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(TonColors.SurfaceSubtle),
                        )
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(50))
                                .background(TonColors.SurfaceSubtle),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReferralsFeedbackState(
    title: String,
    description: String,
    actionLabel: String?,
    onActionClick: (() -> Unit)?,
    testTag: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = TonColors.Surface,
        border = BorderStroke(1.dp, TonColors.Border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isError) TonColors.BadgeErrorBg else TonColors.SurfaceSubtle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isError) TonIcons.AlertCircle else TonIcons.Filter,
                    contentDescription = null,
                    tint = if (isError) TonColors.BadgeErrorText else TonColors.TextSecondary,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TonColors.TextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TonColors.TextSecondary,
                textAlign = TextAlign.Center,
            )

            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TonColors.GreenBrand),
                    modifier = Modifier.testTag("${testTag}_action"),
                ) {
                    Text(actionLabel)
                }
            }
        }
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

@ComponentPreviews
@Composable
private fun ReferralsLoadingSkeletonPreview() {
    TonTheme {
        Box(
            modifier = Modifier
                .background(TonColors.Background)
                .padding(16.dp),
        ) {
            ReferralsLoadingSkeleton()
        }
    }
}

@ComponentPreviews
@Composable
private fun ReferralsFeedbackStatesPreview() {
    TonTheme {
        Column(
            modifier = Modifier
                .background(TonColors.Background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ReferralsFeedbackState(
                title = "Nenhuma indicação encontrada",
                description = "Não encontramos registros para os filtros selecionados.",
                actionLabel = "Limpar filtros",
                onActionClick = {},
                testTag = "preview_empty",
            )
            ReferralsFeedbackState(
                title = "Erro ao carregar indicações",
                description = "Verifique os dados e tente novamente.",
                actionLabel = "Tentar novamente",
                onActionClick = {},
                testTag = "preview_error",
                isError = true,
            )
        }
    }
}
