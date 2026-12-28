package com.northfield.kitsheet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.kitsheet.R
import com.northfield.kitsheet.domain.GearItem
import com.northfield.kitsheet.domain.PelicanCase
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun AddPelicanCaseDialog(
    existingCases: List<PelicanCase>,
    onConfirm: (PelicanCase) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var caseModel by rememberSaveable { mutableStateOf("Pelican 1510 Air") }
    var emptyWeightText by rememberSaveable { mutableStateOf("8.2") }
    var parentId by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.dialog_add_case_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_case_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_case_name"),
                )
                OutlinedTextField(
                    value = caseModel,
                    onValueChange = { caseModel = it },
                    label = { Text(stringResource(R.string.field_case_model)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_case_model"),
                )
                OutlinedTextField(
                    value = emptyWeightText,
                    onValueChange = { emptyWeightText = it },
                    label = { Text(stringResource(R.string.field_empty_weight_lbs)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_case_weight"),
                )
                if (existingCases.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.field_parent_case_optional),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FilterChip(
                            selected = parentId == null,
                            onClick = { parentId = null },
                            label = { Text(stringResource(R.string.option_top_level_case)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                        existingCases.filter { it.parentCaseId == null }.take(5).forEach { root ->
                            FilterChip(
                                selected = parentId == root.id,
                                onClick = { parentId = root.id },
                                label = { Text(root.name) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim().ifBlank { "B-Cam Accessory Case" }
                    onConfirm(
                        PelicanCase(
                            id = "case-${UUID.randomUUID().toString().take(8)}",
                            name = cleanName,
                            caseModel = caseModel.trim().ifBlank { "Pelican 1510 Air" },
                            parentCaseId = parentId,
                            emptyCaseWeightLbs = (emptyWeightText.toDoubleOrNull() ?: 8.0).coerceIn(0.0, 200.0),
                            isExpanded = true,
                            sortOrder = existingCases.size,
                            updatedAtEpochMs = System.currentTimeMillis(),
                        ),
                    )
                },
                modifier = Modifier.testTag("btn_confirm_add_case"),
            ) {
                Text(stringResource(R.string.cta_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_cancel_add_case"),
            ) {
                Text(stringResource(R.string.cta_cancel))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AddGearItemDialog(
    targetCaseId: String,
    initialName: String = "",
    initialSerial: String = "",
    onConfirm: (GearItem) -> Unit,
    onDismiss: () -> Unit,
) {
    var itemName by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var serial by rememberSaveable(initialSerial) { mutableStateOf(initialSerial) }
    var category by rememberSaveable { mutableStateOf("Camera") }
    var weightText by rememberSaveable { mutableStateOf("2.5") }
    var valueText by rememberSaveable { mutableStateOf("1200") }
    var isOwned by rememberSaveable { mutableStateOf(true) }
    var subCostText by rememberSaveable { mutableStateOf("0") }
    var subBillText by rememberSaveable { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.dialog_add_gear_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text(stringResource(R.string.field_gear_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_gear_name"),
                )
                OutlinedTextField(
                    value = serial,
                    onValueChange = { serial = it },
                    label = { Text(stringResource(R.string.field_serial_number)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_gear_serial"),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(stringResource(R.string.field_category)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text(stringResource(R.string.field_weight_lbs)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = valueText,
                        onValueChange = { valueText = it },
                        label = { Text(stringResource(R.string.field_value_usd)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Checkbox(
                        checked = isOwned,
                        onCheckedChange = { isOwned = it },
                    )
                    Text(
                        text = stringResource(R.string.checkbox_owned_gear),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (!isOwned) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = subCostText,
                            onValueChange = { subCostText = it },
                            label = { Text(stringResource(R.string.field_subrental_cost)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = subBillText,
                            onValueChange = { subBillText = it },
                            label = { Text(stringResource(R.string.field_subrental_bill)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = itemName.trim().ifBlank { "Cinema Gear Item" }
                    val cleanSerial = serial.trim().ifBlank { "SN-${(10000..99999).random()}" }
                    onConfirm(
                        GearItem(
                            id = "item-${UUID.randomUUID().toString().take(8)}",
                            caseId = targetCaseId,
                            name = cleanName,
                            serialNumber = cleanSerial,
                            category = category.trim().ifBlank { "Camera" },
                            weightLbs = (weightText.toDoubleOrNull() ?: 2.0).coerceIn(0.0, 500.0),
                            replacementValueUsd = (valueText.toDoubleOrNull() ?: 500.0).coerceAtLeast(0.0),
                            isOwned = isOwned,
                            subRentalDailyCostUsd = if (isOwned) 0.0 else (subCostText.toDoubleOrNull() ?: 0.0),
                            subRentalBillingUsd = if (isOwned) 0.0 else (subBillText.toDoubleOrNull() ?: 0.0),
                            loadInVerified = true,
                            wrapOutVerified = false,
                            updatedAtEpochMs = System.currentTimeMillis(),
                        ),
                    )
                },
                modifier = Modifier.testTag("btn_confirm_add_gear"),
            ) {
                Text(stringResource(R.string.cta_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_cancel_add_gear"),
            ) {
                Text(stringResource(R.string.cta_cancel))
            }
        },
    )
}
