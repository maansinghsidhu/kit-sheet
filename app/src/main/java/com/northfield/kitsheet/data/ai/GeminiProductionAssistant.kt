package com.northfield.kitsheet.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.kitsheet.domain.AiParsedBriefResult
import com.northfield.kitsheet.domain.AiScannedSerialResult
import com.northfield.kitsheet.domain.CrewMemberCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

class GeminiProductionAssistant(context: Context) {

    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class BriefDto(
        val productionTitle: String = "",
        val shootDate: String = "",
        val locationName: String = "",
        val locationAddress: String = "",
        val generalCrewCall: String = "07:00",
        val estimatedWrap: String = "19:00",
        val parkingNotes: String = "",
        val suggestedGearNames: List<String> = emptyList(),
    )

    @Serializable
    private data class SerialDto(
        val itemName: String = "",
        val serialNumber: String = "",
        val category: String = "Camera",
        val estimatedWeightLbs: Double = 2.5,
        val estimatedValueUsd: Double = 950.0,
    )

    suspend fun parseProducerBrief(briefText: String): AiParsedBriefResult = withContext(Dispatchers.IO) {
        val trimmed = briefText.trim()
        if (trimmed.isBlank()) {
            return@withContext fallbackBriefParse("Commercial Shoot Day")
        }

        val firebaseReady = FirebaseApp.getApps(appContext).isNotEmpty()
        if (firebaseReady) {
            val cloudResult = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(modelName = "gemini-2.5-flash")
                val prompt = """
                    Extract a film/AV production call sheet JSON from this producer brief.
                    Return ONLY raw JSON matching:
                    {"productionTitle":"","shootDate":"YYYY-MM-DD","locationName":"","locationAddress":"","generalCrewCall":"HH:MM","estimatedWrap":"HH:MM","parkingNotes":"","suggestedGearNames":["item1"]}
                    Brief:
                    $trimmed
                """.trimIndent()
                val responseText = withTimeoutOrNull(4_500L) {
                    model.generateContent(prompt).text
                }.orEmpty()
                if (responseText.isBlank()) error("AI response timeout")
                val cleanJson = extractJsonObject(responseText)
                val dto = json.decodeFromString<BriefDto>(cleanJson)
                AiParsedBriefResult(
                    productionTitle = dto.productionTitle.ifBlank { "Untitled Production" },
                    shootDate = dto.shootDate.ifBlank { "2026-12-28" },
                    locationName = dto.locationName.ifBlank { "Studio Stage A" },
                    locationAddress = dto.locationAddress.ifBlank { "TBD" },
                    generalCrewCall = dto.generalCrewCall.ifBlank { "07:00" },
                    estimatedWrap = dto.estimatedWrap.ifBlank { "18:00" },
                    parkingNotes = dto.parkingNotes,
                    suggestedCrew = listOf(
                        CrewMemberCall(
                            id = "crew-${UUID.randomUUID().toString().take(6)}",
                            name = "Lead Operator",
                            role = "DP / Camera Op",
                            department = "Camera",
                            callTime = dto.generalCrewCall.ifBlank { "07:00" },
                        ),
                    ),
                    suggestedGearNames = dto.suggestedGearNames,
                    usedCloudAi = true,
                )
            }.getOrNull()
            if (cloudResult != null) return@withContext cloudResult
        }

        fallbackBriefParse(trimmed)
    }

    suspend fun extractSerialFromPhoto(
        bitmap: Bitmap?,
        manualTagHint: String = "",
    ): AiScannedSerialResult = withContext(Dispatchers.IO) {
        val firebaseReady = FirebaseApp.getApps(appContext).isNotEmpty()
        if (firebaseReady && bitmap != null) {
            val cloudResult = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(modelName = "gemini-2.5-flash")
                val response = model.generateContent(
                    content {
                        image(bitmap)
                        text(
                            "Inspect this cinema/AV gear label or Pelican case photo. Return ONLY JSON: " +
                                "{\"itemName\":\"\",\"serialNumber\":\"\",\"category\":\"Camera\"," +
                                "\"estimatedWeightLbs\":2.5,\"estimatedValueUsd\":1200.0}. " +
                                "Hint: $manualTagHint",
                        )
                    },
                )
                val cleanJson = extractJsonObject(response.text.orEmpty())
                val dto = json.decodeFromString<SerialDto>(cleanJson)
                AiScannedSerialResult(
                    itemName = dto.itemName.ifBlank { "Cinema Gear Item" },
                    serialNumber = dto.serialNumber.ifBlank { manualTagHint.ifBlank { "SN-SCAN-01" } },
                    category = dto.category.ifBlank { "Camera" },
                    estimatedWeightLbs = dto.estimatedWeightLbs.coerceIn(0.1, 200.0),
                    estimatedValueUsd = dto.estimatedValueUsd.coerceAtLeast(0.0),
                    usedCloudAi = true,
                )
            }.getOrNull()
            if (cloudResult != null) return@withContext cloudResult
        }

        val normalizedHint = manualTagHint.trim().uppercase().ifBlank { "SN-CAM-${(1000..9999).random()}" }
        AiScannedSerialResult(
            itemName = if (normalizedHint.contains("FX")) "Sony FX Cinema Accessory" else "Captured Case Asset",
            serialNumber = normalizedHint,
            category = "Camera",
            estimatedWeightLbs = 2.2,
            estimatedValueUsd = 1150.0,
            usedCloudAi = false,
        )
    }

    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start >= 0 && end > start) raw.substring(start, end + 1) else raw
    }

    private fun fallbackBriefParse(brief: String): AiParsedBriefResult {
        val lines = brief.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val title = lines.firstOrNull()?.take(54) ?: "Production Shoot Day"
        val timeRegex = Regex("""\b([01]?\d|2[0-3]):[0-5]\d\b""")
        val times = timeRegex.findAll(brief).map { it.value }.toList()
        val callTime = times.firstOrNull() ?: "06:30"
        val wrapTime = times.getOrNull(1) ?: "18:30"
        val dateMatch = Regex("""\b20\d{2}-\d{2}-\d{2}\b""").find(brief)?.value ?: "2026-12-28"
        val locationLine = lines.firstOrNull {
            it.contains("stage", ignoreCase = true) ||
                it.contains("pier", ignoreCase = true) ||
                it.contains("studio", ignoreCase = true) ||
                it.contains("street", ignoreCase = true)
        } ?: "Location TBD (from Brief)"

        val gearHints = buildList {
            if (brief.contains("fx6", ignoreCase = true) || brief.contains("camera", ignoreCase = true)) {
                add("A-Cam Cinema Body Package")
            }
            if (brief.contains("wireless", ignoreCase = true) || brief.contains("teradek", ignoreCase = true)) {
                add("Wireless Video TX/RX Kit")
            }
            if (brief.contains("audio", ignoreCase = true) || brief.contains("boom", ignoreCase = true)) {
                add("Field Mixer & Timecode Lockit")
            }
        }

        return AiParsedBriefResult(
            productionTitle = title,
            shootDate = dateMatch,
            locationName = locationLine.take(48),
            locationAddress = "Verified from Producer Brief",
            generalCrewCall = callTime,
            estimatedWrap = wrapTime,
            parkingNotes = lines.lastOrNull()?.take(120) ?: "",
            suggestedCrew = listOf(
                CrewMemberCall(
                    id = "crew-${UUID.randomUUID().toString().take(6)}",
                    name = "Unit Crew Lead",
                    role = "Director of Photography",
                    department = "Camera",
                    callTime = callTime,
                ),
            ),
            suggestedGearNames = gearHints,
            usedCloudAi = false,
        )
    }
}
