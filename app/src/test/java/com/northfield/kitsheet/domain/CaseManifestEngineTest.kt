package com.northfield.kitsheet.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CaseManifestEngineTest {

    @Test
    fun `nested case tree rolls up weight value and wrap missing alerts`() {
        val parent = PelicanCase("p1", "A-Cam", "Pelican 1510", parentCaseId = null, emptyCaseWeightLbs = 8.0)
        val tray = PelicanCase("t1", "Media Tray", "Trekpak", parentCaseId = "p1", emptyCaseWeightLbs = 1.5)
        val items = listOf(
            GearItem("i1", "p1", "FX6", "SN1", "Camera", 5.0, 6000.0, isOwned = true, loadInVerified = true, wrapOutVerified = true),
            GearItem("i2", "t1", "V-Mount", "SN2", "Power", 3.5, 1000.0, isOwned = true, loadInVerified = true, wrapOutVerified = false),
            GearItem(
                id = "i3",
                caseId = "t1",
                name = "Teradek",
                serialNumber = "SN3",
                category = "Wireless",
                weightLbs = 2.0,
                replacementValueUsd = 2500.0,
                isOwned = false,
                subRentalDailyCostUsd = 100.0,
                subRentalBillingUsd = 175.0,
                loadInVerified = true,
                wrapOutVerified = false,
            ),
        )

        val tree = CaseManifestEngine.buildCaseTree(listOf(parent, tray), items)
        assertThat(tree).hasSize(1)
        val root = tree.first()
        assertThat(root.children).hasSize(1)
        assertThat(root.totalItemCount).isEqualTo(3)
        assertThat(root.cumulativeWeightLbs).isWithin(0.01).of(20.0)
        assertThat(root.cumulativeReplacementValueUsd).isWithin(0.01).of(9500.0)
        assertThat(root.missingAtWrapCount).isEqualTo(2)

        val telemetry = CaseManifestEngine.computeTelemetry(listOf(parent, tray), items, isWrapCheckMode = true)
        assertThat(telemetry.isWrapRedlineActive).isTrue()
        assertThat(telemetry.ownedGearValueUsd).isWithin(0.01).of(7000.0)
        assertThat(telemetry.subRentalMarginUsd).isWithin(0.01).of(75.0)
    }

    @Test
    fun `cycle in parentCaseId falls back safely without stack overflow`() {
        val c1 = PelicanCase("c1", "Case 1", "Pelican", parentCaseId = "c2")
        val c2 = PelicanCase("c2", "Case 2", "Pelican", parentCaseId = "c1")
        val tree = CaseManifestEngine.buildCaseTree(listOf(c1, c2), emptyList())
        assertThat(tree).isEmpty()
    }
}
