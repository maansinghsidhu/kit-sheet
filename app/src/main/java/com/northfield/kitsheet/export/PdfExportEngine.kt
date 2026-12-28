package com.northfield.kitsheet.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.kitsheet.domain.CaseManifestEngine
import com.northfield.kitsheet.domain.DayRateBreakdown
import com.northfield.kitsheet.domain.GearItem
import com.northfield.kitsheet.domain.PelicanCase
import com.northfield.kitsheet.domain.ShootCallSheet
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object PdfExportEngine {

    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val MARGIN_LEFT = 40f

    fun exportCarnetPdf(
        context: Context,
        cases: List<PelicanCase>,
        items: List<GearItem>,
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "kitsheet-insurance-carnet.pdf")
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.BLACK
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val metaPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 10f
            }
            val rowPaint = Paint().apply {
                color = Color.BLACK
                textSize = 9.5f
            }

            var y = 48f
            canvas.drawText("KITSHEET INSURANCE GEAR CARNET MANIFEST", MARGIN_LEFT, y, titlePaint)
            y += 20f

            val telemetry = CaseManifestEngine.computeTelemetry(cases, items, isWrapCheckMode = true)
            canvas.drawText(
                String.format(
                    Locale.US,
                    "Cases: %d  |  Items: %d  |  Total Weight: %.1f lbs  |  Replacement Value: $%.2f",
                    telemetry.totalCases,
                    telemetry.totalItems,
                    telemetry.totalWeightLbs,
                    telemetry.totalReplacementValueUsd,
                ),
                MARGIN_LEFT,
                y,
                metaPaint,
            )
            y += 22f

            val caseMap = cases.associateBy { it.id }
            items.take(36).forEach { item ->
                val caseName = caseMap[item.caseId]?.name ?: "Unassigned"
                val status = if (item.wrapOutVerified) {
                    "WRAPPED"
                } else if (item.loadInVerified) {
                    "LOADED"
                } else {
                    "OPEN"
                }
                val line = String.format(
                    Locale.US,
                    "[%s] %s — %s | S/N: %s | %.1f lbs | $%.0f",
                    status,
                    caseName.take(18),
                    item.name.take(28),
                    item.serialNumber.take(16),
                    item.weightLbs,
                    item.replacementValueUsd,
                )
                canvas.drawText(line, MARGIN_LEFT, y, rowPaint)
                y += 17f
                if (y > PAGE_HEIGHT - 48f) return@forEach
            }

            document.finishPage(page)
            FileOutputStream(file).use { out -> document.writeTo(out) }
        } finally {
            document.close()
        }
        return file
    }

    fun exportCallSheetPdf(
        context: Context,
        sheet: ShootCallSheet,
        breakdown: DayRateBreakdown,
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "kitsheet-call-sheet.pdf")
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.BLACK
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val headerPaint = Paint().apply {
                color = Color.BLACK
                textSize = 12f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 10f
            }

            var y = 48f
            canvas.drawText("CALL SHEET & DAY-RATE SUMMARY", MARGIN_LEFT, y, titlePaint)
            y += 22f
            canvas.drawText("${sheet.productionTitle} (${sheet.shootDate})", MARGIN_LEFT, y, headerPaint)
            y += 16f
            canvas.drawText("Client: ${sheet.clientOrAgency}", MARGIN_LEFT, y, bodyPaint)
            y += 15f
            canvas.drawText("Location: ${sheet.locationName} — ${sheet.locationAddress}", MARGIN_LEFT, y, bodyPaint)
            y += 15f
            canvas.drawText(
                "Crew Call: ${sheet.generalCrewCall} | Est. Wrap: ${sheet.estimatedWrap} | Hospital: ${sheet.nearestHospital}",
                MARGIN_LEFT,
                y,
                bodyPaint,
            )
            y += 24f

            canvas.drawText("CREW ROSTER", MARGIN_LEFT, y, headerPaint)
            y += 16f
            sheet.crewCalls.take(15).forEach { member ->
                canvas.drawText(
                    "${member.callTime} | ${member.role} (${member.department}): ${member.name} ${member.phone}",
                    MARGIN_LEFT,
                    y,
                    bodyPaint,
                )
                y += 15f
            }

            y += 14f
            canvas.drawText("DAY RATE & OVERTIME ESTIMATE", MARGIN_LEFT, y, headerPaint)
            y += 16f
            canvas.drawText(
                String.format(
                    Locale.US,
                    "Base (%.2fh): $%.2f | 1.5x OT (%.2fh): $%.2f | 2.0x DT (%.2fh): $%.2f",
                    breakdown.regularHours,
                    breakdown.regularPayUsd,
                    breakdown.ot15Hours,
                    breakdown.ot15PayUsd,
                    breakdown.dt20Hours,
                    breakdown.dt20PayUsd,
                ),
                MARGIN_LEFT,
                y,
                bodyPaint,
            )
            y += 16f
            canvas.drawText(
                String.format(
                    Locale.US,
                    "Meal Penalties: $%.2f | Kit Fee: $%.2f | Sub-Rental: $%.2f | GROSS TOTAL: $%.2f",
                    breakdown.mealPenaltyTotalUsd,
                    breakdown.kitFeeUsd,
                    breakdown.subRentalBillingUsd,
                    breakdown.grossShootTotalUsd,
                ),
                MARGIN_LEFT,
                y,
                headerPaint,
            )

            document.finishPage(page)
            FileOutputStream(file).use { out -> document.writeTo(out) }
        } finally {
            document.close()
        }
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    fun sharePlainText(context: Context, text: String, subject: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
