package com.northfield.kitsheet.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CsvAndJsonExportEngineTest {

    @Test
    fun `escapeCsvCell neutralizes formula injection prefixes`() {
        assertThat(CsvAndJsonExportEngine.escapeCsvCell("=CMD('calc')")).isEqualTo("\"'=CMD('calc')\"")
        assertThat(CsvAndJsonExportEngine.escapeCsvCell("+SUM(A1:A2)")).isEqualTo("\"'+SUM(A1:A2)\"")
        assertThat(CsvAndJsonExportEngine.escapeCsvCell("-1+1")).isEqualTo("\"'-1+1\"")
        assertThat(CsvAndJsonExportEngine.escapeCsvCell("@evil")).isEqualTo("\"'@evil\"")
        assertThat(CsvAndJsonExportEngine.escapeCsvCell("  =1+1")).isEqualTo("\"'  =1+1\"")
        assertThat(CsvAndJsonExportEngine.escapeCsvCell("Sony \"FX6\"")).isEqualTo("\"Sony \"\"FX6\"\"\"")
    }

    @Test
    fun `backup json roundtrip succeeds and rejects oversized payloads`() {
        val payload = KitSheetBackupPayload(
            exportedAtEpochMs = 123456L,
            cases = listOf(PelicanCase("c1", "A-Cam", "Pelican 1510")),
            items = listOf(GearItem("i1", "c1", "FX6", "SN1", "Camera", 5.0, 6000.0)),
            callSheets = emptyList(),
            dayRateInput = DayRateInput(),
        )
        val encoded = CsvAndJsonExportEngine.encodeBackupJson(payload)
        val decoded = CsvAndJsonExportEngine.decodeAndValidateBackupJson(encoded.encodeToByteArray())
        assertThat(decoded.isSuccess).isTrue()
        assertThat(decoded.getOrThrow().items).hasSize(1)

        val oversized = ByteArray(CsvAndJsonExportEngine.MAX_IMPORT_JSON_BYTES + 10) { 'a'.code.toByte() }
        val rejected = CsvAndJsonExportEngine.decodeAndValidateBackupJson(oversized)
        assertThat(rejected.isFailure).isTrue()
    }
}
