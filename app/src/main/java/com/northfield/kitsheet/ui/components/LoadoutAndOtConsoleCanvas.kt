package com.northfield.kitsheet.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.kitsheet.R
import com.northfield.kitsheet.domain.CaseTelemetry
import com.northfield.kitsheet.domain.DayRateBreakdown
import com.northfield.kitsheet.domain.DayRateInput
import com.northfield.kitsheet.domain.DayRateTier
import com.northfield.kitsheet.domain.ProductionDayRateEngine
import com.northfield.kitsheet.domain.VerificationPhase
import com.northfield.kitsheet.ui.theme.RedlineAlertDark
import com.northfield.kitsheet.ui.theme.RedlineAlertLight
import com.northfield.kitsheet.ui.theme.SafetyYellow
import com.northfield.kitsheet.ui.theme.TabularHeadlineStyle
import com.northfield.kitsheet.ui.theme.TabularMetricStyle
import com.northfield.kitsheet.ui.theme.TimecodeBlueDark
import com.northfield.kitsheet.ui.theme.TimecodeBlueLight
import com.northfield.kitsheet.ui.theme.VerifiedGreenDark
import com.northfield.kitsheet.ui.theme.VerifiedGreenLight
import java.util.Locale
import kotlin.math.min

private const val MAX_TIMELINE_HOURS = 18.0

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoadoutAndOtConsoleCanvas(
    telemetry: CaseTelemetry,
    phase: VerificationPhase,
    dayRateInput: DayRateInput,
    breakdown: DayRateBreakdown,
    onHoursScrubbed: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val haptics = LocalHapticFeedback.current
    val pulseTransition = rememberInfiniteTransition(label = "redlinePulse")
    val redlineAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "redlineAlpha",
    )

    val cardBorderColor by animateColorAsState(
        targetValue = if (telemetry.isWrapRedlineActive) {
            if (isDark) RedlineAlertDark else RedlineAlertLight
        } else {
            MaterialTheme.colorScheme.outline
        },
        label = "consoleBorder",
    )

    val verifiedCount = if (phase == VerificationPhase.WRAP_OUT) {
        telemetry.wrapOutVerifiedCount
    } else {
        telemetry.loadInVerifiedCount
    }
    val loadoutRatio = if (telemetry.totalItems == 0) {
        1f
    } else {
        verifiedCount.toFloat() / telemetry.totalItems.toFloat()
    }

    val greenColor = if (isDark) VerifiedGreenDark else VerifiedGreenLight
    val blueColor = if (isDark) TimecodeBlueDark else TimecodeBlueLight
    val redColor = if (isDark) RedlineAlertDark else RedlineAlertLight
    val trackBg = MaterialTheme.colorScheme.surfaceVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val canvasCd = stringResource(R.string.cd_loadout_ot_canvas)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.5.dp, cardBorderColor, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (phase == VerificationPhase.WRAP_OUT) {
                        stringResource(R.string.console_wrap_out_meter)
                    } else {
                        stringResource(R.string.console_load_in_meter)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%d / %d · %.1f lbs · $%,.0f",
                        verifiedCount,
                        telemetry.totalItems,
                        telemetry.totalWeightLbs,
                        telemetry.totalReplacementValueUsd,
                    ),
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = String.format(Locale.US, "$%,.2f", breakdown.grossShootTotalUsd),
                style = TabularHeadlineStyle,
                color = if (isDark) SafetyYellow else MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("txt_console_day_total"),
            )
        }

        if (telemetry.isWrapRedlineActive) {
            Text(
                text = stringResource(R.string.redline_missing_wrap_alert, telemetry.missingAtWrapCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("txt_wrap_redline_alert"),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .semantics { contentDescription = canvasCd }
                .testTag("canvas_loadout_ot_console")
                .pointerInput(dayRateInput.tier) {
                    detectTapGestures { offset ->
                        val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val snapped = ProductionDayRateEngine.snapQuarterHour(fraction * MAX_TIMELINE_HOURS)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onHoursScrubbed(snapped)
                    }
                }
                .pointerInput(dayRateInput.tier) {
                    var lastSnapped = -1.0
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val snapped = ProductionDayRateEngine.snapQuarterHour(fraction * MAX_TIMELINE_HOURS)
                        if (snapped != lastSnapped) {
                            lastSnapped = snapped
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onHoursScrubbed(snapped)
                        }
                    }
                },
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val barRadius = CornerRadius(8f, 8f)
                // 1. Nested Hard-Case Loadout Meter (upper bar)
                val meterHeight = 18f
                drawRoundRect(
                    color = trackBg,
                    topLeft = Offset(0f, 4f),
                    size = Size(size.width, meterHeight),
                    cornerRadius = barRadius,
                )
                val fillColor = if (telemetry.isWrapRedlineActive) {
                    redColor.copy(alpha = redlineAlpha)
                } else {
                    greenColor
                }
                if (loadoutRatio > 0f) {
                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(0f, 4f),
                        size = Size((size.width * loadoutRatio).coerceAtLeast(8f), meterHeight),
                        cornerRadius = barRadius,
                    )
                }
                // Segment dividers for case count
                val caseSplits = telemetry.totalCases.coerceIn(1, 8)
                for (i in 1 until caseSplits) {
                    val x = size.width * (i.toFloat() / caseSplits.toFloat())
                    drawLine(
                        color = Color.Black.copy(alpha = 0.25f),
                        start = Offset(x, 4f),
                        end = Offset(x, 4f + meterHeight),
                        strokeWidth = 2f,
                    )
                }

                // 2. Interactive 10hr / 12hr OT Timeline Scrubber (lower track)
                val otTop = 36f
                val otHeight = 22f
                drawRoundRect(
                    color = trackBg,
                    topLeft = Offset(0f, otTop),
                    size = Size(size.width, otHeight),
                    cornerRadius = barRadius,
                )

                val worked = dayRateInput.hoursWorked.coerceIn(0.0, MAX_TIMELINE_HOURS)
                val straightLimit = if (dayRateInput.tier == DayRateTier.NON_UNION_10HR_FLAT) 10.0 else 8.0
                val ot15Limit = if (dayRateInput.tier == DayRateTier.NON_UNION_10HR_FLAT) 12.0 else 10.0

                val baseHours = min(worked, straightLimit)
                val ot15Hours = (min(worked, ot15Limit) - straightLimit).coerceAtLeast(0.0)
                val dt20Hours = (worked - ot15Limit).coerceAtLeast(0.0)

                val baseW = (baseHours / MAX_TIMELINE_HOURS).toFloat() * size.width
                val ot15W = (ot15Hours / MAX_TIMELINE_HOURS).toFloat() * size.width
                val dt20W = (dt20Hours / MAX_TIMELINE_HOURS).toFloat() * size.width

                if (baseW > 0f) {
                    drawRoundRect(
                        color = greenColor,
                        topLeft = Offset(0f, otTop),
                        size = Size(baseW, otHeight),
                        cornerRadius = barRadius,
                    )
                }
                if (ot15W > 0f) {
                    drawRect(
                        color = SafetyYellow,
                        topLeft = Offset(baseW, otTop),
                        size = Size(ot15W, otHeight),
                    )
                }
                if (dt20W > 0f) {
                    drawRoundRect(
                        color = blueColor,
                        topLeft = Offset(baseW + ot15W, otTop),
                        size = Size(dt20W, otHeight),
                        cornerRadius = barRadius,
                    )
                }

                // Hour ticks (0, 6, 8, 10, 12, 14, 16, 18)
                listOf(6.0, 8.0, 10.0, 12.0, 14.0, 16.0).forEach { hr ->
                    val tx = (hr / MAX_TIMELINE_HOURS).toFloat() * size.width
                    drawLine(
                        color = tickColor,
                        start = Offset(tx, otTop + otHeight + 3f),
                        end = Offset(tx, otTop + otHeight + 11f),
                        strokeWidth = 2f,
                    )
                }

                // Scrubber thumb
                val thumbX = ((worked / MAX_TIMELINE_HOURS).toFloat() * size.width)
                    .coerceIn(10f, size.width - 10f)
                drawCircle(
                    color = SafetyYellow,
                    radius = 12f,
                    center = Offset(thumbX, otTop + otHeight / 2f),
                )
                drawCircle(
                    color = Color.Black,
                    radius = 4f,
                    center = Offset(thumbX, otTop + otHeight / 2f),
                )
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(8.0, 10.0, 12.0, 14.0).forEach { preset ->
                FilterChip(
                    selected = kotlin.math.abs(dayRateInput.hoursWorked - preset) < 0.1,
                    onClick = { onHoursScrubbed(preset) },
                    label = {
                        Text(
                            text = "${preset.toInt()}h",
                            style = TabularMetricStyle,
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_scrub_${preset.toInt()}h"),
                )
            }
            Text(
                text = String.format(
                    Locale.US,
                    "%.2fh (OT %.2fh · DT %.2fh)",
                    dayRateInput.hoursWorked,
                    breakdown.ot15Hours,
                    breakdown.dt20Hours,
                ),
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(start = 4.dp)
                    .testTag("txt_scrub_hours_summary"),
            )
        }
    }
}
