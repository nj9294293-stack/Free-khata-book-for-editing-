package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomerWithPayments
import com.example.data.PaymentEntity
import com.example.ui.theme.AmountTextStyle
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomerDetailSheet(
    record: CustomerWithPayments,
    customerAvailableAdvance: Double,
    onDismiss: () -> Unit,
    onToggleMixingClick: () -> Unit,
    onDeliveryClick: () -> Unit,
    onAddAdvanceClick: () -> Unit,
    onAddPaymentClick: () -> Unit,
    onEditCustomerClick: () -> Unit,
    onDeleteCustomerConfirm: () -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    onCopyWhatsAppClick: () -> Unit,
    onShareWhatsAppClick: () -> Unit,
    onCallClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LocalKhataSemanticColors.current
    val customer = record.customer

    var showDeleteCustomerDialog by remember { mutableStateOf(false) }
    var paymentToDelete by remember { mutableStateOf<PaymentEntity?>(null) }

    if (showDeleteCustomerDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteCustomerDialog = false },
            title = { Text("Entry Delete Karein?") },
            text = {
                Text("S. No. #${customer.serialNo} (${customer.name}) ka khata aur sabhi payment history hamesha ke liye hat jayega.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteCustomerDialog = false
                        onDeleteCustomerConfirm()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = semantic.dueRed)
                ) {
                    Text("Haan, Delete Karein")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCustomerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    paymentToDelete?.let { payment ->
        AlertDialog(
            onDismissRequest = { paymentToDelete = null },
            title = { Text("Payment Entry Hatayein?") },
            text = {
                Text("${KhataFormatters.formatInr(payment.amount)} (${KhataFormatters.formatDate(payment.paymentDateMillis)}) ki entry delete karein? Isse Baki Raqam dubara badh jayegi.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = payment
                        paymentToDelete = null
                        onDeletePayment(target)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = semantic.dueRed)
                ) {
                    Text("Delete Karein")
                }
            },
            dismissButton = {
                TextButton(onClick = { paymentToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SerialNumberTag(serialNo = customer.serialNo)
                        Text(
                            text = customer.name,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${customer.workType} • Entry: ${KhataFormatters.formatDate(customer.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (customer.address.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Pata: ${customer.address}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (customer.mobile.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = customer.mobile,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (customer.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Note: ${customer.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MixingStatusBadge(
                            isComplete = customer.isMixingComplete,
                            completedAtMillis = customer.mixingCompletedAtMillis,
                            onClick = onToggleMixingClick,
                            testTag = "detail_mixing_badge_${customer.id}"
                        )
                        DeliveryStatusBadge(
                            customer = customer,
                            onClick = onDeliveryClick,
                            testTag = "detail_de_diya_badge_${customer.id}"
                        )
                    }
                }

                Row {
                    if (customer.mobile.isNotBlank()) {
                        IconButton(onClick = onCallClick) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = stringResource(id = R.string.cd_call_customer),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = onEditCustomerClick,
                        modifier = Modifier.testTag("detail_edit_customer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(id = R.string.cd_edit_customer)
                        )
                    }
                    IconButton(
                        onClick = { showDeleteCustomerDialog = true },
                        modifier = Modifier.testTag("detail_delete_customer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(id = R.string.cd_delete_customer),
                            tint = semantic.dueRed
                        )
                    }
                }
            }

            // Summary strip
            val dueColor = when {
                record.isPaid -> semantic.paidGreen
                record.isPartiallyPaid -> semantic.partialAmber
                else -> semantic.dueRed
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DetailAmountItem("Kul Bill", KhataFormatters.formatInr(customer.totalBill), semantic.billIndigo)
                    DetailAmountItem("Kul Jama", KhataFormatters.formatInr(record.totalPaid), semantic.paidGreen)
                    DetailAmountItem(
                        label = "Baki Raqam",
                        value = if (record.isPaid) "₹0 Clear" else KhataFormatters.formatInr(record.remainingDue),
                        color = dueColor
                    )
                }
            }

            // Customer Advance Wallet Strip inside Detail Sheet
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = semantic.customerGoldContainer,
                border = BorderStroke(1.dp, semantic.customerGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Bacha Advance (Wallet)",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.customerGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = KhataFormatters.formatInr(customerAvailableAdvance),
                            style = AmountTextStyle,
                            color = semantic.customerGold
                        )
                    }
                    TextButton(onClick = onAddAdvanceClick) {
                        Text(
                            text = "+ Advance Jodein",
                            color = semantic.customerGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Primary actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAddPaymentClick,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("detail_jama_karein_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Jama Karein")
                }
                OutlinedButton(
                    onClick = onCopyWhatsAppClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_copy_whatsapp_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, semantic.whatsappTeal.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.whatsappTeal)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy")
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = semantic.whatsappTealContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = onShareWhatsAppClick) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(id = R.string.cd_share_reminder),
                            tint = semantic.whatsappTeal
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Payment History Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Jama History (${record.payments.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (record.sortedPayments.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Abhi tak koi payment jama nahi hua hai.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    record.sortedPayments.forEach { payment ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(semantic.paidGreen)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = KhataFormatters.formatInr(payment.amount),
                                            style = AmountTextStyle,
                                            color = semantic.paidGreen
                                        )
                                        Text(
                                            text = buildString {
                                                append(KhataFormatters.formatDate(payment.paymentDateMillis))
                                                if (payment.note.isNotBlank()) {
                                                    append(" • ")
                                                    append(payment.note)
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { paymentToDelete = payment },
                                    modifier = Modifier.testTag("delete_payment_${payment.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete payment entry",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailAmountItem(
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
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = AmountTextStyle,
            color = color
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreSheet(
    totalCustomers: Int,
    totalPayments: Int,
    totalAdvanceEntries: Int,
    pendingImportRecordCount: Int,
    hasPendingImport: Boolean,
    onDismiss: () -> Unit,
    onExportJsonClick: () -> Unit,
    onImportJsonClick: () -> Unit,
    onConfirmImportMerge: () -> Unit,
    onConfirmImportReplace: () -> Unit,
    onCancelPendingImport: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LocalKhataSemanticColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "JSON Backup & Restore",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close backup sheet")
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Phone Local Storage Surakshit Hai",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Abhi save hain: $totalCustomers Entries • $totalPayments Jama • $totalAdvanceEntries Advance Wallet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Data kabhi na khoye iske liye JSON Backup file save karein aur zaroorat padne par Import karein.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (hasPendingImport) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = semantic.customerGoldContainer,
                    border = BorderStroke(1.dp, semantic.customerGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Backup File Taiyar Hai ($pendingImportRecordCount Grahak)",
                            style = MaterialTheme.typography.titleMedium,
                            color = semantic.customerGold
                        )
                        Text(
                            text = "Kya aap in records ko purane data mein jodna chahte hain ya purana data hatakar poora restore karna chahte hain?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = onConfirmImportMerge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("import_merge_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Purane Data Mein Jodein (Merge)")
                        }
                        OutlinedButton(
                            onClick = onConfirmImportReplace,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("import_replace_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, semantic.dueRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.dueRed)
                        ) {
                            Text("Purana Hatakar Restore Karein (Replace)")
                        }
                        TextButton(
                            onClick = onCancelPendingImport,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            } else {
                Button(
                    onClick = onExportJsonClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("export_json_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.action_export_json),
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                OutlinedButton(
                    onClick = onImportJsonClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("import_json_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.action_import_json),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}
