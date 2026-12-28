package com.northfield.kitsheet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.kitsheet.R
import com.northfield.kitsheet.domain.DayRateBreakdown
import com.northfield.kitsheet.domain.DayRateInput
import com.northfield.kitsheet.domain.DayRateTier
import com.northfield.kitsheet.domain.ProductionDayRateEngine
import com.northfield.kitsheet.ui.theme.TabularHeadlineStyle
import com.northfield.kitsheet.ui.theme.TabularMetricStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun DayRateOtBottomSheet(
    input: DayRateInput,
    breakdown: DayRateBreakdown,
    isPro: Boolean,
    onUpdateInput: (DayRateInput) -> Unit,
    onApplyToCallSheet: () -> Unit,
    onOpenPaywall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var baseRateText by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.0f", input.baseDayRateUsd))
    }
    var kitPercentText by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.1f", input.kitFeePercentOfOwnedValue))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .testTag("sheet_day_rate_drawer"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.day_rate_sheet_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = String.format(Locale.US, "$%,.2f", breakdown.grossShootTotalUsd),
                    style = TabularHeadlineStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_drawer_gross_total"),
                )
            }

            Text(
                text = stringResource(R.string.day_rate_tier_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TierChip(
                    selected = input.tier == DayRateTier.UNION_10HR,
                    label = stringResource(R.string.tier_union_10hr),
                    tag = "chip_tier_union_10",
                    onClick = { onUpdateInput(input.copy(tier = DayRateTier.UNION_10HR)) },
                )
                TierChip(
                    selected = input.tier == DayRateTier.UNION_12HR,
                    label = stringResource(R.string.tier_union_12hr),
                    tag = "chip_tier_union_12",
                    onClick = { onUpdateInput(input.copy(tier = DayRateTier.UNION_12HR)) },
                )
                TierChip(
                    selected = input.tier == DayRateTier.NON_UNION_8HR_BASE,
                    label = stringResource(R.string.tier_non_union_8hr),
                    tag = "chip_tier_nonunion_8",
                    onClick = { onUpdateInput(input.copy(tier = DayRateTier.NON_UNION_8HR_BASE)) },
                )
                TierChip(
                    selected = input.tier == DayRateTier.NON_UNION_10HR_FLAT,
                    label = stringResource(R.string.tier_non_union_10hr),
                    tag = "chip_tier_nonunion_10",
                    onClick = { onUpdateInput(input.copy(tier = DayRateTier.NON_UNION_10HR_FLAT)) },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = baseRateText,
                    onValueChange = { raw ->
                        baseRateText = raw
                        raw.toDoubleOrNull()?.let { parsed ->
                            onUpdateInput(input.copy(baseDayRateUsd = parsed.coerceIn(0.0, 25000.0)))
                        }
                    },
                    label = { Text(stringResource(R.string.field_base_day_rate)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_base_day_rate"),
                )
                OutlinedTextField(
                    value = kitPercentText,
                    onValueChange = { raw ->
                        kitPercentText = raw
                        raw.toDoubleOrNull()?.let { parsed ->
                            onUpdateInput(
                                input.copy(
                                    kitFeePercentOfOwnedValue = parsed.coerceIn(0.0, 25.0),
                                    flatKitFeeOverrideUsd = null,
                                ),
                            )
                        }
                    },
                    label = { Text(stringResource(R.string.field_kit_fee_pct)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_kit_fee_pct"),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_hours_worked),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val next = ProductionDayRateEngine.snapQuarterHour(input.hoursWorked - 0.5)
                                onUpdateInput(input.copy(hoursWorked = next))
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_hours_minus"),
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.cd_decrease_hours))
                        }
                        Text(
                            text = String.format(Locale.US, "%.2fh", input.hoursWorked),
                            style = TabularMetricStyle,
                            modifier = Modifier.testTag("txt_drawer_hours"),
                        )
                        IconButton(
                            onClick = {
                                val next = ProductionDayRateEngine.snapQuarterHour(input.hoursWorked + 0.5)
                                onUpdateInput(input.copy(hoursWorked = next))
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_hours_plus"),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_increase_hours))
                        }
                    }
                }
                Slider(
                    value = input.hoursWorked.toFloat().coerceIn(0f, 18f),
                    onValueChange = { raw ->
                        onUpdateInput(input.copy(hoursWorked = ProductionDayRateEngine.snapQuarterHour(raw.toDouble())))
                    },
                    valueRange = 0f..18f,
                    modifier = Modifier.testTag("slider_ot_hours"),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_meal_penalties),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = String.format(Locale.US, "$%.0f / penalty", input.mealPenaltyRateUsd),
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onUpdateInput(input.copy(mealPenaltyCount = (input.mealPenaltyCount - 1).coerceAtLeast(0)))
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_meal_minus"),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.cd_decrease_meals))
                    }
                    Text(
                        text = input.mealPenaltyCount.toString(),
                        style = TabularMetricStyle,
                        modifier = Modifier.testTag("txt_meal_count"),
                    )
                    IconButton(
                        onClick = {
                            onUpdateInput(input.copy(mealPenaltyCount = (input.mealPenaltyCount + 1).coerceAtMost(10)))
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_meal_plus"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_increase_meals))
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BreakdownRow(
                    label = stringResource(R.string.breakdown_regular_hrs, breakdown.regularHours),
                    amountUsd = breakdown.regularPayUsd,
                )
                BreakdownRow(
                    label = stringResource(R.string.breakdown_ot15_hrs, breakdown.ot15Hours),
                    amountUsd = breakdown.ot15PayUsd,
                )
                BreakdownRow(
                    label = stringResource(R.string.breakdown_dt20_hrs, breakdown.dt20Hours),
                    amountUsd = breakdown.dt20PayUsd,
                )
                BreakdownRow(
                    label = stringResource(R.string.breakdown_meal_penalties),
                    amountUsd = breakdown.mealPenaltyTotalUsd,
                )
                BreakdownRow(
                    label = stringResource(R.string.breakdown_kit_fee),
                    amountUsd = breakdown.kitFeeUsd,
                )
                if (isPro) {
                    BreakdownRow(
                        label = stringResource(R.string.breakdown_subrental_margin),
                        amountUsd = breakdown.subRentalMarginUsd,
                    )
                } else {
                    OutlinedButton(
                        onClick = onOpenPaywall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_unlock_subrental_pro"),
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(stringResource(R.string.cta_unlock_subrental_pro))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                BreakdownRow(
                    label = stringResource(R.string.breakdown_gross_total),
                    amountUsd = breakdown.grossShootTotalUsd,
                    emphasized = true,
                )
            }

            Button(
                onClick = {
                    onApplyToCallSheet()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("btn_apply_rate_to_call_sheet"),
            ) {
                Text(stringResource(R.string.cta_apply_rate_call_sheet))
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TierChip(
    selected: Boolean,
    label: String,
    tag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag),
    )
}

@Composable
private fun BreakdownRow(
    label: String,
    amountUsd: Double,
    emphasized: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Text(
            text = String.format(Locale.US, "$%,.2f", amountUsd),
            style = TabularMetricStyle,
            color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
