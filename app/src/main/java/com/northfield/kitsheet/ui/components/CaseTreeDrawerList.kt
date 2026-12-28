package com.northfield.kitsheet.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.kitsheet.R
import com.northfield.kitsheet.domain.CaseTreeNode
import com.northfield.kitsheet.domain.GearItem
import com.northfield.kitsheet.domain.VerificationPhase
import com.northfield.kitsheet.ui.theme.RedlineAlertDark
import com.northfield.kitsheet.ui.theme.RedlineAlertLight
import com.northfield.kitsheet.ui.theme.TabularMetricStyle
import com.northfield.kitsheet.ui.theme.VerifiedGreenDark
import com.northfield.kitsheet.ui.theme.VerifiedGreenLight
import java.util.Locale

@Composable
fun CaseTreeSection(
    node: CaseTreeNode,
    phase: VerificationPhase,
    isWrapCheckMode: Boolean,
    onToggleExpand: (String, Boolean) -> Unit,
    onToggleVerifyItem: (GearItem) -> Unit,
    onAddItemToCase: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onDeleteCase: (String) -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val indentDp = (node.depth * 18).dp
    val verifiedCount = if (phase == VerificationPhase.WRAP_OUT) {
        node.wrapOutVerifiedCount
    } else {
        node.loadInVerifiedCount
    }
    val hasWrapAlert = isWrapCheckMode && (node.totalItemCount - node.wrapOutVerifiedCount > 0)
    val borderColor = if (hasWrapAlert) {
        if (isDark) RedlineAlertDark else RedlineAlertLight
    } else {
        MaterialTheme.colorScheme.outline
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = indentDp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (node.depth == 0) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                )
                .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                .clickable { onToggleExpand(node.pelicanCase.id, !node.pelicanCase.isExpanded) }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("case_header_${node.pelicanCase.id}"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (node.depth > 0) {
                    Icons.Default.SubdirectoryArrowRight
                } else {
                    Icons.Default.Inventory2
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = node.pelicanCase.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%s · %d/%d · %.1f lbs · $%,.0f",
                        node.pelicanCase.caseModel,
                        verifiedCount,
                        node.totalItemCount,
                        node.cumulativeWeightLbs,
                        node.cumulativeReplacementValueUsd,
                    ),
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (hasWrapAlert) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = stringResource(R.string.cd_wrap_missing_badge),
                    tint = if (isDark) RedlineAlertDark else RedlineAlertLight,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(20.dp),
                )
            }
            IconButton(
                onClick = { onAddItemToCase(node.pelicanCase.id) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_add_item_${node.pelicanCase.id}"),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_add_item_to_case),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(
                onClick = { onDeleteCase(node.pelicanCase.id) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_delete_case_${node.pelicanCase.id}"),
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_case),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = if (node.pelicanCase.isExpanded) {
                    Icons.Default.ExpandLess
                } else {
                    Icons.Default.ExpandMore
                },
                contentDescription = stringResource(R.string.cd_toggle_case_drawer),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AnimatedVisibility(visible = node.pelicanCase.isExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (node.directItems.isEmpty() && node.children.isEmpty()) {
                    Text(
                        text = stringResource(R.string.case_empty_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp),
                    )
                }
                node.directItems.forEach { item ->
                    SwipeableGearItemRow(
                        item = item,
                        phase = phase,
                        isWrapCheckMode = isWrapCheckMode,
                        onToggleVerify = { onToggleVerifyItem(item) },
                        onDelete = { onDeleteItem(item.id) },
                    )
                }
                node.children.forEach { childNode ->
                    CaseTreeSection(
                        node = childNode,
                        phase = phase,
                        isWrapCheckMode = isWrapCheckMode,
                        onToggleExpand = onToggleExpand,
                        onToggleVerifyItem = onToggleVerifyItem,
                        onAddItemToCase = onAddItemToCase,
                        onDeleteItem = onDeleteItem,
                        onDeleteCase = onDeleteCase,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableGearItemRow(
    item: GearItem,
    phase: VerificationPhase,
    isWrapCheckMode: Boolean,
    onToggleVerify: () -> Unit,
    onDelete: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val haptics = LocalHapticFeedback.current
    val isVerified = if (phase == VerificationPhase.WRAP_OUT) {
        item.wrapOutVerified
    } else {
        item.loadInVerified
    }
    val missingAtWrap = isWrapCheckMode && !item.wrapOutVerified
    val greenColor = if (isDark) VerifiedGreenDark else VerifiedGreenLight
    val redColor = if (isDark) RedlineAlertDark else RedlineAlertLight

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { targetValue ->
            if (targetValue == SwipeToDismissBoxValue.StartToEnd ||
                targetValue == SwipeToDismissBoxValue.EndToStart
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggleVerify()
            }
            false
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = stringResource(R.string.swipe_check_action),
                    style = MaterialTheme.typography.labelLarge,
                    color = greenColor,
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gear_row_${item.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = if (missingAtWrap) redColor else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleVerify()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_verify_item_${item.id}"),
            ) {
                Icon(
                    imageVector = if (isVerified) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = stringResource(R.string.cd_verify_gear_item),
                    tint = when {
                        isVerified -> greenColor
                        missingAtWrap -> redColor
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val ownershipBadge = if (item.isOwned) {
                    stringResource(R.string.badge_owned)
                } else {
                    stringResource(R.string.badge_subrental)
                }
                Text(
                    text = String.format(
                        Locale.US,
                        "%s · %s · %.1f lbs · $%,.0f",
                        item.serialNumber,
                        ownershipBadge,
                        item.weightLbs,
                        item.replacementValueUsd,
                    ),
                    style = TabularMetricStyle,
                    color = if (missingAtWrap) redColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_delete_item_${item.id}"),
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_item),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
