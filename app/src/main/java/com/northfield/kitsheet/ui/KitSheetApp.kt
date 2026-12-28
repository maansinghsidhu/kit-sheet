package com.northfield.kitsheet.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.kitsheet.R
import com.northfield.kitsheet.domain.VerificationPhase
import com.northfield.kitsheet.ui.components.AddGearItemDialog
import com.northfield.kitsheet.ui.components.AddPelicanCaseDialog
import com.northfield.kitsheet.ui.components.CallSheetBuilderPane
import com.northfield.kitsheet.ui.components.CaseTreeSection
import com.northfield.kitsheet.ui.components.DayRateOtBottomSheet
import com.northfield.kitsheet.ui.components.LoadoutAndOtConsoleCanvas
import com.northfield.kitsheet.ui.components.ProPaywallAndSettingsSheet
import com.northfield.kitsheet.ui.components.SerialScannerSheet
import com.northfield.kitsheet.ui.theme.KitSheetTheme
import com.northfield.kitsheet.ui.theme.TabularMetricStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun KitSheetApp(
    viewModel: KitSheetViewModel,
    launchAction: String? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by rememberSaveable { mutableStateOf(ConsoleTab.CASES) }
    var showDayRateSheet by rememberSaveable { mutableStateOf(false) }
    var showProSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showScannerSheet by rememberSaveable { mutableStateOf(false) }
    var showAddCaseDialog by rememberSaveable { mutableStateOf(false) }
    var addGearTargetCaseId by rememberSaveable { mutableStateOf<String?>(null) }
    var handledLaunchAction by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(launchAction) {
        if (launchAction != null && launchAction != handledLaunchAction) {
            handledLaunchAction = launchAction
            when (launchAction) {
                "com.northfield.kitsheet.ACTION_WRAP_CHECK" -> {
                    activeTab = ConsoleTab.CASES
                    viewModel.setPhase(VerificationPhase.WRAP_OUT)
                }

                "com.northfield.kitsheet.ACTION_OT_CALC" -> {
                    showDayRateSheet = true
                }

                "com.northfield.kitsheet.ACTION_CALL_SHEET" -> {
                    activeTab = ConsoleTab.CALL_SHEET
                }
            }
        }
    }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) viewModel.exportBackupJsonToUri(uri)
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.importBackupJsonFromUri(uri)
    }

    KitSheetTheme(useDynamicColor = state.prefs.useDynamicColor) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    ConsoleTopBar(
                        shootTitle = state.activeCallSheet.productionTitle,
                        isWrapCheckMode = state.prefs.isWrapCheckMode,
                        isPro = state.prefs.isPro,
                        onToggleWrapMode = { viewModel.toggleWrapCheckMode() },
                        onOpenSettings = { showProSettingsSheet = true },
                    )
                },
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .navigationBarsPadding(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable { showDayRateSheet = true }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("pill_open_ot_drawer"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(
                                        R.string.dock_ot_summary_fmt,
                                        state.effectiveDayRateInput.hoursWorked,
                                        state.dayRateBreakdown.ot15Hours + state.dayRateBreakdown.dt20Hours,
                                    ),
                                    style = TabularMetricStyle,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "$%,.2f ▲",
                                    state.dayRateBreakdown.grossShootTotalUsd,
                                ),
                                style = TabularMetricStyle,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("txt_dock_day_total"),
                            )
                        }

                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            NavigationBarItem(
                                selected = activeTab == ConsoleTab.CASES,
                                onClick = { activeTab = ConsoleTab.CASES },
                                icon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
                                label = { Text(stringResource(R.string.nav_cases)) },
                                modifier = Modifier.testTag("dock_cases"),
                            )
                            NavigationBarItem(
                                selected = showDayRateSheet,
                                onClick = { showDayRateSheet = true },
                                icon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
                                label = { Text(stringResource(R.string.nav_day_rate)) },
                                modifier = Modifier.testTag("dock_day_rate"),
                            )
                            NavigationBarItem(
                                selected = activeTab == ConsoleTab.CALL_SHEET,
                                onClick = { activeTab = ConsoleTab.CALL_SHEET },
                                icon = { Icon(Icons.Default.Description, contentDescription = null) },
                                label = { Text(stringResource(R.string.nav_call_sheet)) },
                                modifier = Modifier.testTag("dock_call_sheet"),
                            )
                            NavigationBarItem(
                                selected = showProSettingsSheet,
                                onClick = { showProSettingsSheet = true },
                                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                label = { Text(stringResource(R.string.nav_pro_sync)) },
                                modifier = Modifier.testTag("dock_pro_sync"),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    when (activeTab) {
                        ConsoleTab.CASES -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp)
                                    .testTag("list_case_tree"),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                item {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LoadoutAndOtConsoleCanvas(
                                        telemetry = state.telemetry,
                                        phase = state.phase,
                                        dayRateInput = state.effectiveDayRateInput,
                                        breakdown = state.dayRateBreakdown,
                                        onHoursScrubbed = { viewModel.updateScrubbedHours(it) },
                                    )
                                }

                                item {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        FilterChip(
                                            selected = state.phase == VerificationPhase.LOAD_IN,
                                            onClick = { viewModel.setPhase(VerificationPhase.LOAD_IN) },
                                            label = { Text(stringResource(R.string.phase_load_in)) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("chip_phase_load_in"),
                                        )
                                        FilterChip(
                                            selected = state.phase == VerificationPhase.WRAP_OUT,
                                            onClick = { viewModel.setPhase(VerificationPhase.WRAP_OUT) },
                                            label = { Text(stringResource(R.string.phase_wrap_out)) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("chip_phase_wrap_out"),
                                        )
                                        OutlinedButton(
                                            onClick = { showAddCaseDialog = true },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_add_case"),
                                        ) {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.cta_add_case))
                                        }
                                        Button(
                                            onClick = { showScannerSheet = true },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_scan_serial"),
                                        ) {
                                            Icon(
                                                Icons.Default.QrCodeScanner,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.cta_scan_serial))
                                        }
                                    }
                                }

                                if (state.caseTree.isEmpty()) {
                                    item {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outline,
                                                    RoundedCornerShape(16.dp),
                                                )
                                                .padding(20.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.empty_cases_title),
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                            Text(
                                                text = stringResource(R.string.empty_cases_body),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Button(
                                                onClick = { showAddCaseDialog = true },
                                                modifier = Modifier.heightIn(min = 48.dp),
                                            ) {
                                                Text(stringResource(R.string.cta_add_first_case))
                                            }
                                        }
                                    }
                                } else {
                                    items(state.caseTree, key = { it.pelicanCase.id }) { rootNode ->
                                        CaseTreeSection(
                                            node = rootNode,
                                            phase = state.phase,
                                            isWrapCheckMode = state.prefs.isWrapCheckMode,
                                            onToggleExpand = { id, expanded ->
                                                viewModel.toggleCaseExpanded(id, expanded)
                                            },
                                            onToggleVerifyItem = { item ->
                                                viewModel.toggleItemVerification(item)
                                            },
                                            onAddItemToCase = { targetId ->
                                                addGearTargetCaseId = targetId
                                            },
                                            onDeleteItem = { itemId ->
                                                viewModel.deleteItem(itemId)
                                            },
                                            onDeleteCase = { caseId ->
                                                viewModel.deleteCase(caseId)
                                            },
                                        )
                                    }
                                }

                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp, bottom = 18.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { viewModel.verifyAllLoadIn() },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_verify_all_load_in"),
                                        ) {
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.cta_verify_all_load_in))
                                        }
                                        OutlinedButton(
                                            onClick = { viewModel.resetWrapOut() },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_reset_wrap_out"),
                                        ) {
                                            Text(stringResource(R.string.cta_reset_wrap_check))
                                        }
                                    }
                                }
                            }
                        }

                        ConsoleTab.CALL_SHEET -> {
                            CallSheetBuilderPane(
                                callSheet = state.activeCallSheet,
                                breakdown = state.dayRateBreakdown,
                                isPro = state.prefs.isPro,
                                isAiParsing = state.isAiBusy,
                                aiStatusMessage = state.aiStatusMessage,
                                onSaveCallSheet = { viewModel.saveCallSheet(it) },
                                onParseBrief = { viewModel.parseProducerBrief(it) },
                                onSharePlainText = { viewModel.sharePlainTextManifest(it) },
                                onExportPdf = { viewModel.exportCallSheetPdf(it) },
                                onOpenPaywall = { showProSettingsSheet = true },
                            )
                        }
                    }
                }
            }

            if (showDayRateSheet) {
                DayRateOtBottomSheet(
                    input = state.effectiveDayRateInput,
                    breakdown = state.dayRateBreakdown,
                    isPro = state.prefs.isPro,
                    onUpdateInput = { viewModel.updateDayRateInput(it) },
                    onApplyToCallSheet = { viewModel.applyDayRateToActiveCallSheet() },
                    onOpenPaywall = {
                        showDayRateSheet = false
                        showProSettingsSheet = true
                    },
                    onDismiss = { showDayRateSheet = false },
                )
            }

            if (showScannerSheet) {
                val targetCaseId = state.cases.firstOrNull()?.id ?: "case-1510-acam"
                SerialScannerSheet(
                    isScanning = state.isAiBusy,
                    onCaptureOrAnalyze = { bitmap, hint ->
                        viewModel.scanAndAddGear(bitmap, hint, targetCaseId)
                        showScannerSheet = false
                    },
                    onDismiss = { showScannerSheet = false },
                )
            }

            if (showProSettingsSheet) {
                ProPaywallAndSettingsSheet(
                    isPro = state.prefs.isPro,
                    debugProPreviewEnabled = state.prefs.debugProPreviewEnabled,
                    useDynamicColor = state.prefs.useDynamicColor,
                    offers = state.billingOffers,
                    billingStatus = state.billingStatus,
                    cloudSyncStatus = state.cloudSyncStatus,
                    onPurchaseSku = { activity, sku -> viewModel.launchPurchase(activity, sku) },
                    onRestorePurchases = { viewModel.restorePurchases() },
                    onToggleDebugProPreview = { viewModel.setDebugProPreview(it) },
                    onToggleDynamicColor = { viewModel.setDynamicColor(it) },
                    onGoogleSignIn = { activity -> viewModel.signInWithGoogle(activity) },
                    onCloudSyncNow = { viewModel.syncCloudNow() },
                    onSignOut = { viewModel.signOutGoogle() },
                    onExportCsv = { viewModel.exportCsvManifest() },
                    onExportCarnetPdf = {
                        if (state.prefs.isPro) {
                            viewModel.exportCarnetPdf()
                        }
                    },
                    onExportJsonBackup = {
                        exportJsonLauncher.launch("kitsheet-backup.json")
                    },
                    onImportJsonBackup = {
                        importJsonLauncher.launch(arrayOf("application/json", "text/plain"))
                    },
                    onOpenPrivacyPolicy = { viewModel.openPrivacyPolicy() },
                    onDismiss = { showProSettingsSheet = false },
                )
            }

            if (showAddCaseDialog) {
                AddPelicanCaseDialog(
                    existingCases = state.cases,
                    onConfirm = { newCase ->
                        viewModel.addCase(newCase)
                        showAddCaseDialog = false
                    },
                    onDismiss = { showAddCaseDialog = false },
                )
            }

            val gearTarget = addGearTargetCaseId
            if (gearTarget != null) {
                AddGearItemDialog(
                    targetCaseId = gearTarget,
                    onConfirm = { newItem ->
                        viewModel.addGearItem(newItem)
                        addGearTargetCaseId = null
                    },
                    onDismiss = { addGearTargetCaseId = null },
                )
            }
        }
    }
}

@Composable
private fun ConsoleTopBar(
    shootTitle: String,
    isWrapCheckMode: Boolean,
    isPro: Boolean,
    onToggleWrapMode: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("tag_app_title"),
                )
                if (isPro) {
                    Text(
                        text = stringResource(R.string.badge_pro),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = shootTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = isWrapCheckMode,
                onClick = onToggleWrapMode,
                label = {
                    Text(
                        text = if (isWrapCheckMode) {
                            stringResource(R.string.mode_wrap_check_on)
                        } else {
                            stringResource(R.string.mode_load_in)
                        },
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_wrap_check_toggle"),
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_pro_settings"),
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.cd_open_settings),
                )
            }
        }
    }
}
