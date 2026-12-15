package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomerEntity
import com.example.ui.theme.AmountTextStyle
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormSheet(
    editingCustomer: CustomerEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        mobile: String,
        workType: String,
        totalBill: Double,
        initialPaid: Double,
        notes: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LocalKhataSemanticColors.current
    val isEditing = editingCustomer != null

    var name by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.name.orEmpty()) }
    var mobile by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.mobile.orEmpty()) }
    var workType by remember(editingCustomer?.id) {
        mutableStateOf(editingCustomer?.workType ?: KhataFormatters.WORK_TYPE_PRESETS.first())
    }
    var totalBillText by remember(editingCustomer?.id) {
        mutableStateOf(
            editingCustomer?.totalBill?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            }.orEmpty()
        )
    }
    var initialPaidText by remember(editingCustomer?.id) { mutableStateOf("") }
    var notes by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.notes.orEmpty()) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var workError by remember { mutableStateOf<String?>(null) }
    var billError by remember { mutableStateOf<String?>(null) }

    val parsedBill = totalBillText.trim().toDoubleOrNull() ?: 0.0
    val parsedInitialPaid = initialPaidText.trim().toDoubleOrNull() ?: 0.0
    val autoBaki = (parsedBill - parsedInitialPaid).coerceAtLeast(0.0)
    val isOverPaid = !isEditing && parsedInitialPaid > parsedBill && parsedBill > 0.0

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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isEditing) "Grahak Details Update Karein" else "Naya Grahak / Kaam Jodein",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = if (isEditing) "Naam, kaam ya kul bill badlein" else "Bill aur aaj jama raqam bharein — Baki apne aap calculate hoga",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_customer_form_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close form"
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = { Text("${stringResource(id = R.string.label_customer_name)} *") },
                placeholder = { Text("Jaise: Rajesh Kumar / Sharma Ji") },
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                isError = nameError != null,
                supportingText = nameError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_name_input")
            )

            OutlinedTextField(
                value = mobile,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
                    mobile = filtered
                },
                label = { Text(stringResource(id = R.string.label_mobile_number)) },
                placeholder = { Text("10 digit mobile number") },
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_mobile_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = workType,
                    onValueChange = {
                        workType = it
                        workError = null
                    },
                    label = { Text("${stringResource(id = R.string.label_work_service)} *") },
                    placeholder = { Text("Wedding Video Editing, Album...") },
                    leadingIcon = { Icon(Icons.Rounded.MovieCreation, contentDescription = null) },
                    isError = workError != null,
                    supportingText = workError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_work_input")
                )

                Text(
                    text = "Quick Select Kaam:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KhataFormatters.WORK_TYPE_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = workType.equals(preset, ignoreCase = true),
                            onClick = {
                                workType = preset
                                workError = null
                            },
                            label = { Text(preset) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = totalBillText,
                    onValueChange = { input ->
                        if (isValidDecimalInput(input)) {
                            totalBillText = input
                            billError = null
                        }
                    },
                    label = { Text("${stringResource(id = R.string.label_kul_bill)} *") },
                    placeholder = { Text("15000") },
                    leadingIcon = { Icon(Icons.Rounded.CurrencyRupee, contentDescription = null) },
                    isError = billError != null,
                    supportingText = billError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("customer_bill_input")
                )

                if (!isEditing) {
                    OutlinedTextField(
                        value = initialPaidText,
                        onValueChange = { input ->
                            if (isValidDecimalInput(input)) {
                                initialPaidText = input
                            }
                        },
                        label = { Text(stringResource(id = R.string.label_aaj_jama)) },
                        placeholder = { Text("0") },
                        leadingIcon = { Icon(Icons.Rounded.CurrencyRupee, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("customer_initial_paid_input")
                    )
                }
            }

            // Auto-calculated Baki Raqam live preview (for new customers)
            if (!isEditing) {
                val bakiColor = when {
                    isOverPaid -> semantic.partialAmber
                    autoBaki <= 0.005 && parsedBill > 0.0 -> semantic.paidGreen
                    parsedInitialPaid > 0.0 -> semantic.partialAmber
                    parsedBill > 0.0 -> semantic.dueRed
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val bakiBg = when {
                    isOverPaid -> semantic.partialAmberContainer
                    autoBaki <= 0.005 && parsedBill > 0.0 -> semantic.paidGreenContainer
                    parsedInitialPaid > 0.0 -> semantic.partialAmberContainer
                    parsedBill > 0.0 -> semantic.dueRedContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bakiBg,
                    border = BorderStroke(1.dp, bakiColor.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auto_baki_preview_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.label_baki_raqam),
                                style = MaterialTheme.typography.labelMedium,
                                color = bakiColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    isOverPaid -> "Jama raqam Kul Bill se zyada hai"
                                    autoBaki <= 0.005 && parsedBill > 0.0 -> "Full Payment Clear!"
                                    else -> "Kul Bill - Aaj Jama"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = bakiColor.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = KhataFormatters.formatInr(autoBaki),
                            style = AmountTextStyle,
                            color = bakiColor
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(id = R.string.label_notes)) },
                placeholder = { Text("Jaise: Shaadi date, Pendrive / Album delivery date") },
                leadingIcon = { Icon(Icons.Rounded.Notes, contentDescription = null) },
                maxLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_notes_input")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val trimmedWork = workType.trim()
                    val billVal = totalBillText.trim().toDoubleOrNull()
                    val paidVal = initialPaidText.trim().toDoubleOrNull() ?: 0.0

                    var valid = true
                    if (trimmedName.isEmpty()) {
                        nameError = "Grahak ka naam likhna zaroori hai"
                        valid = false
                    }
                    if (trimmedWork.isEmpty()) {
                        workError = "Kaam / Service likhein"
                        valid = false
                    }
                    if (billVal == null || billVal <= 0.0) {
                        billError = "Sahi Kul Bill daalein"
                        valid = false
                    }

                    if (valid && billVal != null) {
                        onSave(
                            trimmedName,
                            mobile.trim(),
                            trimmedWork,
                            billVal,
                            paidVal.coerceAtLeast(0.0),
                            notes.trim()
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_customer_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (isEditing) "Changes Save Karein" else "Grahak Khata Save Karein",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

internal fun isValidDecimalInput(input: String): Boolean {
    if (input.isEmpty()) return true
    val dotCount = input.count { it == '.' }
    if (dotCount > 1) return false
    val validChars = input.all { it.isDigit() || it == '.' }
    if (!validChars) return false
    val parts = input.split('.')
    return parts.size == 1 || parts[1].length <= 2
}
