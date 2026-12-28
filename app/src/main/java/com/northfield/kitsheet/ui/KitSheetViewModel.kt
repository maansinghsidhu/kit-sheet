package com.northfield.kitsheet.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.kitsheet.BuildConfig
import com.northfield.kitsheet.R
import com.northfield.kitsheet.data.ai.GeminiProductionAssistant
import com.northfield.kitsheet.data.billing.BillingEntitlementRepository
import com.northfield.kitsheet.data.billing.BillingPlanOffer
import com.northfield.kitsheet.data.billing.BillingUiStatus
import com.northfield.kitsheet.data.local.KitSheetRepository
import com.northfield.kitsheet.data.local.KitSheetUserPrefs
import com.northfield.kitsheet.data.local.SampleKitSeeder
import com.northfield.kitsheet.data.sync.CloudSyncRepository
import com.northfield.kitsheet.data.sync.CloudSyncStatus
import com.northfield.kitsheet.domain.CaseManifestEngine
import com.northfield.kitsheet.domain.CaseTelemetry
import com.northfield.kitsheet.domain.CaseTreeNode
import com.northfield.kitsheet.domain.CsvAndJsonExportEngine
import com.northfield.kitsheet.domain.DayRateBreakdown
import com.northfield.kitsheet.domain.DayRateInput
import com.northfield.kitsheet.domain.GearItem
import com.northfield.kitsheet.domain.KitSheetBackupPayload
import com.northfield.kitsheet.domain.PelicanCase
import com.northfield.kitsheet.domain.ProductionDayRateEngine
import com.northfield.kitsheet.domain.ShootCallSheet
import com.northfield.kitsheet.domain.VerificationPhase
import com.northfield.kitsheet.export.PdfExportEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

enum class ConsoleTab {
    CASES,
    CALL_SHEET,
}

data class KitSheetUiState(
    val isLoading: Boolean = true,
    val phase: VerificationPhase = VerificationPhase.LOAD_IN,
    val prefs: KitSheetUserPrefs = KitSheetUserPrefs(),
    val cases: List<PelicanCase> = emptyList(),
    val items: List<GearItem> = emptyList(),
    val caseTree: List<CaseTreeNode> = emptyList(),
    val telemetry: CaseTelemetry = CaseManifestEngine.computeTelemetry(emptyList(), emptyList(), false),
    val effectiveDayRateInput: DayRateInput = DayRateInput(),
    val dayRateBreakdown: DayRateBreakdown = ProductionDayRateEngine.calculate(DayRateInput()),
    val activeCallSheet: ShootCallSheet = SampleKitSeeder.starterCallSheet(0L),
    val allCallSheets: List<ShootCallSheet> = emptyList(),
    val billingOffers: List<BillingPlanOffer> = emptyList(),
    val billingStatus: BillingUiStatus = BillingUiStatus.Idle,
    val cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.LocalOnly,
    val isAiBusy: Boolean = false,
    val aiStatusMessage: String? = null,
    val bannerMessage: String? = null,
)

class KitSheetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KitSheetRepository(application)
    private val billingRepository = BillingEntitlementRepository(application, repository.preferences)
    private val geminiAssistant = GeminiProductionAssistant(application)
    private val cloudSyncRepository = CloudSyncRepository(application)

    private val selectedPhase = MutableStateFlow(VerificationPhase.LOAD_IN)
    private val aiBusy = MutableStateFlow(false)
    private val aiMessage = MutableStateFlow<String?>(null)
    private val bannerMessage = MutableStateFlow<String?>(null)

    private data class CoreInputs(
        val phase: VerificationPhase,
        val prefs: KitSheetUserPrefs,
        val cases: List<PelicanCase>,
        val items: List<GearItem>,
        val sheets: List<ShootCallSheet>,
    )

    private data class ServiceInputs(
        val offers: List<BillingPlanOffer>,
        val billingStatus: BillingUiStatus,
        val cloudStatus: CloudSyncStatus,
        val aiBusy: Boolean,
        val aiMessage: String?,
        val banner: String?,
    )

    private val coreFlow = combine(
        selectedPhase,
        repository.preferences.prefsFlow,
        repository.casesFlow,
        repository.itemsFlow,
        repository.callSheetsFlow,
    ) { phase, prefs, cases, items, sheets ->
        CoreInputs(phase, prefs, cases, items, sheets)
    }

    private val serviceFlow = combine(
        billingRepository.offers,
        billingRepository.status,
        cloudSyncRepository.status,
        aiBusy,
        aiMessage,
    ) { offers, bStatus, cStatus, busy, aiMsg ->
        ServiceInputs(offers, bStatus, cStatus, busy, aiMsg, null)
    }.combine(bannerMessage) { svc, banner ->
        svc.copy(banner = banner)
    }

    val uiState: StateFlow<KitSheetUiState> = combine(coreFlow, serviceFlow) { core, svc ->
        val effectivePhase = if (core.prefs.isWrapCheckMode) VerificationPhase.WRAP_OUT else core.phase
        val telemetry = CaseManifestEngine.computeTelemetry(
            cases = core.cases,
            items = core.items,
            isWrapCheckMode = core.prefs.isWrapCheckMode,
        )
        val tree = CaseManifestEngine.buildCaseTree(core.cases, core.items)
        val dayRateInput = core.prefs.dayRateInput.copy(
            ownedGearValueUsd = telemetry.ownedGearValueUsd,
            subRentalBillingUsd = if (core.prefs.isPro) telemetry.totalSubRentalBillingUsd else 0.0,
            subRentalCostUsd = if (core.prefs.isPro) telemetry.totalSubRentalCostUsd else 0.0,
        )
        val breakdown = ProductionDayRateEngine.calculate(dayRateInput)
        val activeSheet = core.sheets.firstOrNull { it.id == core.prefs.activeCallSheetId }
            ?: core.sheets.firstOrNull()
            ?: SampleKitSeeder.starterCallSheet(System.currentTimeMillis())

        KitSheetUiState(
            isLoading = false,
            phase = effectivePhase,
            prefs = core.prefs,
            cases = core.cases,
            items = core.items,
            caseTree = tree,
            telemetry = telemetry,
            effectiveDayRateInput = dayRateInput,
            dayRateBreakdown = breakdown,
            activeCallSheet = activeSheet,
            allCallSheets = core.sheets,
            billingOffers = svc.offers,
            billingStatus = svc.billingStatus,
            cloudSyncStatus = svc.cloudStatus,
            isAiBusy = svc.aiBusy,
            aiStatusMessage = svc.aiMessage,
            bannerMessage = svc.banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KitSheetUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeededIfEmpty()
            billingRepository.connectAndRefresh()
        }
    }

    fun onAppResume() {
        billingRepository.connectAndRefresh()
        refreshWidget()
    }

    fun clearBanner() {
        bannerMessage.value = null
    }

    fun setPhase(phase: VerificationPhase) {
        selectedPhase.value = phase
        viewModelScope.launch {
            repository.preferences.setWrapCheckMode(phase == VerificationPhase.WRAP_OUT)
            refreshWidget()
        }
    }

    fun toggleWrapCheckMode() {
        viewModelScope.launch {
            val enabled = repository.preferences.toggleWrapCheckMode()
            selectedPhase.value = if (enabled) VerificationPhase.WRAP_OUT else VerificationPhase.LOAD_IN
            refreshWidget()
        }
    }

    fun toggleCaseExpanded(caseId: String, expanded: Boolean) {
        viewModelScope.launch {
            repository.setCaseExpanded(caseId, expanded)
        }
    }

    fun addCase(pelicanCase: PelicanCase) {
        viewModelScope.launch {
            repository.upsertCase(pelicanCase)
            refreshWidget()
        }
    }

    fun deleteCase(caseId: String) {
        viewModelScope.launch {
            repository.deleteCase(caseId)
            refreshWidget()
        }
    }

    fun addGearItem(item: GearItem) {
        viewModelScope.launch {
            repository.upsertItem(item)
            refreshWidget()
        }
    }

    fun toggleItemVerification(item: GearItem) {
        val phase = uiState.value.phase
        viewModelScope.launch {
            repository.toggleItemVerification(item, phase)
            refreshWidget()
        }
    }

    fun deleteItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteItem(itemId)
            refreshWidget()
        }
    }

    fun verifyAllLoadIn() {
        viewModelScope.launch {
            repository.verifyAllLoadIn()
            refreshWidget()
        }
    }

    fun resetWrapOut() {
        viewModelScope.launch {
            repository.resetAllWrapOut()
            refreshWidget()
        }
    }

    fun updateDayRateInput(input: DayRateInput) {
        viewModelScope.launch {
            repository.saveDayRateInput(input)
            refreshWidget()
        }
    }

    fun updateScrubbedHours(hours: Double) {
        val current = uiState.value.effectiveDayRateInput
        updateDayRateInput(current.copy(hoursWorked = ProductionDayRateEngine.snapQuarterHour(hours)))
    }

    fun applyDayRateToActiveCallSheet() {
        val state = uiState.value
        val updated = state.activeCallSheet.copy(
            lockedDayRateTotalUsd = state.dayRateBreakdown.grossShootTotalUsd,
            lockedHoursWorked = state.effectiveDayRateInput.hoursWorked,
        )
        saveCallSheet(updated)
        bannerMessage.value = getApplication<Application>().getString(R.string.msg_rate_applied_call_sheet)
    }

    fun saveCallSheet(sheet: ShootCallSheet) {
        viewModelScope.launch {
            repository.upsertCallSheet(sheet)
            refreshWidget()
        }
    }

    fun parseProducerBrief(briefText: String) {
        viewModelScope.launch {
            aiBusy.value = true
            val parsed = geminiAssistant.parseProducerBrief(briefText)
            val current = uiState.value.activeCallSheet
            val updated = current.copy(
                productionTitle = parsed.productionTitle,
                shootDate = parsed.shootDate,
                locationName = parsed.locationName,
                locationAddress = parsed.locationAddress,
                generalCrewCall = parsed.generalCrewCall,
                estimatedWrap = parsed.estimatedWrap,
                parkingAndLoadInNotes = parsed.parkingNotes,
                crewCalls = if (parsed.suggestedCrew.isNotEmpty()) parsed.suggestedCrew else current.crewCalls,
            )
            repository.upsertCallSheet(updated)
            aiMessage.value = if (parsed.usedCloudAi) {
                getApplication<Application>().getString(R.string.msg_ai_brief_cloud_done)
            } else {
                getApplication<Application>().getString(R.string.msg_ai_brief_preview_done)
            }
            aiBusy.value = false
            refreshWidget()
        }
    }

    fun scanAndAddGear(bitmap: Bitmap?, manualHint: String, targetCaseId: String) {
        viewModelScope.launch {
            aiBusy.value = true
            val result = geminiAssistant.extractSerialFromPhoto(bitmap, manualHint)
            val existingCases = uiState.value.cases
            val resolvedCaseId = if (existingCases.any { it.id == targetCaseId }) {
                targetCaseId
            } else if (existingCases.isNotEmpty()) {
                existingCases.first().id
            } else {
                val fallbackCase = PelicanCase(
                    id = "case-${UUID.randomUUID().toString().take(8)}",
                    name = "A-Cam Body & AKS",
                    caseModel = "Pelican 1510 Air",
                    emptyCaseWeightLbs = 8.2,
                    isExpanded = true,
                    sortOrder = 0,
                    updatedAtEpochMs = System.currentTimeMillis(),
                )
                repository.upsertCase(fallbackCase)
                fallbackCase.id
            }
            val newItem = GearItem(
                id = "item-${UUID.randomUUID().toString().take(8)}",
                caseId = resolvedCaseId,
                name = result.itemName,
                serialNumber = result.serialNumber,
                category = result.category,
                weightLbs = result.estimatedWeightLbs,
                replacementValueUsd = result.estimatedValueUsd,
                isOwned = true,
                loadInVerified = true,
                wrapOutVerified = false,
                notes = if (result.usedCloudAi) "Scanned via Gemini 2.5 Flash" else "Scanned via Studio Tag",
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            repository.upsertItem(newItem)
            aiBusy.value = false
            bannerMessage.value = getApplication<Application>().getString(
                R.string.msg_scanned_item_added,
                newItem.name,
                newItem.serialNumber,
            )
            refreshWidget()
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setDynamicColor(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setDebugProPreview(enabled) }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        billingRepository.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingRepository.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activity)
        }
    }

    fun signOutGoogle() {
        cloudSyncRepository.signOut()
    }

    fun syncCloudNow() {
        val state = uiState.value
        viewModelScope.launch {
            cloudSyncRepository.pushBackupToCloud(
                cases = state.cases,
                items = state.items,
                callSheets = state.allCallSheets,
                dayRateInput = state.effectiveDayRateInput,
            )
        }
    }

    fun sharePlainTextManifest(sheet: ShootCallSheet) {
        val state = uiState.value
        val text = CsvAndJsonExportEngine.buildPlainTextCallSheetAndManifest(
            sheet = sheet,
            cases = state.cases,
            items = state.items,
            breakdown = state.dayRateBreakdown,
        )
        PdfExportEngine.sharePlainText(
            context = getApplication(),
            text = text,
            subject = sheet.productionTitle,
            chooserTitle = getApplication<Application>().getString(R.string.cta_share_text),
        )
    }

    fun exportCsvManifest() {
        val state = uiState.value
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            val csv = CsvAndJsonExportEngine.buildGearManifestCsv(state.cases, state.items)
            val file = withContext(Dispatchers.IO) {
                val dir = File(ctx.cacheDir, "exports").apply { mkdirs() }
                File(dir, "kitsheet-manifest.csv").apply { writeText(csv) }
            }
            PdfExportEngine.shareFile(
                context = ctx,
                file = file,
                mimeType = "text/csv",
                chooserTitle = ctx.getString(R.string.cta_export_csv),
            )
        }
    }

    fun exportCarnetPdf() {
        val state = uiState.value
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                PdfExportEngine.exportCarnetPdf(ctx, state.cases, state.items)
            }
            PdfExportEngine.shareFile(
                context = ctx,
                file = file,
                mimeType = "application/pdf",
                chooserTitle = ctx.getString(R.string.cta_carnet_pdf),
            )
        }
    }

    fun exportCallSheetPdf(sheet: ShootCallSheet) {
        val state = uiState.value
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                PdfExportEngine.exportCallSheetPdf(ctx, sheet, state.dayRateBreakdown)
            }
            PdfExportEngine.shareFile(
                context = ctx,
                file = file,
                mimeType = "application/pdf",
                chooserTitle = ctx.getString(R.string.cta_export_pdf),
            )
        }
    }

    fun exportBackupJsonToUri(uri: Uri) {
        val state = uiState.value
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            runCatching {
                val payloadJson = CsvAndJsonExportEngine.encodeBackupJson(
                    KitSheetBackupPayload(
                        exportedAtEpochMs = System.currentTimeMillis(),
                        cases = state.cases,
                        items = state.items,
                        callSheets = state.allCallSheets,
                        dayRateInput = state.effectiveDayRateInput,
                    ),
                )
                withContext(Dispatchers.IO) {
                    ctx.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payloadJson.encodeToByteArray())
                    }
                }
            }.onSuccess {
                bannerMessage.value = ctx.getString(R.string.msg_backup_exported)
            }.onFailure {
                bannerMessage.value = ctx.getString(R.string.msg_backup_failed)
            }
        }
    }

    fun importBackupJsonFromUri(uri: Uri) {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            runCatching {
                val maxAllowedPlusOne = CsvAndJsonExportEngine.MAX_IMPORT_JSON_BYTES + 1
                val bytes = withContext(Dispatchers.IO) {
                    ctx.contentResolver.openInputStream(uri)?.use { input ->
                        val out = ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var total = 0
                        while (total < maxAllowedPlusOne) {
                            val read = input.read(buffer, 0, minOf(buffer.size, maxAllowedPlusOne - total))
                            if (read <= 0) break
                            out.write(buffer, 0, read)
                            total += read
                        }
                        out.toByteArray()
                    } ?: ByteArray(0)
                }
                val payload = CsvAndJsonExportEngine.decodeAndValidateBackupJson(bytes).getOrThrow()
                repository.replaceAllFromPayload(payload)
            }.onSuccess {
                bannerMessage.value = ctx.getString(R.string.msg_backup_restored)
                refreshWidget()
            }.onFailure { err ->
                bannerMessage.value = err.localizedMessage ?: ctx.getString(R.string.msg_backup_failed)
            }
        }
    }

    fun openPrivacyPolicy() {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
    }

    private fun refreshWidget() {
        val state = uiState.value
        val verified = if (state.prefs.isWrapCheckMode) {
            state.telemetry.wrapOutVerifiedCount
        } else {
            state.telemetry.loadInVerifiedCount
        }
        viewModelScope.launch {
            repository.syncWidget(
                shootTitle = state.activeCallSheet.productionTitle,
                verifiedCount = verified,
                totalCount = state.telemetry.totalItems,
                dayTotalUsd = state.dayRateBreakdown.grossShootTotalUsd,
            )
        }
    }
}
