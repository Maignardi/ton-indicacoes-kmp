package br.com.maignardi.indicacoes.presentation.referrals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.model.ReferralSummary
import br.com.maignardi.indicacoes.presentation.components.TonIcons
import br.com.maignardi.indicacoes.presentation.preview.ComponentPreviews
import br.com.maignardi.indicacoes.presentation.preview.PreviewFixtures
import br.com.maignardi.indicacoes.presentation.referrals.HIDDEN_CURRENCY_MASK
import br.com.maignardi.indicacoes.presentation.referrals.activeExtraFiltersCount
import br.com.maignardi.indicacoes.presentation.referrals.formatShort
import br.com.maignardi.indicacoes.presentation.referrals.hasActiveStatusFilter
import br.com.maignardi.indicacoes.presentation.referrals.label
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import br.com.maignardi.indicacoes.presentation.theme.TonTheme

private val FilterChipShape = RoundedCornerShape(10.dp)
private val PillButtonShape = RoundedCornerShape(17.dp)
private val SummaryCardShape = RoundedCornerShape(12.dp)
private val SummaryCardBorder = BorderStroke(1.dp, TonColors.Border)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferralsTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = TonColors.TextPrimary,
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = TonIcons.ArrowBack,
                        contentDescription = "Voltar",
                        tint = TonColors.TextPrimary,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = TonColors.Surface,
            scrolledContainerColor = TonColors.Surface,
        ),
    )
}

@Composable
fun ReferralsFilterBar(
    filter: ReferralFilter,
    isValuesVisible: Boolean,
    onPeriodClick: () -> Unit,
    onStatusClick: () -> Unit,
    onAllFiltersClick: () -> Unit,
    onToggleValuesVisibility: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val periodHighlighted = filter.period != PeriodFilter.ALL
    val periodLabel = if (filter.period == PeriodFilter.CUSTOM && filter.customDateRange != null) {
        filter.customDateRange.formatShort()
    } else {
        filter.period.label()
    }
    val statusLabel = when {
        filter.statuses.isEmpty() -> "Status"
        filter.statuses.size == 1 -> filter.statuses.first().label()
        else -> "Status (${filter.statuses.size})"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(TonColors.Surface)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterDropdownChip(
                label = periodLabel,
                selected = periodHighlighted,
                leadingIcon = {
                    Icon(
                        imageVector = TonIcons.Calendar,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = TonColors.TextPrimary,
                    )
                },
                onClick = onPeriodClick,
                testTag = "filter_period_chip",
            )

            FilterDropdownChip(
                label = statusLabel,
                selected = filter.hasActiveStatusFilter,
                onClick = onStatusClick,
                testTag = "filter_status_chip",
            )
        }

        PillActionButton(
            icon = TonIcons.Filter,
            contentDescription = if (filter.activeExtraFiltersCount > 0) {
                "Mais filtros, ${filter.activeExtraFiltersCount} ativos"
            } else {
                "Mais filtros"
            },
            highlighted = filter.activeExtraFiltersCount > 0,
            badgeCount = filter.activeExtraFiltersCount,
            onClick = onAllFiltersClick,
            testTag = "filter_all_button",
        )

        PillActionButton(
            icon = if (isValuesVisible) TonIcons.EyeOpen else TonIcons.EyeClosed,
            contentDescription = if (isValuesVisible) {
                "Ocultar valores"
            } else {
                "Mostrar valores"
            },
            highlighted = !isValuesVisible,
            badgeCount = 0,
            onClick = onToggleValuesVisibility,
            testTag = "toggle_visibility_button",
        )
    }
}

@Composable
private fun FilterDropdownChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val backgroundColor = if (selected) TonColors.GreenContainer else TonColors.SurfaceSubtle
    val borderColor = if (selected) TonColors.GreenBorder else Color.Transparent

    Row(
        modifier = Modifier
            .testTag(testTag)
            .clip(FilterChipShape)
            .background(backgroundColor)
            .border(width = 1.2.dp, color = borderColor, shape = FilterChipShape)
            .clickable(role = Role.Button, onClick = onClick)
            .height(34.dp)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = TonColors.TextPrimary,
            maxLines = 1,
        )
        Icon(
            imageVector = TonIcons.ChevronDown,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
            tint = TonColors.TextPrimary,
        )
    }
}

@Composable
private fun PillActionButton(
    icon: ImageVector,
    contentDescription: String,
    highlighted: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    testTag: String,
) {
    val bgColor = if (highlighted) TonColors.GreenContainer else TonColors.SurfaceSubtle
    val borderColor = if (highlighted) TonColors.GreenBorder else Color.Transparent

    Box(
        modifier = Modifier
            .testTag(testTag)
            .width(38.dp)
            .height(34.dp)
            .clip(PillButtonShape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = PillButtonShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(17.dp),
            tint = TonColors.TextPrimary,
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 5.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(TonColors.GreenBrand),
            )
        }
    }
}

@Composable
fun ReferralsSummaryCard(
    summary: ReferralSummary,
    formattedTotal: String,
    isValuesVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val displayedAmount = if (isValuesVisible) formattedTotal else HIDDEN_CURRENCY_MASK
    val accessibilityAmount = if (isValuesVisible) formattedTotal else "Valor oculto"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("summary_card")
            .semantics(mergeDescendants = true) {
                contentDescription = "Indicações válidas: ${summary.validCount}. Valor total: $accessibilityAmount"
            },
        shape = SummaryCardShape,
        color = TonColors.Surface,
        border = SummaryCardBorder,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Indicações válidas",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = TonColors.TextSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = summary.validCount.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = TonColors.TextPrimary,
                    modifier = Modifier.testTag("summary_valid_count"),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Valor total",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = TonColors.TextSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayedAmount,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = TonColors.GreenPrimary,
                    modifier = Modifier.testTag("summary_total_amount"),
                )
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun ReferralsHeaderAndSummaryPreview() {
    TonTheme {
        Column(modifier = Modifier.background(TonColors.Surface)) {
            ReferralsTopBar(
                title = "Indicações",
                onBackClick = {},
            )
            ReferralsFilterBar(
                filter = ReferralFilter(),
                isValuesVisible = true,
                onPeriodClick = {},
                onStatusClick = {},
                onAllFiltersClick = {},
                onToggleValuesVisibility = {},
            )
            ReferralsSummaryCard(
                summary = PreviewFixtures.sampleSummary,
                formattedTotal = "R$ 3.660,00",
                isValuesVisible = true,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun ReferralsFilterBarActiveAndHiddenPreview() {
    TonTheme {
        Column(modifier = Modifier.background(TonColors.Surface)) {
            ReferralsFilterBar(
                filter = ReferralFilter(
                    period = PeriodFilter.CUSTOM,
                    customDateRange = PreviewFixtures.customRange,
                    statuses = setOf(ReferralStatus.VALID, ReferralStatus.IN_REVIEW),
                    channels = setOf(ReferralChannel.READY_DELIVERY),
                    paymentMethods = setOf(PaymentMethod.CARD),
                ),
                isValuesVisible = false,
                onPeriodClick = {},
                onStatusClick = {},
                onAllFiltersClick = {},
                onToggleValuesVisibility = {},
            )
            ReferralsSummaryCard(
                summary = PreviewFixtures.sampleSummary,
                formattedTotal = "R$ 3.660,00",
                isValuesVisible = false,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            )
        }
    }
}
