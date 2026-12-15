package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CustomerWithPayments
import com.example.ui.theme.AmountTextStyle
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPaymentModal(
    record: CustomerWithPayments,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, note: String, paymentDateMillis: Long) -> Unit
) {
    val semantic = LocalKhataSemanticColors.current
    val customer = record.customer

    var amountText by remember(customer.id) { mutableStateOf("") }
    var noteText by remember(customer.id) { mutableStateOf("") }
    var selectedDateMillis by remember(customer.id) { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val enteredAmount = amountText.trim().toDoubleOrNull() ?: 0.0
    val projectedPaid = record.totalPaid + enteredAmount
    val projectedDue = (customer.totalBill - projectedPaid).coerceAtLeast(0.0)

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
                ) {
                    Text("Chunein")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Payment Jama Karein",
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
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_payment_modal_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close modal")
                    }
                }

                // Current Balance Summary Strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MiniBalanceColumn(
                            label = "Kul Bill",
                            value = KhataFormatters.formatInr(customer.totalBill),
                            color = semantic.billIndigo
                        )
                        MiniBalanceColumn(
                            label = "Ab Tak Jama",
                            value = KhataFormatters.formatInr(record.totalPaid),
                            color = semantic.paidGreen
                        )
                        MiniBalanceColumn(
                            label = "Abhi Baki",
                            value = KhataFormatters.formatInr(record.remainingDue),
                            color = if (record.isPaid) semantic.paidGreen else semantic.dueRed
                        )
                    }
                }

                // Quick Fill Amount Chips if there is pending due
                if (record.remainingDue > 0.005) {
                    val halfDue = (record.remainingDue / 2.0).roundToInt().toDouble()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = {
                                amountText = formatRawAmount(record.remainingDue)
                                amountError = null
                            },
                            label = { Text("Pura Baki (${KhataFormatters.formatInr(record.remainingDue)})") },
                            modifier = Modifier.testTag("quick_fill_full_due_chip")
                        )
                        if (halfDue >= 1.0 && halfDue < record.remainingDue) {
                            AssistChip(
                                onClick = {
                                    amountText = formatRawAmount(halfDue)
                                    amountError = null
                                },
                                label = { Text("50% (${KhataFormatters.formatInr(halfDue)})") },
                                modifier = Modifier.testTag("quick_fill_half_due_chip")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (isValidDecimalInput(input)) {
                            amountText = input
                            amountError = null
                        }
                    },
                    label = { Text("${stringResource(id = R.string.label_payment_amount)} *") },
                    placeholder = { Text("Jama hone wali raqam daalein") },
                    leadingIcon = { Icon(Icons.Rounded.CurrencyRupee, contentDescription = null) },
                    isError = amountError != null,
                    supportingText = amountError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_amount_input")
                )

                // Date Selector Row
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .testTag("payment_date_selector")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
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
                                    text = stringResource(id = R.string.label_payment_date),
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

                // Payment Note & Quick Mode Chips
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(stringResource(id = R.string.label_payment_note)) },
                    placeholder = { Text("Optional: Cash, UPI, PhonePe...") },
                    leadingIcon = { Icon(Icons.Rounded.Notes, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_note_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KhataFormatters.PAYMENT_MODE_PRESETS.forEach { mode ->
                        FilterChip(
                            selected = noteText.equals(mode, ignoreCase = true),
                            onClick = { noteText = mode },
                            label = { Text(mode) }
                        )
                    }
                }

                // Live Preview after this payment
                if (enteredAmount > 0.0) {
                    val previewColor = if (projectedDue <= 0.005) semantic.paidGreen else semantic.partialAmber
                    val previewBg = if (projectedDue <= 0.005) semantic.paidGreenContainer else semantic.partialAmberContainer
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = previewBg,
                        border = BorderStroke(1.dp, previewColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (projectedDue <= 0.005) "Is jama ke baad:" else "Naya Baki Raqam:",
                                style = MaterialTheme.typography.labelMedium,
                                color = previewColor,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (projectedDue <= 0.005) "₹0 (Clear / Paid)" else KhataFormatters.formatInr(projectedDue),
                                style = AmountTextStyle,
                                color = previewColor
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val parsed = amountText.trim().toDoubleOrNull()
                            if (parsed == null || parsed <= 0.0) {
                                amountError = "Sahi jama raqam daalein"
                            } else {
                                onConfirmPayment(
                                    parsed,
                                    noteText.trim().ifEmpty { "Installment Jama" },
                                    selectedDateMillis
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("confirm_payment_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Jama Karein")
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniBalanceColumn(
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
            style = AmountTextStyle.copy(fontSize = MaterialTheme.typography.titleSmall.fontSize),
            color = color
        )
    }
}

private fun formatRawAmount(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(java.util.Locale.US, "%.2f", value)
    }
}
