package com.northfield.kitsheet.domain

import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

object ProductionDayRateEngine {

    private const val MAX_BILLABLE_HOURS = 24.0
    private const val BASE_STRAIGHT_CAP = 8.0
    private const val OT_15_CAP = 10.0

    fun snapQuarterHour(hours: Double): Double {
        val clamped = hours.coerceIn(0.0, MAX_BILLABLE_HOURS)
        return round(clamped * 4.0) / 4.0
    }

    fun calculate(input: DayRateInput): DayRateBreakdown {
        val safeDayRate = max(0.0, input.baseDayRateUsd)
        val hours = snapQuarterHour(input.hoursWorked)
        val hourlyRate = safeDayRate / input.tier.baseMultiplierDivisor

        val regularHours: Double
        val ot15Hours: Double
        val dt20Hours: Double
        val regularPay: Double
        val ot15Pay: Double
        val dt20Pay: Double

        when (input.tier) {
            DayRateTier.UNION_10HR -> {
                val effectiveHours = max(hours, 10.0)
                regularHours = BASE_STRAIGHT_CAP
                ot15Hours = min(2.0, max(0.0, effectiveHours - BASE_STRAIGHT_CAP))
                dt20Hours = max(0.0, effectiveHours - OT_15_CAP)
                regularPay = roundCents(regularHours * hourlyRate)
                ot15Pay = roundCents(ot15Hours * hourlyRate * 1.5)
                dt20Pay = roundCents(dt20Hours * hourlyRate * 2.0)
            }

            DayRateTier.UNION_12HR -> {
                val effectiveHours = max(hours, 12.0)
                regularHours = BASE_STRAIGHT_CAP
                ot15Hours = 2.0
                dt20Hours = max(0.0, effectiveHours - OT_15_CAP)
                regularPay = roundCents(regularHours * hourlyRate)
                ot15Pay = roundCents(ot15Hours * hourlyRate * 1.5)
                dt20Pay = roundCents(dt20Hours * hourlyRate * 2.0)
            }

            DayRateTier.NON_UNION_8HR_BASE -> {
                val effectiveHours = if (hours <= 0.0) 0.0 else max(hours, BASE_STRAIGHT_CAP)
                regularHours = min(BASE_STRAIGHT_CAP, effectiveHours)
                ot15Hours = min(2.0, max(0.0, effectiveHours - BASE_STRAIGHT_CAP))
                dt20Hours = max(0.0, effectiveHours - OT_15_CAP)
                regularPay = roundCents(regularHours * hourlyRate)
                ot15Pay = roundCents(ot15Hours * hourlyRate * 1.5)
                dt20Pay = roundCents(dt20Hours * hourlyRate * 2.0)
            }

            DayRateTier.NON_UNION_10HR_FLAT -> {
                regularHours = min(10.0, max(hours, if (hours <= 0.0) 0.0 else 10.0))
                ot15Hours = min(2.0, max(0.0, hours - 10.0))
                dt20Hours = max(0.0, hours - 12.0)
                regularPay = if (hours <= 0.0) 0.0 else roundCents(safeDayRate)
                ot15Pay = roundCents(ot15Hours * hourlyRate * 1.5)
                dt20Pay = roundCents(dt20Hours * hourlyRate * 2.0)
            }
        }

        val laborSubtotal = roundCents(regularPay + ot15Pay + dt20Pay)
        val safeMeals = max(0, input.mealPenaltyCount)
        val mealPenaltyTotal = roundCents(safeMeals * max(0.0, input.mealPenaltyRateUsd))

        val kitFee = roundCents(
            input.flatKitFeeOverrideUsd?.let { max(0.0, it) }
                ?: (max(0.0, input.ownedGearValueUsd) * max(0.0, input.kitFeePercentOfOwnedValue) / 100.0),
        )

        val safeSubBilling = max(0.0, input.subRentalBillingUsd)
        val safeSubCost = max(0.0, input.subRentalCostUsd)
        val subMargin = roundCents(safeSubBilling - safeSubCost)

        val grossShootTotal = roundCents(laborSubtotal + mealPenaltyTotal + kitFee + safeSubBilling)
        val netCrewTakeHome = roundCents(laborSubtotal + mealPenaltyTotal + kitFee + subMargin)

        return DayRateBreakdown(
            hourlyBaseRateUsd = roundCents(hourlyRate),
            regularHours = regularHours,
            ot15Hours = ot15Hours,
            dt20Hours = dt20Hours,
            regularPayUsd = regularPay,
            ot15PayUsd = ot15Pay,
            dt20PayUsd = dt20Pay,
            laborSubtotalUsd = laborSubtotal,
            mealPenaltyTotalUsd = mealPenaltyTotal,
            kitFeeUsd = kitFee,
            subRentalMarginUsd = subMargin,
            subRentalBillingUsd = roundCents(safeSubBilling),
            grossShootTotalUsd = grossShootTotal,
            netCrewTakeHomeUsd = netCrewTakeHome,
            segments = buildTimelineSegments(input.tier, hours),
        )
    }

    private fun buildTimelineSegments(tier: DayRateTier, workedHours: Double): List<OvertimeSegment> {
        if (workedHours <= 0.0) return emptyList()
        val straightLimit = if (tier == DayRateTier.NON_UNION_10HR_FLAT) 10.0 else BASE_STRAIGHT_CAP
        val ot15Limit = if (tier == DayRateTier.NON_UNION_10HR_FLAT) 12.0 else OT_15_CAP

        val segments = mutableListOf<OvertimeSegment>()
        val baseEnd = min(workedHours, straightLimit)
        if (baseEnd > 0.0) {
            segments += OvertimeSegment("1.0x Base", 0.0, baseEnd, 1.0)
        }
        if (workedHours > straightLimit) {
            val otEnd = min(workedHours, ot15Limit)
            segments += OvertimeSegment("1.5x OT", straightLimit, otEnd, 1.5)
        }
        if (workedHours > ot15Limit) {
            segments += OvertimeSegment("2.0x DT", ot15Limit, workedHours, 2.0)
        }
        return segments
    }

    fun roundCents(value: Double): Double = round(value * 100.0) / 100.0
}
