package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomerEntity
import com.example.data.CustomerWithPayments
import com.example.ui.CustomerFolderGroup
import com.example.ui.theme.AmountTextStyle
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters

@Composable
fun CustomerFolderCard(
    folder: CustomerFolderGroup,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onAddNewWorkForCustomer: () -> Unit,
    onAddAdvanceForCustomer: () -> Unit,
    onEntryDetailClick: (CustomerWithPayments) -> Unit,
    onToggleMixingClick: (CustomerEntity) -> Unit,
    onDeliveryClick: (CustomerEntity) -> Unit,
    onJamaClick: (CustomerWithPayments) -> Unit,
    onHisabCopyClick: (CustomerWithPayments) -> Unit,
    onDeleteEntryConfirm: (CustomerEntity) -> Unit,
    onCallClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current
    var entryToDelete by remember { mutableStateOf<CustomerEntity?>(null) }

    entryToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = { Text("Entry Hatayein?") },
            text = {
                Text("S. No. #${target.serialNo} (${target.workType}) aur iski payment history delete karna chahte hain?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val confirmed = target
                        entryToDelete = null
                        onDeleteEntryConfirm(confirmed)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = semantic.dueRed)
                ) {
                    Text("Haan, Hatayein")
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    val folderStatusColor = if (folder.isAllPaid) semantic.paidGreen else semantic.dueRed
    val mixingBadgeColor = if (folder.isAllMixingComplete) semantic.whatsappTeal else semantic.partialAmber
    val mixingBadgeBg = if (folder.isAllMixingComplete) semantic.whatsappTealContainer else semantic.partialAmberContainer
    val hasAdvanceWallet = folder.availableAdvance > 0.005

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("customer_folder_card_${folder.folderKey}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = if (isExpanded) 2.dp else 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Clickable Folder Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.FolderOpen else Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = folder.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (folder.address.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = folder.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (folder.mobile.isNotBlank()) {
                            Text(
                                text = folder.mobile,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (folder.mobile.isNotBlank()) {
                            IconButton(
                                onClick = { onCallClick(folder.mobile) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = stringResource(id = R.string.cd_call_customer),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse folder" else "Expand folder",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Orders count, Mixing Complete count, and Delivered (De Diya) count badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${folder.totalOrders} Kaam",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = mixingBadgeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TaskAlt,
                                contentDescription = null,
                                tint = mixingBadgeColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${folder.mixingCompleteCount}/${folder.totalOrders} Mixing",
                                style = MaterialTheme.typography.labelSmall,
                                color = mixingBadgeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val deliveryBadgeColor = if (folder.isAllDelivered) semantic.paidGreen else semantic.billIndigo
                    val deliveryBadgeBg = if (folder.isAllDelivered) semantic.paidGreenContainer else semantic.billIndigoContainer
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = deliveryBadgeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Usb,
                                contentDescription = null,
                                tint = deliveryBadgeColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${folder.deliveredCount}/${folder.totalOrders} De Diya",
                                style = MaterialTheme.typography.labelSmall,
                                color = deliveryBadgeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Customer Advance Wallet Badge Strip (prominently shown when wallet has balance)
                if (hasAdvanceWallet) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = semantic.customerGoldContainer,
                        border = BorderStroke(1.dp, semantic.customerGold.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("folder_advance_wallet_${folder.folderKey}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = semantic.customerGold,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.label_bacha_advance_wallet),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = semantic.customerGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = KhataFormatters.formatInr(folder.availableAdvance),
                                style = AmountTextStyle.copy(fontSize = 15.sp),
                                color = semantic.customerGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Folder Totals Bar (Bill / Jama / Baki)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            AmountColumn(
                                title = "Folder Bill",
                                amount = KhataFormatters.formatInr(folder.folderTotalBill),
                                amountColor = semantic.billIndigo,
                                modifier = Modifier.weight(1f)
                            )
                            AmountColumn(
                                title = "Folder Jama",
                                amount = KhataFormatters.formatInr(folder.folderTotalJama),
                                amountColor = semantic.paidGreen,
                                modifier = Modifier.weight(1f),
                                alignment = Alignment.CenterHorizontally
                            )
                            AmountColumn(
                                title = "Folder Baki",
                                amount = if (folder.isAllPaid) "₹0 Clear" else KhataFormatters.formatInr(folder.folderTotalBaki),
                                amountColor = folderStatusColor,
                                modifier = Modifier.weight(1f),
                                alignment = Alignment.End
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { folder.paymentProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = folderStatusColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Folder Actions: "+ Naya Kaam" + "Advance Jodein"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onAddNewWorkForCustomer,
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("add_work_for_folder_${folder.folderKey}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Naya Kaam",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onAddAdvanceForCustomer,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("folder_advance_jodein_${folder.folderKey}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, semantic.customerGold.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = semantic.customerGold
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Savings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(id = R.string.action_advance_jodein),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Expanded Entries inside this Customer Folder
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (folder.entries.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Abhi koi kaam entry nahi hai. 'Naya Kaam' jodein — ${KhataFormatters.formatInr(folder.availableAdvance)} advance apne aap bill se adjust ho jayega!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "Sabhi Entries (${folder.totalOrders})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        folder.entries.forEach { entry ->
                            FolderEntryItemCard(
                                record = entry,
                                onDetailClick = { onEntryDetailClick(entry) },
                                onToggleMixingClick = { onToggleMixingClick(entry.customer) },
                                onDeliveryClick = { onDeliveryClick(entry.customer) },
                                onJamaClick = { onJamaClick(entry) },
                                onHisabCopyClick = { onHisabCopyClick(entry) },
                                onDeleteClick = { entryToDelete = entry.customer }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FolderEntryItemCard(
    record: CustomerWithPayments,
    onDetailClick: () -> Unit,
    onToggleMixingClick: () -> Unit,
    onDeliveryClick: () -> Unit,
    onJamaClick: () -> Unit,
    onHisabCopyClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val semantic = LocalKhataSemanticColors.current
    val customer = record.customer
    val dueColor = when {
        record.isPaid -> semantic.paidGreen
        record.isPartiallyPaid -> semantic.partialAmber
        else -> semantic.dueRed
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onDetailClick)
            .testTag("folder_entry_${customer.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SerialNumberTag(serialNo = customer.serialNo)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customer.workType,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Entry: ${KhataFormatters.formatDate(customer.createdAt)}" +
                            if (customer.notes.isNotBlank()) " • ${customer.notes}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Mixing Complete & Delivery ("De Diya") status badges with dates
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MixingStatusBadge(
                    isComplete = customer.isMixingComplete,
                    completedAtMillis = customer.mixingCompletedAtMillis,
                    onClick = onToggleMixingClick,
                    testTag = "folder_entry_mixing_${customer.id}"
                )
                DeliveryStatusBadge(
                    customer = customer,
                    onClick = onDeliveryClick,
                    testTag = "folder_entry_de_diya_${customer.id}"
                )
            }

            // Compact Financial Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CompactAmount("Bill", KhataFormatters.formatInr(customer.totalBill), semantic.billIndigo)
                CompactAmount("Jama", KhataFormatters.formatInr(record.totalPaid), semantic.paidGreen)
                CompactAmount(
                    label = "Baki",
                    value = if (record.isPaid) "₹0 Clear" else KhataFormatters.formatInr(record.remainingDue),
                    color = dueColor
                )
            }

            // Quick Actions: Jama | Hisab Copy | Hatayein
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onJamaClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("folder_entry_jama_${customer.id}"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(Icons.Rounded.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(id = R.string.action_jama_short),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onHisabCopyClick,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("folder_entry_copy_${customer.id}"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, semantic.whatsappTeal.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.whatsappTeal)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(id = R.string.action_whatsapp_copy),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("folder_entry_delete_${customer.id}"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, semantic.dueRed.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.dueRed)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = stringResource(id = R.string.action_remove_entry),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactAmount(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = AmountTextStyle.copy(fontSize = 13.sp),
            color = color
        )
    }
}
