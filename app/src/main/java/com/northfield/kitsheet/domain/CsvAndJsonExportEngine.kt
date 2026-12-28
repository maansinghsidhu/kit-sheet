package com.northfield.kitsheet.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

object CsvAndJsonExportEngine {

    const val MAX_IMPORT_JSON_BYTES = 2_000_000
    const val MAX_IMPORT_CASES = 500
    const val MAX_IMPORT_ITEMS = 5_000
    const val MAX_IMPORT_CALL_SHEETS = 200

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val formulaTriggers = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCsvCell(raw: String): String {
        val trimmedFirst = raw.trimStart().firstOrNull()
        val hasLeadingTrigger =
            raw.isNotEmpty() &&
                (raw[0] in formulaTriggers || (trimmedFirst != null && trimmedFirst in formulaTriggers))
        val neutralized = if (hasLeadingTrigger) "'$raw" else raw
        val escapedQuotes = neutralized.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun buildGearManifestCsv(
        cases: List<PelicanCase>,
        items: List<GearItem>,
    ): String {
        val caseMap = cases.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine(
            "Case Name,Case Model,Item Name,Serial Number,Category,Weight (lbs),Replacement Value (USD),Ownership,Load-In,Wrap-Out,Notes",
        )
        items.sortedWith(compareBy<GearItem> { caseMap[it.caseId]?.name ?: "" }.thenBy { it.name })
            .forEach { item ->
                val caseObj = caseMap[item.caseId]
                val row = listOf(
                    escapeCsvCell(caseObj?.name ?: "Unassigned"),
                    escapeCsvCell(caseObj?.caseModel ?: "-"),
                    escapeCsvCell(item.name),
                    escapeCsvCell(item.serialNumber),
                    escapeCsvCell(item.category),
                    escapeCsvCell(String.format(Locale.US, "%.2f", item.weightLbs)),
                    escapeCsvCell(String.format(Locale.US, "%.2f", item.replacementValueUsd)),
                    escapeCsvCell(if (item.isOwned) "Owned" else "Sub-Rental"),
                    escapeCsvCell(if (item.loadInVerified) "VERIFIED" else "PENDING"),
                    escapeCsvCell(if (item.wrapOutVerified) "VERIFIED" else "MISSING"),
                    escapeCsvCell(item.notes),
                )
                sb.appendLine(row.joinToString(","))
            }
        return sb.toString()
    }

    fun buildPlainTextCallSheetAndManifest(
        sheet: ShootCallSheet,
        cases: List<PelicanCase>,
        items: List<GearItem>,
        breakdown: DayRateBreakdown,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("KITSHEET PRODUCTION CALL SHEET & GEAR CARNET")
        sb.appendLine("Production: ${sheet.productionTitle}")
        sb.appendLine("Date: ${sheet.shootDate} | Client: ${sheet.clientOrAgency}")
        sb.appendLine("Location: ${sheet.locationName} (${sheet.locationAddress})")
        sb.appendLine("Crew Call: ${sheet.generalCrewCall} | Est. Wrap: ${sheet.estimatedWrap}")
        sb.appendLine("Hospital: ${sheet.nearestHospital} | Weather: ${sheet.weatherSummary}")
        if (sheet.parkingAndLoadInNotes.isNotBlank()) {
            sb.appendLine("Load-In / Parking: ${sheet.parkingAndLoadInNotes}")
        }
        sb.appendLine()
        sb.appendLine("CREW CALLS (${sheet.crewCalls.size})")
        sheet.crewCalls.forEach { member ->
            sb.appendLine(" - ${member.callTime} | ${member.role} (${member.department}): ${member.name} ${member.phone}")
        }
        sb.appendLine()
        sb.appendLine(
            String.format(
                Locale.US,
                "DAY RATE & OT SUMMARY: Total $%.2f (Labor $%.2f | Meal $%.2f | Kit $%.2f | Sub-Rental $%.2f)",
                breakdown.grossShootTotalUsd,
                breakdown.laborSubtotalUsd,
                breakdown.mealPenaltyTotalUsd,
                breakdown.kitFeeUsd,
                breakdown.subRentalBillingUsd,
            ),
        )
        sb.appendLine()
        val caseMap = cases.associateBy { it.id }
        val telemetry = CaseManifestEngine.computeTelemetry(cases, items, isWrapCheckMode = true)
        sb.appendLine(
            String.format(
                Locale.US,
                "CASE MANIFEST (%d cases, %d items, %.1f lbs, $%.0f Insured Value)",
                telemetry.totalCases,
                telemetry.totalItems,
                telemetry.totalWeightLbs,
                telemetry.totalReplacementValueUsd,
            ),
        )
        items.forEach { item ->
            val caseName = caseMap[item.caseId]?.name ?: "Unassigned"
            val status = if (item.wrapOutVerified) {
                "[WRAPPED]"
            } else if (item.loadInVerified) {
                "[LOADED]"
            } else {
                "[OPEN]"
            }
            sb.appendLine(
                String.format(
                    Locale.US,
                    " %s %s :: %s (S/N: %s | $%.0f)",
                    status,
                    caseName,
                    item.name,
                    item.serialNumber,
                    item.replacementValueUsd,
                ),
            )
        }
        return sb.toString()
    }

    fun encodeBackupJson(payload: KitSheetBackupPayload): String = json.encodeToString(payload)

    fun decodeAndValidateBackupJson(rawBytes: ByteArray): Result<KitSheetBackupPayload> {
        if (rawBytes.size > MAX_IMPORT_JSON_BYTES) {
            return Result.failure(
                IllegalArgumentException("Backup exceeds max size of ${MAX_IMPORT_JSON_BYTES / 1000} KB"),
            )
        }
        return runCatching {
            val payload = json.decodeFromString<KitSheetBackupPayload>(rawBytes.decodeToString())
            require(payload.cases.size <= MAX_IMPORT_CASES) {
                "Backup exceeds max $MAX_IMPORT_CASES cases"
            }
            require(payload.items.size <= MAX_IMPORT_ITEMS) {
                "Backup exceeds max $MAX_IMPORT_ITEMS items"
            }
            require(payload.callSheets.size <= MAX_IMPORT_CALL_SHEETS) {
                "Backup exceeds max $MAX_IMPORT_CALL_SHEETS call sheets"
            }
            payload
        }
    }
}
