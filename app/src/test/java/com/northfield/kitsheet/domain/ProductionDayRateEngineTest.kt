package com.northfield.kitsheet.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ProductionDayRateEngineTest {

    @Test
    fun `union 10hr tier at 10h equals exact base day rate`() {
        val breakdown = ProductionDayRateEngine.calculate(
            DayRateInput(
                tier = DayRateTier.UNION_10HR,
                baseDayRateUsd = 880.0,
                hoursWorked = 10.0,
                mealPenaltyCount = 0,
                kitFeePercentOfOwnedValue = 0.0,
                ownedGearValueUsd = 0.0,
            ),
        )
        assertThat(breakdown.hourlyBaseRateUsd).isWithin(0.01).of(80.0)
        assertThat(breakdown.regularHours).isWithin(0.01).of(8.0)
        assertThat(breakdown.ot15Hours).isWithin(0.01).of(2.0)
        assertThat(breakdown.dt20Hours).isWithin(0.01).of(0.0)
        assertThat(breakdown.laborSubtotalUsd).isWithin(0.01).of(880.0)
        assertThat(breakdown.grossShootTotalUsd).isWithin(0.01).of(880.0)
    }

    @Test
    fun `union 10hr tier at 12_5h bills 2_5h at 2x double time`() {
        val breakdown = ProductionDayRateEngine.calculate(
            DayRateInput(
                tier = DayRateTier.UNION_10HR,
                baseDayRateUsd = 880.0,
                hoursWorked = 12.5,
                mealPenaltyCount = 2,
                mealPenaltyRateUsd = 45.0,
                kitFeePercentOfOwnedValue = 2.0,
                ownedGearValueUsd = 10_000.0,
                subRentalBillingUsd = 200.0,
                subRentalCostUsd = 120.0,
            ),
        )
        // 880 + 2.5 * 80 * 2.0 (=400) = 1280 labor; + 90 meal; + 200 kit; + 200 sub-rental = 1770 gross
        assertThat(breakdown.dt20Hours).isWithin(0.01).of(2.5)
        assertThat(breakdown.dt20PayUsd).isWithin(0.01).of(400.0)
        assertThat(breakdown.laborSubtotalUsd).isWithin(0.01).of(1280.0)
        assertThat(breakdown.mealPenaltyTotalUsd).isWithin(0.01).of(90.0)
        assertThat(breakdown.kitFeeUsd).isWithin(0.01).of(200.0)
        assertThat(breakdown.subRentalMarginUsd).isWithin(0.01).of(80.0)
        assertThat(breakdown.grossShootTotalUsd).isWithin(0.01).of(1770.0)
        assertThat(breakdown.netCrewTakeHomeUsd).isWithin(0.01).of(1650.0)
    }

    @Test
    fun `non union 8hr base computes 1_5x for hrs 9 to 10 and 2x for 11 plus`() {
        val breakdown = ProductionDayRateEngine.calculate(
            DayRateInput(
                tier = DayRateTier.NON_UNION_8HR_BASE,
                baseDayRateUsd = 800.0,
                hoursWorked = 11.5,
                kitFeePercentOfOwnedValue = 0.0,
                ownedGearValueUsd = 0.0,
            ),
        )
        // hourly = 100; 8h*100 = 800; 2h*150 = 300; 1.5h*200 = 300 => 1400
        assertThat(breakdown.regularPayUsd).isWithin(0.01).of(800.0)
        assertThat(breakdown.ot15PayUsd).isWithin(0.01).of(300.0)
        assertThat(breakdown.dt20PayUsd).isWithin(0.01).of(300.0)
        assertThat(breakdown.grossShootTotalUsd).isWithin(0.01).of(1400.0)
    }

    @Test
    fun `snapQuarterHour clamps negative and extreme inputs safely`() {
        assertThat(ProductionDayRateEngine.snapQuarterHour(-3.0)).isEqualTo(0.0)
        assertThat(ProductionDayRateEngine.snapQuarterHour(10.13)).isEqualTo(10.25)
        assertThat(ProductionDayRateEngine.snapQuarterHour(40.0)).isEqualTo(24.0)
    }
}
