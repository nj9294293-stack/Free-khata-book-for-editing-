package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CustomerWithPayments
import com.example.ui.components.AddAdvanceWalletModal
import com.example.ui.components.AddPaymentModal
import com.example.ui.components.BackupRestoreSheet
import com.example.ui.components.CustomerDetailSheet
import com.example.ui.components.CustomerFolderCard
import com.example.ui.components.CustomerFormSheet
import com.example.ui.components.CustomerLedgerCard
import com.example.ui.components.CustomerLedgerTableHeader
import com.example.ui.components.CustomerLedgerTableRow
import com.example.ui.components.DeliveryHandoverModal
import com.example.ui.components.EmptyKhataIllustrationCard
import com.example.ui.components.EmptySearchResultsCard
import com.example.ui.components.LedgerSearchAndFilterBar
import com.example.ui.components.MixingStatusModal
import com.example.ui.components.StudioBannerHeader
import com.example.ui.components.SummaryKpiSection
import com.example.util.KhataFormatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StudioKhataScreen(
    viewModel: StudioKhataViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Zero-permission SAF Export JSON launcher
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.buildExportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                            stream.flush()
                        } ?: error("File khol nahi paaye")
                    }
                }.fold(
                    onSuccess = {
                        viewModel.closeBackupSheet()
                        viewModel.onBackupExportedSuccess()
                    },
                    onFailure = { err ->
                        viewModel.onBackupExportFailed(err.message ?: "Error")
                    }
                )
            }
        }
    }

    // Zero-permission SAF Import JSON launcher
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        } ?: error("File padh nahi paaye")
                    }
                }.fold(
                    onSuccess = { rawJson ->
                        viewModel.stageImportJson(rawJson)
                    },
                    onFailure = { err ->
                        viewModel.emitMessage("File open nahi ho saki: ${err.message ?: "Error"}")
                    }
                )
            }
        }
    }

    val copyWhatsAppReminder: (CustomerWithPayments) -> Unit = { record ->
        val message = KhataFormatters.buildWhatsAppReminderMessage(record)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Studio Khata Hisab", message))
        viewModel.emitMessage("#${record.customer.serialNo} (${record.customer.name}) ka Hisab copy ho gaya!")
    }

    val shareWhatsAppReminder: (CustomerWithPayments) -> Unit = { record ->
        val message = KhataFormatters.buildWhatsAppReminderMessage(record)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(sendIntent, "Hisab / Reminder Share Karein")
        runCatching { context.startActivity(chooser) }
            .onFailure { viewModel.emitMessage("Share app nahi mila — message copy kar lein.") }
    }

    val dialCustomer: (String) -> Unit = { phone ->
        val cleaned = phone.trim()
        if (cleaned.isNotEmpty()) {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
            runCatching { context.startActivity(dialIntent) }
                .onFailure { viewModel.emitMessage("Dialer open nahi ho saka.") }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openAddCustomerForm() },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = stringResource(id = R.string.action_add_customer),
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_customer_fab")
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            val useTableLayout = maxWidth >= 720.dp
            val isSearching = uiState.searchQuery.isNotBlank()
            val hasNoDataAtAll = uiState.allCustomers.isEmpty() && uiState.customerWallets.isEmpty()
            val hasNoMatchingViewItems = if (uiState.viewMode == LedgerViewMode.CUSTOMER_FOLDERS) {
                uiState.filteredFolders.isEmpty()
            } else {
                uiState.filteredCustomers.isEmpty()
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header_banner") {
                    StudioBannerHeader(
                        onBackupClick = { viewModel.openBackupSheet() }
                    )
                }

                item(key = "kpi_summary") {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        SummaryKpiSection(
                            summary = uiState.summary,
                            onAddAdvanceClick = { viewModel.openAdvanceModal() },
                            modifier = Modifier
                                .widthIn(max = 1080.dp)
                                .padding(horizontal = 16.dp)
                        )
                    }
                }

                item(key = "search_filter_bar") {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        LedgerSearchAndFilterBar(
                            viewMode = uiState.viewMode,
                            searchQuery = uiState.searchQuery,
                            activeFilter = uiState.activeFilter,
                            sortOption = uiState.sortOption,
                            summary = uiState.summary,
                            onViewModeSelected = viewModel::onViewModeSelected,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onFilterSelected = viewModel::onFilterSelected,
                            onSortSelected = viewModel::onSortSelected,
                            modifier = Modifier
                                .widthIn(max = 1080.dp)
                                .padding(horizontal = 16.dp)
                        )
                    }
                }

                when {
                    uiState.isLoading -> {
                        item(key = "loading_state") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    hasNoDataAtAll -> {
                        item(key = "empty_khata_state") {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                EmptyKhataIllustrationCard(
                                    onAddFirstCustomer = { viewModel.openAddCustomerForm() },
                                    modifier = Modifier
                                        .widthIn(max = 600.dp)
                                        .padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }

                    hasNoMatchingViewItems -> {
                        item(key = "empty_search_state") {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                EmptySearchResultsCard(
                                    onResetFilters = {
                                        viewModel.onSearchQueryChange("")
                                        viewModel.onFilterSelected(LedgerFilter.ALL)
                                    },
                                    modifier = Modifier
                                        .widthIn(max = 600.dp)
                                        .padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }

                    uiState.viewMode == LedgerViewMode.CUSTOMER_FOLDERS -> {
                        items(
                            items = uiState.filteredFolders,
                            key = { "folder_${it.folderKey}" }
                        ) { folder ->
                            // Auto-expand matching customer folders whenever searching
                            val isExpanded = isSearching || folder.folderKey in uiState.expandedFolderKeys
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CustomerFolderCard(
                                    folder = folder,
                                    isExpanded = isExpanded,
                                    onToggleExpand = { viewModel.toggleFolderExpanded(folder.folderKey) },
                                    onAddNewWorkForCustomer = {
                                        viewModel.openAddCustomerForm(
                                            prefill = CustomerFormPrefill(
                                                name = folder.displayName,
                                                address = folder.address,
                                                mobile = folder.mobile
                                            )
                                        )
                                    },
                                    onAddAdvanceForCustomer = {
                                        viewModel.openAdvanceModal(prefillCustomerName = folder.displayName)
                                    },
                                    onEntryDetailClick = { entry -> viewModel.openCustomerDetail(entry.customer.id) },
                                    onToggleMixingClick = { customer -> viewModel.openMixingModal(customer.id) },
                                    onDeliveryClick = { customer -> viewModel.openDeliveryModal(customer.id) },
                                    onJamaClick = { entry -> viewModel.openPaymentModal(entry.customer.id) },
                                    onHisabCopyClick = { entry -> copyWhatsAppReminder(entry) },
                                    onDeleteEntryConfirm = { customer -> viewModel.deleteCustomer(customer) },
                                    onCallClick = { phone -> dialCustomer(phone) },
                                    modifier = Modifier
                                        .widthIn(max = 780.dp)
                                        .padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }

                    useTableLayout -> {
                        item(key = "table_header") {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CustomerLedgerTableHeader(
                                    modifier = Modifier
                                        .widthIn(max = 1080.dp)
                                        .padding(horizontal = 16.dp)
                                )
                            }
                        }

                        items(
                            items = uiState.filteredCustomers,
                            key = { it.customer.id }
                        ) { record ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .widthIn(max = 1080.dp)
                                        .padding(horizontal = 16.dp)
                                ) {
                                    CustomerLedgerTableRow(
                                        record = record,
                                        onRowClick = { viewModel.openCustomerDetail(record.customer.id) },
                                        onToggleMixingClick = { viewModel.openMixingModal(record.customer.id) },
                                        onDeliveryClick = { viewModel.openDeliveryModal(record.customer.id) },
                                        onJamaKareinClick = { viewModel.openPaymentModal(record.customer.id) },
                                        onCopyWhatsAppClick = { copyWhatsAppReminder(record) },
                                        onShareWhatsAppClick = { shareWhatsAppReminder(record) }
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        items(
                            items = uiState.filteredCustomers,
                            key = { it.customer.id }
                        ) { record ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CustomerLedgerCard(
                                    record = record,
                                    onCardClick = { viewModel.openCustomerDetail(record.customer.id) },
                                    onToggleMixingClick = { viewModel.openMixingModal(record.customer.id) },
                                    onDeliveryClick = { viewModel.openDeliveryModal(record.customer.id) },
                                    onJamaKareinClick = { viewModel.openPaymentModal(record.customer.id) },
                                    onCopyWhatsAppClick = { copyWhatsAppReminder(record) },
                                    onShareWhatsAppClick = { shareWhatsAppReminder(record) },
                                    onCallClick = { dialCustomer(record.customer.mobile) },
                                    modifier = Modifier
                                        .widthIn(max = 640.dp)
                                        .padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    // Add / Edit Customer Form Bottom Sheet (with live Advance Wallet lookup & auto-deduction)
    if (uiState.isCustomerFormOpen) {
        CustomerFormSheet(
            editingCustomer = uiState.editingCustomer,
            prefill = uiState.formPrefill,
            nextSuggestedSerialNo = uiState.nextSuggestedSerialNo,
            customerWallets = uiState.customerWallets,
            onDismiss = { viewModel.closeCustomerForm() },
            onSave = { serialNo, entryDateMillis, name, address, mobile, workType, totalBill, initialPaid, extraAdvanceDeposit, useAvailableAdvance, isMixingComplete, mixingCompletedAtMillis, notes ->
                viewModel.saveCustomer(
                    serialNo = serialNo,
                    entryDateMillis = entryDateMillis,
                    name = name,
                    address = address,
                    mobile = mobile,
                    workType = workType,
                    totalBill = totalBill,
                    initialPaid = initialPaid,
                    extraAdvanceDeposit = extraAdvanceDeposit,
                    useAvailableAdvance = useAvailableAdvance,
                    isMixingComplete = isMixingComplete,
                    mixingCompletedAtMillis = mixingCompletedAtMillis,
                    notes = notes
                )
            }
        )
    }

    // Dedicated "Advance Jodein" Customer Advance Wallet Modal
    if (uiState.isAdvanceModalOpen) {
        AddAdvanceWalletModal(
            initialCustomerName = uiState.advanceModalCustomerName,
            customerWallets = uiState.customerWallets,
            onDismiss = { viewModel.closeAdvanceModal() },
            onConfirmDeposit = { customerName, amount, note, dateMillis ->
                viewModel.recordAdvanceDeposit(
                    customerName = customerName,
                    amount = amount,
                    note = note,
                    dateMillis = dateMillis
                )
            },
            onDeleteAdvanceTx = { txId -> viewModel.deleteAdvanceTransaction(txId) }
        )
    }

    // Add Payment / Installment Modal ("Jama Karein")
    uiState.paymentModalCustomer?.let { record ->
        AddPaymentModal(
            record = record,
            onDismiss = { viewModel.closePaymentModal() },
            onConfirmPayment = { amount, note, dateMillis ->
                viewModel.recordPayment(
                    customerId = record.customer.id,
                    customerName = record.customer.name,
                    amount = amount,
                    note = note,
                    paymentDateMillis = dateMillis
                )
            }
        )
    }

    // Customer Detail & Payment History Sheet
    uiState.detailCustomer?.let { record ->
        val walletKey = KhataFormatters.normalizeCustomerKey(record.customer.name)
        val availableAdvance = uiState.customerWallets[walletKey]?.availableAdvance ?: 0.0
        CustomerDetailSheet(
            record = record,
            customerAvailableAdvance = availableAdvance,
            onDismiss = { viewModel.closeCustomerDetail() },
            onToggleMixingClick = { viewModel.openMixingModal(record.customer.id) },
            onDeliveryClick = { viewModel.openDeliveryModal(record.customer.id) },
            onAddAdvanceClick = {
                viewModel.closeCustomerDetail()
                viewModel.openAdvanceModal(prefillCustomerName = record.customer.name)
            },
            onAddPaymentClick = { viewModel.openPaymentModal(record.customer.id) },
            onEditCustomerClick = { viewModel.openEditCustomerForm(record.customer) },
            onDeleteCustomerConfirm = { viewModel.deleteCustomer(record.customer) },
            onDeletePayment = { payment -> viewModel.deletePayment(payment.id) },
            onCopyWhatsAppClick = { copyWhatsAppReminder(record) },
            onShareWhatsAppClick = { shareWhatsAppReminder(record) },
            onCallClick = { dialCustomer(record.customer.mobile) }
        )
    }

    // Mixing Complete Status & Date Modal
    uiState.mixingModalCustomer?.let { record ->
        MixingStatusModal(
            customer = record.customer,
            onDismiss = { viewModel.closeMixingModal() },
            onMarkComplete = { completedDateMillis ->
                viewModel.saveMixingStatus(
                    customer = record.customer,
                    isComplete = true,
                    completedAtMillis = completedDateMillis
                )
            },
            onMarkPending = {
                viewModel.saveMixingStatus(
                    customer = record.customer,
                    isComplete = false,
                    completedAtMillis = null
                )
            }
        )
    }

    // Work Handover / Delivery ("De Diya") Modal
    uiState.deliveryModalCustomer?.let { record ->
        DeliveryHandoverModal(
            customer = record.customer,
            onDismiss = { viewModel.closeDeliveryModal() },
            onMarkDelivered = { dateMillis, medium ->
                viewModel.saveDeliveryStatus(
                    customer = record.customer,
                    isDelivered = true,
                    deliveredAtMillis = dateMillis,
                    deliveryMedium = medium
                )
            },
            onMarkUndelivered = {
                viewModel.saveDeliveryStatus(
                    customer = record.customer,
                    isDelivered = false,
                    deliveredAtMillis = null,
                    deliveryMedium = ""
                )
            }
        )
    }

    // JSON Backup & Restore Sheet
    if (uiState.isBackupSheetOpen) {
        val totalPaymentsCount = remember(uiState.allCustomers) {
            uiState.allCustomers.sumOf { it.payments.size }
        }
        BackupRestoreSheet(
            totalCustomers = uiState.summary.totalEntries,
            totalPayments = totalPaymentsCount,
            totalAdvanceEntries = uiState.allAdvanceTransactions.size,
            pendingImportRecordCount = uiState.pendingImportRecordCount,
            hasPendingImport = uiState.pendingImportJson != null,
            onDismiss = { viewModel.closeBackupSheet() },
            onExportJsonClick = {
                val fileName = "studio_khata_backup_${KhataFormatters.formatFileTimestamp()}.json"
                exportJsonLauncher.launch(fileName)
            },
            onImportJsonClick = {
                importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onConfirmImportMerge = { viewModel.confirmImportBackup(replaceExisting = false) },
            onConfirmImportReplace = { viewModel.confirmImportBackup(replaceExisting = true) },
            onCancelPendingImport = { viewModel.cancelStagedImport() }
        )
    }
}
