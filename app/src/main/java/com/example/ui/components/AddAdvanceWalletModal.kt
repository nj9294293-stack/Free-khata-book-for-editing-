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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AdvanceTxType
import com.example.ui.CustomerWalletProfile
import com.example.ui.theme.AmountTextStyle
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters

private val ADVANCE_AMOUNT_PRESETS = listOf(2000, 5000, 10000, 15000)
private val ADVANCE_NOTE_PRESETS = listOf(
    "2-3 Mixings Advance",
    "Booking Advance",
    "UPI / PhonePe",
    "Cash"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAdvanceWalletModal(
    initialCustomerName: String,
    customerWallets: Map<String, CustomerWalletProfile>,
    onDismiss: () -> Unit,
    onConfirmDeposit: (customerName: String, amount: Double, note: String, dateMillis: Long) -> Unit,
    onDeleteAdvanceTx: (Long) -> Unit
) {
    val semantic = LocalKhataSemanticColors.current

    var customerName by remember(initialCustomerName) { mutableStateOf(initialCustomerName) }
    var amountText by remember(initialCustomerName) { mutableStateOf("") }
    var noteText by remember(initialCustomerName) { mutableStateOf("2-3 Mixings Advance") }
    var selectedDateMillis by remember(initialCustomerName) { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val normalizedKey = KhataFormatters.normalizeCustomerKey(customerName)
    val matchedProfile = customerWallets[normalizedKey]
    val existingAdvance = matchedProfile?.availableAdvance ?: 0.0
    val enteredAmount = amountText.trim().toDoubleOrNull() ?: 0.0
    val newTotalAdvance = existingAdvance + enteredAmount

    val suggestedCustomers = remember(customerName, customerWallets) {
        val q = customerName.trim().lowercase()
        customerWallets.values
            .filter { q.isEmpty() || it.displayName.lowercase().contains(q) }
            .sortedByDescending { it.availableAdvance }
            .take(5)
    }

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
                                .background(semantic.customerGoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = semantic.customerGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Advance Jodein (Wallet)",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Grahak ka advance jama karein — naye bill se apne aap katega",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_advance_modal_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close modal")
                    }
                }

                // Customer Name Field
                OutlinedTextField(
                    value = customerName,
                    onValueChange = {
                        customerName = it
                        nameError = null
                    },
                    label = { Text("Grahak ka Naam *") },
                    placeholder = { Text("Rahul Verma") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    isError = nameError != null,
                    supportingText = nameError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("advance_customer_name_input")
                )

                // Quick pick existing customers when modal opened without a locked name
                if (initialCustomerName.isBlank() && suggestedCustomers.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestedCustomers.forEach { profile ->
                            AssistChip(
                                onClick = {
                                    customerName = profile.displayName
                                    nameError = null
                                },
                                label = {
                                    Text(
                                        text = if (profile.availableAdvance > 0.005) {
                                            "${profile.displayName} (${KhataFormatters.formatInr(profile.availableAdvance)})"
                                        } else {
                                            profile.displayName
                                        },
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }

                // Existing Advance Status Banner
                if (matchedProfile != null) {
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pehle se Jama Advance",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = semantic.customerGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${matchedProfile.ordersCount} Orders / Mixings recorded",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = KhataFormatters.formatInr(existingAdvance),
                                style = AmountTextStyle,
                                color = semantic.customerGold
                            )
                        }
                    }
                }

                // Advance Amount Input + Quick Presets
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (isValidDecimalInput(input)) {
                            amountText = input
                            amountError = null
                        }
                    },
                    label = { Text("Advance Raqam (₹) *") },
                    placeholder = { Text("Jaise: 10000") },
                    leadingIcon = { Icon(Icons.Rounded.CurrencyRupee, contentDescription = null) },
                    isError = amountError != null,
                    supportingText = amountError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("advance_amount_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ADVANCE_AMOUNT_PRESETS.forEach { preset ->
                        AssistChip(
                            onClick = {
                                amountText = preset.toString()
                                amountError = null
                            },
                            label = { Text(KhataFormatters.formatInr(preset.toDouble())) }
                        )
                    }
                }

                // Date Selector
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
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
                                    text = "Tarikh (Date)",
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

                // Note Field + Quick Presets
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note / Mode (Optional)") },
                    leadingIcon = { Icon(Icons.Rounded.Notes, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("advance_note_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ADVANCE_NOTE_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = noteText.equals(preset, ignoreCase = true),
                            onClick = { noteText = preset },
                            label = { Text(preset) }
                        )
                    }
                }

                // Live Preview of New Wallet Balance
                if (enteredAmount > 0.0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = semantic.paidGreenContainer,
                        border = BorderStroke(1.dp, semantic.paidGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Naya Bacha Advance (Wallet):",
                                style = MaterialTheme.typography.labelMedium,
                                color = semantic.paidGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = KhataFormatters.formatInr(newTotalAdvance),
                                style = AmountTextStyle,
                                color = semantic.paidGreen
                            )
                        }
                    }
                }

                // Action Buttons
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
                            val cleanName = customerName.trim()
                            val parsed = amountText.trim().toDoubleOrNull()
                            var valid = true
                            if (cleanName.isEmpty()) {
                                nameError = "Grahak ka naam likhein"
                                valid = false
                            }
                            if (parsed == null || parsed <= 0.0) {
                                amountError = "Sahi advance raqam daalein"
                                valid = false
                            }
                            if (valid && parsed != null) {
                                onConfirmDeposit(
                                    cleanName,
                                    parsed,
                                    noteText.trim().ifEmpty { "Advance Jama" },
                                    selectedDateMillis
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("confirm_advance_deposit_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Advance Jama Karein")
                    }
                }

                // Recent Advance Wallet History for Matched Customer
                if (matchedProfile != null && matchedProfile.advanceHistory.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Advance Wallet History (${matchedProfile.advanceHistory.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        matchedProfile.advanceHistory.take(6).forEach { tx ->
                            val isDeposit = tx.type == AdvanceTxType.DEPOSIT
                            val txColor = if (isDeposit) semantic.paidGreen else semantic.dueRed
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = (if (isDeposit) "+" else "-") + KhataFormatters.formatInr(tx.amount),
                                            style = AmountTextStyle.copy(fontSize = 14.sp),
                                            color = txColor
                                        )
                                        Text(
                                            text = "${KhataFormatters.formatDate(tx.transactionDateMillis)} • ${tx.note}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteAdvanceTx(tx.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete advance entry",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(17.dp)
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
}
