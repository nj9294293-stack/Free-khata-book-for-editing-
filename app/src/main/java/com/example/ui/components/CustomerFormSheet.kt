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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomerEntity
import com.example.ui.CustomerFormPrefill
import com.example.ui.CustomerWalletProfile
import com.example.ui.theme.AmountTextStyle
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormSheet(
    editingCustomer: CustomerEntity?,
    prefill: CustomerFormPrefill?,
    nextSuggestedSerialNo: Int,
    customerWallets: Map<String, CustomerWalletProfile>,
    onDismiss: () -> Unit,
    onSave: (
        serialNo: Int,
        entryDateMillis: Long,
        name: String,
        address: String,
        mobile: String,
        workType: String,
        totalBill: Double,
        initialPaid: Double,
        extraAdvanceDeposit: Double,
        useAvailableAdvance: Boolean,
        isMixingComplete: Boolean,
        mixingCompletedAtMillis: Long?,
        notes: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LocalKhataSemanticColors.current
    val isEditing = editingCustomer != null

    val formKey = remember(editingCustomer?.id, prefill) {
        "${editingCustomer?.id ?: "new"}_${prefill?.name.orEmpty()}_$nextSuggestedSerialNo"
    }

    var serialNoText by remember(formKey) {
        mutableStateOf((editingCustomer?.serialNo ?: nextSuggestedSerialNo).toString())
    }
    var name by remember(formKey) {
        mutableStateOf(editingCustomer?.name ?: prefill?.name.orEmpty())
    }
    var address by remember(formKey) {
        mutableStateOf(editingCustomer?.address ?: prefill?.address.orEmpty())
    }
    var mobile by remember(formKey) {
        mutableStateOf(editingCustomer?.mobile ?: prefill?.mobile.orEmpty())
    }
    var workType by remember(formKey) {
        mutableStateOf(editingCustomer?.workType ?: KhataFormatters.WORK_TYPE_PRESETS.first())
    }
    var totalBillText by remember(formKey) {
        mutableStateOf(
            editingCustomer?.totalBill?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            }.orEmpty()
        )
    }
    var initialPaidText by remember(formKey) { mutableStateOf("") }
    var extraAdvanceText by remember(formKey) { mutableStateOf("") }
    var entryDateMillis by remember(formKey) {
        mutableLongStateOf(editingCustomer?.createdAt ?: System.currentTimeMillis())
    }
    var isMixingComplete by remember(formKey) {
        mutableStateOf(editingCustomer?.isMixingComplete ?: false)
    }
    var mixingCompletedAtMillis by remember(formKey) {
        mutableLongStateOf(editingCustomer?.mixingCompletedAtMillis ?: System.currentTimeMillis())
    }
    var notes by remember(formKey) { mutableStateOf(editingCustomer?.notes.orEmpty()) }

    var showEntryDatePicker by remember { mutableStateOf(false) }
    var showMixingDatePicker by remember { mutableStateOf(false) }

    var serialError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var workError by remember { mutableStateOf<String?>(null) }
    var billError by remember { mutableStateOf<String?>(null) }

    if (showEntryDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = entryDateMillis)
        DatePickerDialog(
            onDismissRequest = { showEntryDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { entryDateMillis = it }
                        showEntryDatePicker = false
                    }
                ) { Text("Chunein") }
            },
            dismissButton = {
                TextButton(onClick = { showEntryDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showMixingDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = mixingCompletedAtMillis)
        DatePickerDialog(
            onDismissRequest = { showMixingDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { mixingCompletedAtMillis = it }
                        showMixingDatePicker = false
                    }
                ) { Text("Chunein") }
            },
            dismissButton = {
                TextButton(onClick = { showMixingDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Live case-insensitive lookup of existing Customer Advance Wallet & Orders
    val normalizedTypedKey = KhataFormatters.normalizeCustomerKey(name)
    val matchedWalletProfile = remember(normalizedTypedKey, customerWallets) {
        if (normalizedTypedKey.isNotEmpty()) customerWallets[normalizedTypedKey] else null
    }
    val availableAdvance = if (!isEditing) matchedWalletProfile?.availableAdvance ?: 0.0 else 0.0

    // Autocomplete suggestions when typing a customer's name
    val matchingCustomerSuggestions = remember(name, customerWallets, isEditing) {
        if (isEditing) {
            emptyList()
        } else {
            val query = name.trim().lowercase()
            customerWallets.values
                .filter { profile ->
                    if (query.isEmpty()) {
                        profile.availableAdvance > 0.005 || profile.ordersCount > 0
                    } else {
                        profile.displayName.lowercase().contains(query) &&
                            profile.customerKey != normalizedTypedKey
                    }
                }
                .sortedWith(
                    compareByDescending<CustomerWalletProfile> { it.availableAdvance }
                        .thenByDescending { it.ordersCount }
                )
                .take(4)
        }
    }

    // Automatic Deduction Math (exact formula requested)
    val parsedBill = totalBillText.trim().toDoubleOrNull() ?: 0.0
    val parsedInitialPaid = initialPaidText.trim().toDoubleOrNull() ?: 0.0
    val parsedExtraAdvance = extraAdvanceText.trim().toDoubleOrNull() ?: 0.0

    val adjustedFromAdvance = minOf(parsedBill, availableAdvance)
    val remainingAdvanceAfter = (availableAdvance - adjustedFromAdvance + parsedExtraAdvance).coerceAtLeast(0.0)
    val netBaki = (parsedBill - adjustedFromAdvance - parsedInitialPaid).coerceAtLeast(0.0)
    val isOverPaid = !isEditing && (adjustedFromAdvance + parsedInitialPaid) > parsedBill + 0.005 && parsedBill > 0.0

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isEditing -> "Entry Update Karein"
                            prefill != null -> "${prefill.name} — Naya Kaam"
                            else -> "Naya Grahak / Mixing Entry"
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = if (isEditing) {
                            "Serial No., details, mixing ya bill badlein"
                        } else {
                            "Auto Serial No. #$nextSuggestedSerialNo (ya apna book no. daalein)"
                        },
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

            // Serial No. + Customer Name Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = serialNoText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }.take(7)
                        serialNoText = digits
                        serialError = null
                    },
                    label = { Text("S. No. *") },
                    placeholder = { Text(nextSuggestedSerialNo.toString()) },
                    leadingIcon = { Icon(Icons.Rounded.Tag, contentDescription = null) },
                    isError = serialError != null,
                    supportingText = serialError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.4f)
                        .testTag("customer_serial_input")
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = { Text("${stringResource(id = R.string.label_customer_name)} *") },
                    placeholder = { Text("Rahul Verma") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    isError = nameError != null,
                    supportingText = nameError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.6f)
                        .testTag("customer_name_input")
                )
            }

            // Custom / Backdated Entry Date Selector ("Kaam / Entry Ki Tareekh")
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showEntryDatePicker = true }
                    .testTag("entry_date_selector")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(id = R.string.label_entry_date),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = KhataFormatters.formatDate(entryDateMillis),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Purane record ke liye koi bhi pichhli tareekh chunein",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Badlein",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Quick Autocomplete Existing Customer Chips (fills Name, Address, Mobile + triggers Wallet lookup!)
            if (matchingCustomerSuggestions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    matchingCustomerSuggestions.forEach { profile ->
                        AssistChip(
                            onClick = {
                                name = profile.displayName
                                if (address.isBlank() && profile.address.isNotBlank()) {
                                    address = profile.address
                                }
                                if (mobile.isBlank() && profile.mobile.isNotBlank()) {
                                    mobile = profile.mobile
                                }
                                nameError = null
                            },
                            label = {
                                Text(
                                    text = if (profile.availableAdvance > 0.005) {
                                        "${profile.displayName} • Adv ${KhataFormatters.formatInr(profile.availableAdvance)}"
                                    } else {
                                        "${profile.displayName} (${profile.ordersCount})"
                                    }
                                )
                            }
                        )
                    }
                }
            }

            // LIVE CUSTOMER ADVANCE WALLET BANNER when typing / selecting a matching customer
            if (!isEditing && matchedWalletProfile != null) {
                val hasAdvance = matchedWalletProfile.availableAdvance > 0.005
                val bannerColor = if (hasAdvance) semantic.customerGold else semantic.billIndigo
                val bannerBg = if (hasAdvance) semantic.customerGoldContainer else semantic.billIndigoContainer
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bannerBg,
                    border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_customer_advance_banner")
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
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = bannerColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Pehle se Jama Advance: ${KhataFormatters.formatInr(matchedWalletProfile.availableAdvance)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = bannerColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${matchedWalletProfile.ordersCount} Orders / Mixings recorded (${matchedWalletProfile.mixingCompleteCount} Mixing Complete)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Address (Pata) & Mobile Number
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(stringResource(id = R.string.label_address)) },
                placeholder = { Text("Gaon / Mohalla / Shahar ka pata") },
                leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_address_input")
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

            // Work / Editing Vivaran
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

            // Kul Bill & Aaj Jama Raqam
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

            // Optional Extra Advance Deposit to Customer Wallet (during entry)
            if (!isEditing) {
                OutlinedTextField(
                    value = extraAdvanceText,
                    onValueChange = { input ->
                        if (isValidDecimalInput(input)) {
                            extraAdvanceText = input
                        }
                    },
                    label = { Text(stringResource(id = R.string.label_extra_advance)) },
                    placeholder = { Text("Optional: Aage ke kaam ke liye advance") },
                    leadingIcon = { Icon(Icons.Rounded.Savings, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_extra_advance_input")
                )
            }

            // Live Auto-Deduction & Baki Raqam Preview Card (for new entries)
            if (!isEditing) {
                val showAdvanceBreakdown = availableAdvance > 0.005 || parsedExtraAdvance > 0.005
                val bakiColor = when {
                    isOverPaid -> semantic.partialAmber
                    netBaki <= 0.005 && parsedBill > 0.0 -> semantic.paidGreen
                    (adjustedFromAdvance + parsedInitialPaid) > 0.005 -> semantic.partialAmber
                    parsedBill > 0.0 -> semantic.dueRed
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val bakiBg = when {
                    isOverPaid -> semantic.partialAmberContainer
                    netBaki <= 0.005 && parsedBill > 0.0 -> semantic.paidGreenContainer
                    (adjustedFromAdvance + parsedInitialPaid) > 0.005 -> semantic.partialAmberContainer
                    parsedBill > 0.0 -> semantic.dueRedContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bakiBg,
                    border = BorderStroke(1.dp, bakiColor.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auto_baki_preview_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showAdvanceBreakdown) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Advance se Kata:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = semantic.whatsappTeal,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = KhataFormatters.formatInr(adjustedFromAdvance),
                                    style = AmountTextStyle.copy(fontSize = 14.sp),
                                    color = semantic.whatsappTeal
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Bacha Advance:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = semantic.customerGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = KhataFormatters.formatInr(remainingAdvanceAfter),
                                    style = AmountTextStyle.copy(fontSize = 14.sp),
                                    color = semantic.customerGold
                                )
                            }
                            HorizontalDivider(color = bakiColor.copy(alpha = 0.2f))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                        isOverPaid -> "Jama + Advance, Kul Bill se zyada hai"
                                        netBaki <= 0.005 && parsedBill > 0.0 -> "Full Payment Clear!"
                                        showAdvanceBreakdown -> "Kul Bill - Advance Kata - Aaj Jama"
                                        else -> "Kul Bill - Aaj Jama"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bakiColor.copy(alpha = 0.85f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = KhataFormatters.formatInr(netBaki),
                                style = AmountTextStyle,
                                color = bakiColor
                            )
                        }
                    }
                }
            }

            // Mixing Complete Checkbox + Inline Editable Mixing Date
            val mixingBg = if (isMixingComplete) semantic.whatsappTealContainer else MaterialTheme.colorScheme.surfaceContainerLow
            val mixingBorder = if (isMixingComplete) semantic.whatsappTeal.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = mixingBg,
                border = BorderStroke(1.dp, mixingBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("mixing_complete_checkbox_row")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isMixingComplete = !isMixingComplete }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isMixingComplete,
                            onCheckedChange = { isMixingComplete = it },
                            modifier = Modifier.testTag("mixing_complete_checkbox")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.label_mixing_complete),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isMixingComplete) semantic.whatsappTeal else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isMixingComplete) {
                                    "Editing / Mixing poora ho chuka hai"
                                } else {
                                    "Tick karein agar video/photo mixing complete ho gaya ho"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isMixingComplete) {
                        HorizontalDivider(color = semantic.whatsappTeal.copy(alpha = 0.25f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMixingDatePicker = true }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("form_mixing_date_selector"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = semantic.whatsappTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = stringResource(id = R.string.label_mixing_date),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = KhataFormatters.formatDate(mixingCompletedAtMillis),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = semantic.whatsappTeal
                                    )
                                }
                            }
                            Text(
                                text = "Date Badlein",
                                style = MaterialTheme.typography.labelMedium,
                                color = semantic.whatsappTeal,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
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
                    val parsedSerial = serialNoText.trim().toIntOrNull()
                    val trimmedName = name.trim()
                    val trimmedWork = workType.trim()
                    val billVal = totalBillText.trim().toDoubleOrNull()
                    val paidVal = initialPaidText.trim().toDoubleOrNull() ?: 0.0
                    val extraAdvVal = extraAdvanceText.trim().toDoubleOrNull() ?: 0.0

                    var valid = true
                    if (parsedSerial == null || parsedSerial <= 0) {
                        serialError = "Sahi No. daalein"
                        valid = false
                    }
                    if (trimmedName.isEmpty()) {
                        nameError = "Grahak ka naam likhna zaroori hai"
                        valid = false
                    }
                    if (trimmedWork.isEmpty()) {
                        workError = "Kaam / Editing Vivaran likhein"
                        valid = false
                    }
                    if (billVal == null || billVal <= 0.0) {
                        billError = "Sahi Kul Bill daalein"
                        valid = false
                    }

                    if (valid && parsedSerial != null && billVal != null) {
                        onSave(
                            parsedSerial,
                            entryDateMillis,
                            trimmedName,
                            address.trim(),
                            mobile.trim(),
                            trimmedWork,
                            billVal,
                            paidVal.coerceAtLeast(0.0),
                            extraAdvVal.coerceAtLeast(0.0),
                            availableAdvance > 0.005,
                            isMixingComplete,
                            if (isMixingComplete) mixingCompletedAtMillis else null,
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
                    text = if (isEditing) "Changes Save Karein" else "Khata Entry Save Karein",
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
