package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CustomerEntity
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryHandoverModal(
    customer: CustomerEntity,
    onDismiss: () -> Unit,
    onMarkDelivered: (deliveredAtMillis: Long, deliveryMedium: String) -> Unit,
    onMarkUndelivered: () -> Unit
) {
    val semantic = LocalKhataSemanticColors.current

    var deliveryMedium by remember(customer.id, customer.deliveryMedium) {
        mutableStateOf(customer.deliveryMedium)
    }
    var selectedDateMillis by remember(customer.id, customer.deliveredAtMillis) {
        mutableLongStateOf(customer.deliveredAtMillis ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                        showDatePicker = false
                    }
                ) { Text("Chunein") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (customer.isDelivered) semantic.paidGreenContainer else semantic.billIndigoContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (customer.isDelivered) Icons.Rounded.CheckCircle else Icons.Rounded.Usb,
                                contentDescription = null,
                                tint = if (customer.isDelivered) semantic.paidGreen else semantic.billIndigo,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (customer.isDelivered) "Delivery Jankari (✓ De Diya)" else "Kaam Handover (De Diya)",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "#${customer.serialNo} • ${customer.name} • ${customer.workType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_delivery_modal_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close delivery modal")
                    }
                }

                if (customer.isDelivered) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = semantic.paidGreenContainer,
                        border = BorderStroke(1.dp, semantic.paidGreen.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "✓ Ye kaam customer ko De Diya gaya hai",
                                style = MaterialTheme.typography.titleSmall,
                                color = semantic.paidGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = KhataFormatters.buildDeliverySummaryText(
                                    isDelivered = true,
                                    deliveryMedium = customer.deliveryMedium,
                                    deliveredAtMillis = customer.deliveredAtMillis
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Delivery Medium Selection Chips (Optional)
                Text(
                    text = "Kis Medium se Diya (Optional — Pendrive / Hard Disk):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KhataFormatters.DELIVERY_MEDIUM_PRESETS.forEach { preset ->
                        val isSelected = deliveryMedium.equals(preset, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { deliveryMedium = if (isSelected) "" else preset },
                            label = { Text(preset) },
                            modifier = Modifier.testTag("delivery_medium_chip_${preset.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                OutlinedTextField(
                    value = deliveryMedium,
                    onValueChange = { deliveryMedium = it },
                    label = { Text("Medium / Note (Optional)") },
                    placeholder = { Text("Jaise: Pendrive, Hard Disk, 64GB Drive...") },
                    leadingIcon = { Icon(Icons.Rounded.Usb, contentDescription = null) },
                    trailingIcon = {
                        if (deliveryMedium.isNotEmpty()) {
                            IconButton(onClick = { deliveryMedium = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear delivery medium")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delivery_medium_input")
                )

                // Delivery Date Selector
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .testTag("delivery_date_selector")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "De Diya Ki Tareekh (Delivery Date)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = KhataFormatters.formatDate(selectedDateMillis),
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                        Text(
                            text = "Badlein",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Confirm / Update Button
                Button(
                    onClick = { onMarkDelivered(selectedDateMillis, deliveryMedium.trim()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_delivery_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.paidGreen,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (customer.isDelivered) "Delivery Details Update Karein" else "✓ De Diya Mark Karein",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                // Undo Delivery button (if already marked delivered)
                if (customer.isDelivered) {
                    OutlinedButton(
                        onClick = onMarkUndelivered,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("undo_delivery_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, semantic.dueRed.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.dueRed)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Wapas Pending Karein (Baki Deni Hai)")
                    }
                }
            }
        }
    }
}
