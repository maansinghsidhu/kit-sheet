package com.northfield.kitsheet

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.common.truth.Truth.assertThat
import com.northfield.kitsheet.data.local.SampleKitSeeder
import com.northfield.kitsheet.domain.CaseManifestEngine
import com.northfield.kitsheet.domain.DayRateInput
import com.northfield.kitsheet.domain.ProductionDayRateEngine
import com.northfield.kitsheet.domain.VerificationPhase
import com.northfield.kitsheet.ui.components.CaseTreeSection
import com.northfield.kitsheet.ui.components.DayRateOtBottomSheet
import com.northfield.kitsheet.ui.components.LoadoutAndOtConsoleCanvas
import com.northfield.kitsheet.ui.theme.KitSheetTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class KitSheetComposeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loadoutCanvasDisplaysRedlineAlertAndScrubsHours() {
        val cases = SampleKitSeeder.starterCases(100L)
        val items = SampleKitSeeder.starterItems(100L)
        val telemetry = CaseManifestEngine.computeTelemetry(cases, items, isWrapCheckMode = true)
        val input = DayRateInput(baseDayRateUsd = 880.0, hoursWorked = 10.0)
        val breakdown = ProductionDayRateEngine.calculate(input)
        var capturedHours = 0.0

        composeRule.setContent {
            KitSheetTheme(darkTheme = true) {
                LoadoutAndOtConsoleCanvas(
                    telemetry = telemetry,
                    phase = VerificationPhase.WRAP_OUT,
                    dayRateInput = input,
                    breakdown = breakdown,
                    onHoursScrubbed = { capturedHours = it },
                )
            }
        }

        composeRule.onNodeWithTag("canvas_loadout_ot_console").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_wrap_redline_alert").assertIsDisplayed()
        composeRule.onNodeWithTag("chip_scrub_12h").performClick()
        assertThat(capturedHours).isWithin(0.01).of(12.0)
    }

    @Test
    fun caseTreeSectionTogglesExpandAndVerifyItem() {
        val cases = SampleKitSeeder.starterCases(100L)
        val items = SampleKitSeeder.starterItems(100L)
        val tree = CaseManifestEngine.buildCaseTree(cases, items)
        var toggledCaseId: String? = null
        var verifiedItemId: String? = null

        composeRule.setContent {
            KitSheetTheme(darkTheme = false) {
                CaseTreeSection(
                    node = tree.first(),
                    phase = VerificationPhase.LOAD_IN,
                    isWrapCheckMode = false,
                    onToggleExpand = { id, _ -> toggledCaseId = id },
                    onToggleVerifyItem = { verifiedItemId = it.id },
                    onAddItemToCase = {},
                    onDeleteItem = {},
                    onDeleteCase = {},
                )
            }
        }

        composeRule.onNodeWithTag("case_header_case-1510-acam").assertIsDisplayed().performClick()
        assertThat(toggledCaseId).isEqualTo("case-1510-acam")

        composeRule.onNodeWithTag("btn_verify_item_item-fx6-body").performClick()
        assertThat(verifiedItemId).isEqualTo("item-fx6-body")
    }

    @Test
    fun dayRateSheetShowsProSubrentalGateWhenFree() {
        val input = DayRateInput(baseDayRateUsd = 750.0, hoursWorked = 10.0)
        val breakdown = ProductionDayRateEngine.calculate(input)

        composeRule.setContent {
            KitSheetTheme(darkTheme = true) {
                DayRateOtBottomSheet(
                    input = input,
                    breakdown = breakdown,
                    isPro = false,
                    onUpdateInput = {},
                    onApplyToCallSheet = {},
                    onOpenPaywall = {},
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithTag("sheet_day_rate_drawer").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_drawer_gross_total").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_unlock_subrental_pro").performScrollTo().assertIsDisplayed()
    }
}
