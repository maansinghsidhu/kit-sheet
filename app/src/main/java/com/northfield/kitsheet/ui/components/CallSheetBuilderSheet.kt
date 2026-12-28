package com.northfield.kitsheet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.kitsheet.R
import com.northfield.kitsheet.domain.CrewMemberCall
import com.northfield.kitsheet.domain.DayRateBreakdown
import com.northfield.kitsheet.domain.ShootCallSheet
import com.northfield.kitsheet.ui.theme.TabularMetricStyle
import java.util.Locale
import java.util.UUID

@Composable
fun CallSheetBuilderPane(
    callSheet: ShootCallSheet,
    breakdown: DayRateBreakdown,
    isPro: Boolean,
    isAiParsing: Boolean,
    aiStatusMessage: String?,
    onSaveCallSheet: (ShootCallSheet) -> Unit,
    onParseBrief: (String) -> Unit,
    onSharePlainText: (ShootCallSheet) -> Unit,
    onExportPdf: (ShootCallSheet) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable(callSheet.id, callSheet.productionTitle) {
        mutableStateOf(callSheet.productionTitle)
    }
    var shootDate by rememberSaveable(callSheet.id, callSheet.shootDate) {
        mutableStateOf(callSheet.shootDate)
    }
    var client by rememberSaveable(callSheet.id, callSheet.clientOrAgency) {
        mutableStateOf(callSheet.clientOrAgency)
    }
    var locationName by rememberSaveable(callSheet.id, callSheet.locationName) {
        mutableStateOf(callSheet.locationName)
    }
    var locationAddress by rememberSaveable(callSheet.id, callSheet.locationAddress) {
        mutableStateOf(callSheet.locationAddress)
    }
    var crewCall by rememberSaveable(callSheet.id, callSheet.generalCrewCall) {
        mutableStateOf(callSheet.generalCrewCall)
    }
    var estWrap by rememberSaveable(callSheet.id, callSheet.estimatedWrap) {
        mutableStateOf(callSheet.estimatedWrap)
    }
    var hospital by rememberSaveable(callSheet.id, callSheet.nearestHospital) {
        mutableStateOf(callSheet.nearestHospital)
    }
    var parkingNotes by rememberSaveable(callSheet.id, callSheet.parkingAndLoadInNotes) {
        mutableStateOf(callSheet.parkingAndLoadInNotes)
    }
    var briefInput by rememberSaveable { mutableStateOf("") }
    var newCrewName by rememberSaveable { mutableStateOf("") }
    var newCrewRole by rememberSaveable { mutableStateOf("") }
    var newCrewCallTime by rememberSaveable { mutableStateOf(callSheet.generalCrewCall) }

    fun currentEditedSheet(): ShootCallSheet = callSheet.copy(
        productionTitle = title.trim().ifBlank { callSheet.productionTitle },
        shootDate = shootDate.trim().ifBlank { callSheet.shootDate },
        clientOrAgency = client.trim(),
        locationName = locationName.trim(),
        locationAddress = locationAddress.trim(),
        generalCrewCall = crewCall.trim().ifBlank { "06:30" },
        estimatedWrap = estWrap.trim().ifBlank { "18:00" },
        nearestHospital = hospital.trim(),
        parkingAndLoadInNotes = parkingNotes.trim(),
        lockedDayRateTotalUsd = breakdown.grossShootTotalUsd,
        lockedHoursWorked = breakdown.regularHours + breakdown.ot15Hours + breakdown.dt20Hours,
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.ai_brief_extractor_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                OutlinedTextField(
                    value = briefInput,
                    onValueChange = { briefInput = it },
                    label = { Text(stringResource(R.string.field_producer_brief)) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_producer_brief"),
                )
                if (!aiStatusMessage.isNullOrBlank()) {
                    Text(
                        text = aiStatusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("txt_ai_brief_status"),
                    )
                }
                Button(
                    onClick = {
                        if (isPro) {
                            onParseBrief(briefInput)
                        } else {
                            onOpenPaywall()
                        }
                    },
                    enabled = !isAiParsing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_parse_producer_brief"),
                ) {
                    if (isAiParsing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (isPro) {
                            stringResource(R.string.cta_extract_call_sheet_ai)
                        } else {
                            stringResource(R.string.cta_unlock_ai_brief_pro)
                        },
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.section_shoot_details),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.field_production_title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_callsheet_title"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = shootDate,
                        onValueChange = { shootDate = it },
                        label = { Text(stringResource(R.string.field_shoot_date)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = client,
                        onValueChange = { client = it },
                        label = { Text(stringResource(R.string.field_client_agency)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = locationName,
                    onValueChange = { locationName = it },
                    label = { Text(stringResource(R.string.field_location_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_callsheet_location"),
                )
                OutlinedTextField(
                    value = locationAddress,
                    onValueChange = { locationAddress = it },
                    label = { Text(stringResource(R.string.field_location_address)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = crewCall,
                        onValueChange = { crewCall = it },
                        label = { Text(stringResource(R.string.field_crew_call)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = estWrap,
                        onValueChange = { estWrap = it },
                        label = { Text(stringResource(R.string.field_est_wrap)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = hospital,
                    onValueChange = { hospital = it },
                    label = { Text(stringResource(R.string.field_nearest_hospital)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = parkingNotes,
                    onValueChange = { parkingNotes = it },
                    label = { Text(stringResource(R.string.field_parking_notes)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { onSaveCallSheet(currentEditedSheet()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_call_sheet"),
                ) {
                    Text(stringResource(R.string.cta_save_call_sheet))
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.section_crew_roster, callSheet.crewCalls.size),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        items(callSheet.crewCalls, key = { it.id }) { member ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${member.name} · ${member.role}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "${member.callTime} · ${member.department} ${member.phone}",
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = {
                        val updated = callSheet.copy(
                            crewCalls = callSheet.crewCalls.filterNot { it.id == member.id },
                        )
                        onSaveCallSheet(updated)
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_crew_member),
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newCrewName,
                        onValueChange = { newCrewName = it },
                        label = { Text(stringResource(R.string.field_crew_name)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_crew_name"),
                    )
                    OutlinedTextField(
                        value = newCrewRole,
                        onValueChange = { newCrewRole = it },
                        label = { Text(stringResource(R.string.field_crew_role)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_crew_role"),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newCrewCallTime,
                        onValueChange = { newCrewCallTime = it },
                        label = { Text(stringResource(R.string.field_crew_call)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = {
                            if (newCrewName.isNotBlank()) {
                                val nextCrew = CrewMemberCall(
                                    id = "crew-${UUID.randomUUID().toString().take(6)}",
                                    name = newCrewName.trim(),
                                    role = newCrewRole.trim().ifBlank { "Camera Utility" },
                                    department = "Production",
                                    callTime = newCrewCallTime.trim().ifBlank { crewCall },
                                )
                                onSaveCallSheet(
                                    currentEditedSheet().copy(crewCalls = callSheet.crewCalls + nextCrew),
                                )
                                newCrewName = ""
                                newCrewRole = ""
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_crew_member"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.cta_add_crew))
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = String.format(
                        Locale.US,
                        "%s: $%,.2f",
                        stringResource(R.string.breakdown_gross_total),
                        breakdown.grossShootTotalUsd,
                    ),
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onSharePlainText(currentEditedSheet()) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_share_callsheet_text"),
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.cta_share_text))
                    }
                    Button(
                        onClick = {
                            if (isPro) {
                                onExportPdf(currentEditedSheet())
                            } else {
                                onOpenPaywall()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_callsheet_pdf"),
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.cta_export_pdf))
                    }
                }
            }
            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}
