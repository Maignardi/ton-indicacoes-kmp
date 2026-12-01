package br.com.maignardi.indicacoes.presentation.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.platform.LocaleFormatter
import br.com.maignardi.indicacoes.platform.createLocaleFormatter
import br.com.maignardi.indicacoes.presentation.components.TonIcons
import br.com.maignardi.indicacoes.presentation.preview.PreviewFixtures
import br.com.maignardi.indicacoes.presentation.preview.ScreenSizePreviews
import br.com.maignardi.indicacoes.presentation.referrals.HIDDEN_CURRENCY_MASK
import br.com.maignardi.indicacoes.presentation.referrals.badgeColors
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralStatusBadge
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralsFeedbackState
import br.com.maignardi.indicacoes.presentation.referrals.components.ReferralsTopBar
import br.com.maignardi.indicacoes.presentation.referrals.description
import br.com.maignardi.indicacoes.presentation.referrals.detailHeadline
import br.com.maignardi.indicacoes.presentation.referrals.label
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import br.com.maignardi.indicacoes.presentation.theme.TonTheme
import br.com.maignardi.indicacoes.resources.Res
import br.com.maignardi.indicacoes.resources.referral_detail_load_error
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.stringResource

@Composable
fun ReferralDetailRouteScreen(
    viewModel: ReferralDetailViewModel,
    isValuesVisible: Boolean,
    localeFormatter: LocaleFormatter,
    timeZone: TimeZone,
    onBackClick: () -> Unit,
    onToggleValuesVisibility: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReferralDetailScreen(
        uiState = uiState,
        isValuesVisible = isValuesVisible,
        localeFormatter = localeFormatter,
        timeZone = timeZone,
        onBackClick = onBackClick,
        onRetry = viewModel::retry,
        onToggleValuesVisibility = onToggleValuesVisibility,
    )
}

@Composable
fun ReferralDetailScreen(
    uiState: ReferralDetailUiState,
    isValuesVisible: Boolean,
    localeFormatter: LocaleFormatter,
    timeZone: TimeZone,
    onBackClick: () -> Unit,
    onRetry: () -> Unit = {},
    onToggleValuesVisibility: () -> Unit = {},
) {
    Scaffold(
        containerColor = TonColors.Background,
        topBar = {
            ReferralsTopBar(
                title = "Detalhes da indicação",
                onBackClick = onBackClick,
                actions = {
                    if (uiState is ReferralDetailUiState.Loaded) {
                        IconButton(onClick = onToggleValuesVisibility) {
                            Icon(
                                imageVector = if (isValuesVisible) TonIcons.EyeOpen else TonIcons.EyeClosed,
                                contentDescription = if (isValuesVisible) "Ocultar valores" else "Mostrar valores",
                                tint = TonColors.TextPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (uiState) {
                ReferralDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("detail_loading"),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = TonColors.GreenBrand)
                    }
                }

                ReferralDetailUiState.NotFound -> {
                    ReferralsFeedbackState(
                        title = "Indicação não encontrada",
                        description = "O registro solicitado não está mais disponível.",
                        actionLabel = "Voltar",
                        onActionClick = onBackClick,
                        testTag = "detail_not_found",
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .padding(16.dp),
                    )
                }

                ReferralDetailUiState.Error -> {
                    ReferralsFeedbackState(
                        title = "Erro ao carregar indicação",
                        description = stringResource(Res.string.referral_detail_load_error),
                        actionLabel = "Tentar novamente",
                        onActionClick = onRetry,
                        testTag = "detail_error",
                        isError = true,
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .padding(16.dp),
                    )
                }

                is ReferralDetailUiState.Loaded -> {
                    ReferralDetailContent(
                        referral = uiState.referral,
                        isValuesVisible = isValuesVisible,
                        localeFormatter = localeFormatter,
                        timeZone = timeZone,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReferralDetailContent(
    referral: Referral,
    isValuesVisible: Boolean,
    localeFormatter: LocaleFormatter,
    timeZone: TimeZone,
) {
    val formattedAmount = if (isValuesVisible) {
        localeFormatter.formatCurrency(referral.amountCents)
    } else {
        HIDDEN_CURRENCY_MASK
    }
    val formattedDateTime = remember(referral.createdAt, timeZone, localeFormatter) {
        localeFormatter.formatDateTime(referral.createdAt, timeZone)
    }
    val (statusBg, statusText) = referral.status.badgeColors()

    Column(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("referral_detail_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = TonColors.Surface,
            border = BorderStroke(1.dp, TonColors.Border),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Valor da comissão",
                        style = MaterialTheme.typography.bodySmall,
                        color = TonColors.TextSecondary,
                    )
                    ReferralStatusBadge(status = referral.status)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = formattedAmount,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 28.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (referral.status == ReferralStatus.VALID) {
                        TonColors.GreenPrimary
                    } else {
                        TonColors.TextPrimary
                    },
                    modifier = if (!isValuesVisible) {
                        Modifier.semantics { contentDescription = "Valor oculto" }
                    } else {
                        Modifier
                    },
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (referral.status == ReferralStatus.VALID) {
                        "Compõe o valor total a receber do período"
                    } else {
                        "Não compõe o valor total a receber do período"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (referral.status == ReferralStatus.VALID) {
                        TonColors.GreenDark
                    } else {
                        TonColors.TextSecondary
                    },
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusBg)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = referral.status.detailHeadline(),
                            style = MaterialTheme.typography.labelMedium,
                            color = statusText,
                        )
                        Text(
                            text = referral.status.description(),
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                            color = statusText.copy(alpha = 0.9f),
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = TonColors.Surface,
            border = BorderStroke(1.dp, TonColors.Border),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(TonColors.GreenContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initialsOf(referral.name),
                            style = MaterialTheme.typography.titleSmall,
                            color = TonColors.GreenDark,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = referral.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TonColors.TextPrimary,
                        )
                        Text(
                            text = referral.product,
                            style = MaterialTheme.typography.bodySmall,
                            color = TonColors.TextSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = TonColors.Border)

                DetailRow(
                    label = "Canal de indicação",
                    value = referral.channel.label(),
                )
                HorizontalDivider(color = TonColors.Border)
                DetailRow(
                    label = "Forma de pagamento",
                    value = referral.paymentMethod.label(),
                    leadingIcon = when (referral.paymentMethod) {
                        PaymentMethod.BOLETO -> TonIcons.Barcode
                        PaymentMethod.CARD -> TonIcons.CreditCard
                    },
                )
                HorizontalDivider(color = TonColors.Border)
                DetailRow(
                    label = "Data e hora",
                    value = formattedDateTime,
                )
                HorizontalDivider(color = TonColors.Border)
                DetailRow(
                    label = "Código",
                    value = referral.id,
                    monospace = true,
                )
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    leadingIcon: ImageVector? = null,
    monospace: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TonColors.TextSecondary,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = TonColors.IconMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                ),
                color = TonColors.TextPrimary,
            )
        }
    }
}

private fun initialsOf(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

@ScreenSizePreviews
@Composable
private fun ReferralDetailInReviewPreview() {
    TonTheme {
        ReferralDetailScreen(
            uiState = ReferralDetailUiState.Loaded(PreviewFixtures.inReviewReferral),
            isValuesVisible = true,
            localeFormatter = createLocaleFormatter(),
            timeZone = PreviewFixtures.timeZone,
            onBackClick = {},
        )
    }
}

@Preview(name = "Detalhe - Válida", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ReferralDetailValidPreview() {
    TonTheme {
        ReferralDetailScreen(
            uiState = ReferralDetailUiState.Loaded(PreviewFixtures.validReferral),
            isValuesVisible = true,
            localeFormatter = createLocaleFormatter(),
            timeZone = PreviewFixtures.timeZone,
            onBackClick = {},
        )
    }
}

@Preview(name = "Detalhe - Não encontrada", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun ReferralDetailNotFoundPreview() {
    TonTheme {
        ReferralDetailScreen(
            uiState = ReferralDetailUiState.NotFound,
            isValuesVisible = true,
            localeFormatter = createLocaleFormatter(),
            timeZone = PreviewFixtures.timeZone,
            onBackClick = {},
        )
    }
}
