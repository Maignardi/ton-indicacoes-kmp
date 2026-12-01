package br.com.maignardi.indicacoes.presentation.referrals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.maignardi.indicacoes.domain.model.DateRange
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralFilter
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.presentation.components.TonIcons
import br.com.maignardi.indicacoes.presentation.preview.ComponentPreviews
import br.com.maignardi.indicacoes.presentation.preview.PreviewFixtures
import br.com.maignardi.indicacoes.presentation.referrals.formatFull
import br.com.maignardi.indicacoes.presentation.referrals.label
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import br.com.maignardi.indicacoes.presentation.theme.TonTheme
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodFilterSheet(
    selectedPeriod: PeriodFilter,
    customDateRange: DateRange?,
    onSelect: (PeriodFilter) -> Unit,
    onSelectCustom: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = TonColors.Surface,
    ) {
        PeriodFilterSheetContent(
            selectedPeriod = selectedPeriod,
            customDateRange = customDateRange,
            onSelect = onSelect,
            onSelectCustom = onSelectCustom,
            onDismiss = onDismiss,
        )
    }
}

@Composable
internal fun PeriodFilterSheetContent(
    selectedPeriod: PeriodFilter,
    customDateRange: DateRange?,
    onSelect: (PeriodFilter) -> Unit,
    onSelectCustom: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
    ) {
        SheetHeader(title = "Período", onClose = onDismiss)
        Spacer(modifier = Modifier.height(8.dp))

        PeriodFilter.entries.forEach { period ->
            val isSelected = period == selectedPeriod
            val isCustom = period == PeriodFilter.CUSTOM
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("period_option_${period.name}")
                    .clickable(role = Role.RadioButton) {
                        if (isCustom) {
                            onSelectCustom()
                        } else {
                            onSelect(period)
                            onDismiss()
                        }
                    }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = period.label(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (isSelected) TonColors.GreenDark else TonColors.TextPrimary,
                    )
                    if (isCustom) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = customDateRange?.formatFull() ?: "Escolha a data inicial e final",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) TonColors.GreenDark else TonColors.TextSecondary,
                        )
                    }
                }

                if (isSelected) {
                    Icon(
                        imageVector = TonIcons.Check,
                        contentDescription = "Selecionado",
                        tint = TonColors.GreenBrand,
                        modifier = Modifier.size(20.dp),
                    )
                } else if (isCustom) {
                    Icon(
                        imageVector = TonIcons.ChevronRight,
                        contentDescription = null,
                        tint = TonColors.ChevronMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            HorizontalDivider(color = TonColors.Border)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDateRangeDialog(
    initialRange: DateRange?,
    referenceDate: LocalDate,
    onConfirm: (DateRange) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialDisplayedMonthMillis = remember(initialRange, referenceDate) {
        (initialRange?.start ?: referenceDate).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    }
    val pickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialRange?.start
            ?.atStartOfDayIn(TimeZone.UTC)
            ?.toEpochMilliseconds(),
        initialSelectedEndDateMillis = initialRange?.end
            ?.atStartOfDayIn(TimeZone.UTC)
            ?.toEpochMilliseconds(),
        initialDisplayedMonthMillis = initialDisplayedMonthMillis,
    )

    val selectedRange = remember(
        pickerState.selectedStartDateMillis,
        pickerState.selectedEndDateMillis,
    ) {
        val startMillis = pickerState.selectedStartDateMillis
        val endMillis = pickerState.selectedEndDateMillis
        if (startMillis != null && endMillis != null) {
            val start = Instant.fromEpochMilliseconds(startMillis).toLocalDateTime(TimeZone.UTC).date
            val end = Instant.fromEpochMilliseconds(endMillis).toLocalDateTime(TimeZone.UTC).date
            if (start <= end) DateRange(start, end) else DateRange(end, start)
        } else {
            null
        }
    }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    selectedRange?.let {
                        onConfirm(it)
                        onDismiss()
                    }
                },
                enabled = selectedRange != null,
                modifier = Modifier.testTag("custom_range_confirm"),
            ) {
                Text(
                    text = "Aplicar",
                    color = if (selectedRange != null) TonColors.GreenBrand else TonColors.TextMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TonColors.TextSecondary)
            }
        },
        colors = DatePickerDefaults.colors(containerColor = TonColors.Surface),
    ) {
        DateRangePicker(
            state = pickerState,
            title = {
                Text(
                    text = "Período personalizado",
                    style = MaterialTheme.typography.titleMedium,
                    color = TonColors.TextPrimary,
                    modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 12.dp),
                )
            },
            headline = {
                val headlineText = selectedRange?.formatFull() ?: "Selecione início e fim"
                Text(
                    text = headlineText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TonColors.GreenDark,
                    modifier = Modifier.padding(start = 24.dp, bottom = 12.dp, end = 12.dp),
                )
            },
            showModeToggle = false,
            colors = DatePickerDefaults.colors(
                containerColor = TonColors.Surface,
                selectedDayContainerColor = TonColors.GreenBrand,
                selectedDayContentColor = TonColors.Surface,
                dayInSelectionRangeContainerColor = TonColors.GreenContainer,
                dayInSelectionRangeContentColor = TonColors.TextPrimary,
                todayDateBorderColor = TonColors.GreenBrand,
                todayContentColor = TonColors.GreenDark,
            ),
            modifier = Modifier.height(460.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusFilterSheet(
    selectedStatuses: Set<ReferralStatus>,
    onToggleStatus: (ReferralStatus) -> Unit,
    onClearStatuses: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = TonColors.Surface,
    ) {
        StatusFilterSheetContent(
            selectedStatuses = selectedStatuses,
            onToggleStatus = onToggleStatus,
            onClearStatuses = onClearStatuses,
            onDismiss = onDismiss,
        )
    }
}

@Composable
internal fun StatusFilterSheetContent(
    selectedStatuses: Set<ReferralStatus>,
    onToggleStatus: (ReferralStatus) -> Unit,
    onClearStatuses: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
    ) {
        SheetHeader(title = "Status da indicação", onClose = onDismiss)
        Spacer(modifier = Modifier.height(8.dp))

        ReferralStatus.entries.forEach { status ->
            val checked = status in selectedStatuses
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_option_${status.name}")
                    .clickable(role = Role.Checkbox) { onToggleStatus(status) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ReferralStatusBadge(status = status)
                Checkbox(
                    checked = checked,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = TonColors.GreenBrand,
                        uncheckedColor = TonColors.TextMuted,
                    ),
                )
            }
            HorizontalDivider(color = TonColors.Border)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onClearStatuses,
                enabled = selectedStatuses.isNotEmpty(),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Limpar")
            }
            Button(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TonColors.GreenBrand),
            ) {
                Text("Concluir")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllFiltersSheet(
    currentFilter: ReferralFilter,
    onApply: (Set<ReferralChannel>, Set<PaymentMethod>) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = TonColors.Surface,
    ) {
        AllFiltersSheetContent(
            currentFilter = currentFilter,
            onApply = onApply,
            onClearAll = onClearAll,
            onDismiss = onDismiss,
        )
    }
}

@Composable
internal fun AllFiltersSheetContent(
    currentFilter: ReferralFilter,
    onApply: (Set<ReferralChannel>, Set<PaymentMethod>) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    var draftChannels by remember(currentFilter) { mutableStateOf(currentFilter.channels) }
    var draftPaymentMethods by remember(currentFilter) { mutableStateOf(currentFilter.paymentMethods) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
    ) {
        SheetHeader(title = "Mais filtros", onClose = onDismiss)
        Spacer(modifier = Modifier.height(16.dp))

        FilterSectionTitle("Canal")
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReferralChannel.entries.forEach { channel ->
                val selected = channel in draftChannels
                SelectablePill(
                    label = channel.label(),
                    selected = selected,
                    onClick = {
                        draftChannels = if (selected) draftChannels - channel else draftChannels + channel
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        FilterSectionTitle("Forma de pagamento")
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PaymentMethod.entries.forEach { method ->
                val selected = method in draftPaymentMethods
                SelectablePill(
                    label = method.label(),
                    selected = selected,
                    onClick = {
                        draftPaymentMethods = if (selected) {
                            draftPaymentMethods - method
                        } else {
                            draftPaymentMethods + method
                        }
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(
                onClick = {
                    onClearAll()
                    onDismiss()
                },
                modifier = Modifier.weight(1f),
            ) {
                Text("Limpar", color = TonColors.TextSecondary)
            }
            Button(
                onClick = {
                    onApply(draftChannels, draftPaymentMethods)
                    onDismiss()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TonColors.GreenBrand),
            ) {
                Text("Aplicar")
            }
        }
    }
}

@Composable
private fun SheetHeader(
    title: String,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TonColors.TextPrimary,
        )
        IconButton(onClick = onClose) {
            Icon(
                imageVector = TonIcons.Close,
                contentDescription = "Fechar",
                tint = TonColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun FilterSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = TonColors.TextPrimary,
    )
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) TonColors.GreenContainer else TonColors.SurfaceSubtle,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) TonColors.GreenBorder else TonColors.Border,
        ),
        modifier = Modifier.clickable(role = Role.Checkbox, onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) TonColors.GreenDark else TonColors.TextPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@ComponentPreviews
@Composable
private fun PeriodFilterSheetPreview() {
    TonTheme {
        Surface(color = TonColors.Surface) {
            PeriodFilterSheetContent(
                selectedPeriod = PeriodFilter.CUSTOM,
                customDateRange = PreviewFixtures.customRange,
                onSelect = {},
                onSelectCustom = {},
                onDismiss = {},
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun StatusFilterSheetPreview() {
    TonTheme {
        Surface(color = TonColors.Surface) {
            StatusFilterSheetContent(
                selectedStatuses = setOf(ReferralStatus.VALID, ReferralStatus.IN_REVIEW),
                onToggleStatus = {},
                onClearStatuses = {},
                onDismiss = {},
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun AllFiltersSheetPreview() {
    TonTheme {
        Surface(color = TonColors.Surface) {
            AllFiltersSheetContent(
                currentFilter = ReferralFilter(
                    channels = setOf(ReferralChannel.REFERRAL_LINK, ReferralChannel.READY_DELIVERY),
                    paymentMethods = setOf(PaymentMethod.CARD),
                ),
                onApply = { _, _ -> },
                onClearAll = {},
                onDismiss = {},
            )
        }
    }
}
