package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdvanceTransactionEntity
import com.example.data.AdvanceTxType
import com.example.data.CustomerEntity
import com.example.data.CustomerWithPayments
import com.example.data.KhataBackupSerializer
import com.example.data.StudioKhataRepository
import com.example.util.KhataFormatters
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LedgerViewMode {
    ALL_ENTRIES,
    CUSTOMER_FOLDERS
}

enum class LedgerFilter {
    ALL,
    PENDING,
    PAID,
    MIXING_COMPLETE,
    DELIVERED,
    NOT_DELIVERED
}

enum class LedgerSort(val label: String) {
    SERIAL_DESC("S. No. Naya"),
    SERIAL_ASC("S. No. 1 → N"),
    HIGHEST_DUE("Zyada Baki"),
    NAME_AZ("Naam A-Z")
}

data class CustomerFormPrefill(
    val name: String = "",
    val address: String = "",
    val mobile: String = ""
)

data class CustomerWalletProfile(
    val customerKey: String,
    val displayName: String,
    val address: String,
    val mobile: String,
    val availableAdvance: Double,
    val ordersCount: Int,
    val mixingCompleteCount: Int,
    val advanceHistory: List<AdvanceTransactionEntity>
)

data class CustomerFolderGroup(
    val folderKey: String,
    val displayName: String,
    val address: String,
    val mobile: String,
    val entries: List<CustomerWithPayments>,
    val totalOrders: Int,
    val mixingCompleteCount: Int,
    val deliveredCount: Int,
    val folderTotalBill: Double,
    val folderTotalJama: Double,
    val folderTotalBaki: Double,
    val availableAdvance: Double,
    val advanceHistory: List<AdvanceTransactionEntity>
) {
    val isAllPaid: Boolean get() = folderTotalBaki <= 0.005
    val isAllMixingComplete: Boolean get() = totalOrders > 0 && mixingCompleteCount == totalOrders
    val isAllDelivered: Boolean get() = totalOrders > 0 && deliveredCount == totalOrders
    val paymentProgress: Float
        get() = if (folderTotalBill <= 0.0) 1f else (folderTotalJama / folderTotalBill).toFloat().coerceIn(0f, 1f)
}

data class KhataSummary(
    val totalBill: Double = 0.0,
    val totalPaid: Double = 0.0,
    val totalDue: Double = 0.0,
    val totalCustomers: Int = 0,
    val totalEntries: Int = 0,
    val pendingCustomersCount: Int = 0,
    val paidCustomersCount: Int = 0,
    val mixingCompleteCount: Int = 0,
    val deliveredCount: Int = 0,
    val notDeliveredCount: Int = 0,
    val totalRemainingAdvance: Double = 0.0,
    val activeWalletCustomersCount: Int = 0
)

data class StudioKhataUiState(
    val allCustomers: List<CustomerWithPayments> = emptyList(),
    val filteredCustomers: List<CustomerWithPayments> = emptyList(),
    val filteredFolders: List<CustomerFolderGroup> = emptyList(),
    val customerWallets: Map<String, CustomerWalletProfile> = emptyMap(),
    val allAdvanceTransactions: List<AdvanceTransactionEntity> = emptyList(),
    val summary: KhataSummary = KhataSummary(),
    val nextSuggestedSerialNo: Int = 1,
    val viewMode: LedgerViewMode = LedgerViewMode.ALL_ENTRIES,
    val searchQuery: String = "",
    val activeFilter: LedgerFilter = LedgerFilter.ALL,
    val sortOption: LedgerSort = LedgerSort.SERIAL_DESC,
    val expandedFolderKeys: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val isCustomerFormOpen: Boolean = false,
    val editingCustomer: CustomerEntity? = null,
    val formPrefill: CustomerFormPrefill? = null,
    val paymentModalCustomerId: Long? = null,
    val detailCustomerId: Long? = null,
    val mixingModalCustomerId: Long? = null,
    val deliveryModalCustomerId: Long? = null,
    val isAdvanceModalOpen: Boolean = false,
    val advanceModalCustomerName: String = "",
    val isBackupSheetOpen: Boolean = false,
    val pendingImportJson: String? = null,
    val pendingImportRecordCount: Int = 0
) {
    val paymentModalCustomer: CustomerWithPayments?
        get() = paymentModalCustomerId?.let { id -> allCustomers.firstOrNull { it.customer.id == id } }

    val detailCustomer: CustomerWithPayments?
        get() = detailCustomerId?.let { id -> allCustomers.firstOrNull { it.customer.id == id } }

    val mixingModalCustomer: CustomerWithPayments?
        get() = mixingModalCustomerId?.let { id -> allCustomers.firstOrNull { it.customer.id == id } }

    val deliveryModalCustomer: CustomerWithPayments?
        get() = deliveryModalCustomerId?.let { id -> allCustomers.firstOrNull { it.customer.id == id } }
}

private data class FilterControlsState(
    val viewMode: LedgerViewMode = LedgerViewMode.ALL_ENTRIES,
    val searchQuery: String = "",
    val activeFilter: LedgerFilter = LedgerFilter.ALL,
    val sortOption: LedgerSort = LedgerSort.SERIAL_DESC,
    val expandedFolderKeys: Set<String> = emptySet()
)

private data class ModalControlsState(
    val isCustomerFormOpen: Boolean = false,
    val editingCustomer: CustomerEntity? = null,
    val formPrefill: CustomerFormPrefill? = null,
    val paymentModalCustomerId: Long? = null,
    val detailCustomerId: Long? = null,
    val mixingModalCustomerId: Long? = null,
    val deliveryModalCustomerId: Long? = null,
    val isAdvanceModalOpen: Boolean = false,
    val advanceModalCustomerName: String = "",
    val isBackupSheetOpen: Boolean = false,
    val pendingImportJson: String? = null,
    val pendingImportRecordCount: Int = 0
)

class StudioKhataViewModel(
    private val repository: StudioKhataRepository
) : ViewModel() {

    private val filterControls = MutableStateFlow(FilterControlsState())
    private val modalState = MutableStateFlow(ModalControlsState())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<StudioKhataUiState> = combine(
        repository.customersWithPayments,
        repository.advanceTransactions,
        filterControls,
        modalState
    ) { customers, advanceTxs, controls, modals ->
        // Build per-customer Advance Wallet profiles across all customers + advance-only customers
        val entriesByKey = customers.groupBy { KhataFormatters.normalizeCustomerKey(it.customer.name) }
            .filterKeys { it.isNotEmpty() }
        val advancesByKey = advanceTxs.groupBy {
            it.customerKey.ifBlank { KhataFormatters.normalizeCustomerKey(it.customerDisplayName) }
        }.filterKeys { it.isNotEmpty() }

        val allCustomerKeys = (entriesByKey.keys + advancesByKey.keys).toSet()
        val walletProfiles = allCustomerKeys.associateWith { key ->
            val groupEntries = entriesByKey[key].orEmpty()
            val groupAdvances = advancesByKey[key].orEmpty()
                .sortedWith(
                    compareByDescending<AdvanceTransactionEntity> { it.transactionDateMillis }
                        .thenByDescending { it.createdAt }
                )

            val deposited = groupAdvances.filter { it.type == AdvanceTxType.DEPOSIT }.sumOf { it.amount }
            val deducted = groupAdvances.filter { it.type == AdvanceTxType.DEDUCTION }.sumOf { it.amount }
            val available = (deposited - deducted).coerceAtLeast(0.0)

            val latestEntry = groupEntries.maxByOrNull { it.customer.createdAt }
            val latestAdvance = groupAdvances.firstOrNull()
            val displayName = latestEntry?.customer?.name?.trim()
                ?: latestAdvance?.customerDisplayName?.trim()
                ?: key
            val bestAddress = groupEntries.firstOrNull { it.customer.address.isNotBlank() }?.customer?.address.orEmpty()
            val bestMobile = groupEntries.firstOrNull { it.customer.mobile.isNotBlank() }?.customer?.mobile.orEmpty()

            CustomerWalletProfile(
                customerKey = key,
                displayName = displayName,
                address = bestAddress,
                mobile = bestMobile,
                availableAdvance = available,
                ordersCount = groupEntries.size,
                mixingCompleteCount = groupEntries.count { it.customer.isMixingComplete },
                advanceHistory = groupAdvances
            )
        }

        val totalBill = customers.sumOf { it.customer.totalBill }
        val totalPaid = customers.sumOf { it.totalPaid }
        val totalDue = customers.sumOf { it.remainingDue }
        val paidCount = customers.count { it.isPaid }
        val pendingCount = customers.size - paidCount
        val mixingCompleteCount = customers.count { it.customer.isMixingComplete }
        val deliveredCount = customers.count { it.customer.isDelivered }
        val notDeliveredCount = customers.size - deliveredCount
        val totalRemainingAdvance = walletProfiles.values.sumOf { it.availableAdvance }
        val activeWalletCount = walletProfiles.values.count { it.availableAdvance > 0.005 }
        val uniqueCustomersCount = allCustomerKeys.size

        val nextSerialNo = (customers.maxOfOrNull { it.customer.serialNo } ?: 0) + 1

        val summary = KhataSummary(
            totalBill = totalBill,
            totalPaid = totalPaid,
            totalDue = totalDue,
            totalCustomers = uniqueCustomersCount,
            totalEntries = customers.size,
            pendingCustomersCount = pendingCount,
            paidCustomersCount = paidCount,
            mixingCompleteCount = mixingCompleteCount,
            deliveredCount = deliveredCount,
            notDeliveredCount = notDeliveredCount,
            totalRemainingAdvance = totalRemainingAdvance,
            activeWalletCustomersCount = activeWalletCount
        )

        val trimmedQuery = controls.searchQuery.trim()
        val lowerQuery = trimmedQuery.lowercase()
        val cleanedSerialQuery = lowerQuery
            .removePrefix("s.no.")
            .removePrefix("s.no")
            .removePrefix("sno")
            .trim()
            .removePrefix("#")
            .trim()

        val filtered = customers.asSequence()
            .filter { entry ->
                when (controls.activeFilter) {
                    LedgerFilter.ALL -> true
                    LedgerFilter.PENDING -> !entry.isPaid
                    LedgerFilter.PAID -> entry.isPaid
                    LedgerFilter.MIXING_COMPLETE -> entry.customer.isMixingComplete
                    LedgerFilter.DELIVERED -> entry.customer.isDelivered
                    LedgerFilter.NOT_DELIVERED -> !entry.customer.isDelivered
                }
            }
            .filter { entry ->
                if (lowerQuery.isEmpty()) {
                    true
                } else {
                    val c = entry.customer
                    val serialStr = c.serialNo.toString()
                    val serialMatches = (cleanedSerialQuery.isNotEmpty() && serialStr.contains(cleanedSerialQuery)) ||
                        "#${c.serialNo}".contains(lowerQuery)
                    serialMatches ||
                        c.name.lowercase().contains(lowerQuery) ||
                        c.address.lowercase().contains(lowerQuery) ||
                        c.mobile.lowercase().contains(lowerQuery) ||
                        c.workType.lowercase().contains(lowerQuery) ||
                        c.notes.lowercase().contains(lowerQuery)
                }
            }
            .let { seq ->
                when (controls.sortOption) {
                    LedgerSort.SERIAL_DESC -> seq.sortedWith(
                        compareByDescending<CustomerWithPayments> { it.customer.serialNo }
                            .thenByDescending { it.customer.createdAt }
                    )
                    LedgerSort.SERIAL_ASC -> seq.sortedWith(
                        compareBy<CustomerWithPayments> { it.customer.serialNo }
                            .thenBy { it.customer.createdAt }
                    )
                    LedgerSort.HIGHEST_DUE -> seq.sortedWith(
                        compareByDescending<CustomerWithPayments> { it.remainingDue }
                            .thenByDescending { it.customer.serialNo }
                    )
                    LedgerSort.NAME_AZ -> seq.sortedWith(
                        compareBy<CustomerWithPayments> { it.customer.name.lowercase() }
                            .thenByDescending { it.customer.serialNo }
                    )
                }
            }
            .toList()

        // Group filtered entries case-insensitively by Customer Name into folders
        val filteredEntriesByKey = filtered.groupBy {
            KhataFormatters.normalizeCustomerKey(it.customer.name).ifEmpty { "grahak_${it.customer.id}" }
        }

        // Also include advance-only customers (who have wallet balance but no orders yet) under ALL filter
        val folderKeysToShow = buildSet {
            addAll(filteredEntriesByKey.keys)
            if (controls.activeFilter == LedgerFilter.ALL) {
                walletProfiles.values
                    .filter { it.ordersCount == 0 && it.availableAdvance > 0.005 }
                    .filter { profile ->
                        lowerQuery.isEmpty() || profile.displayName.lowercase().contains(lowerQuery)
                    }
                    .forEach { add(it.customerKey) }
            }
        }

        val folders = folderKeysToShow.map { key ->
            val groupEntries = filteredEntriesByKey[key].orEmpty()
                .sortedWith(
                    compareByDescending<CustomerWithPayments> { it.customer.serialNo }
                        .thenByDescending { it.customer.createdAt }
                )
            val profile = walletProfiles[key]
            val latestEntry = groupEntries.maxByOrNull { it.customer.createdAt }
            val displayName = latestEntry?.customer?.name?.trim()
                ?: profile?.displayName
                ?: key
            val bestAddress = groupEntries.firstOrNull { it.customer.address.isNotBlank() }?.customer?.address
                ?: profile?.address.orEmpty()
            val bestMobile = groupEntries.firstOrNull { it.customer.mobile.isNotBlank() }?.customer?.mobile
                ?: profile?.mobile.orEmpty()

            CustomerFolderGroup(
                folderKey = key,
                displayName = displayName,
                address = bestAddress,
                mobile = bestMobile,
                entries = groupEntries,
                totalOrders = groupEntries.size,
                mixingCompleteCount = groupEntries.count { it.customer.isMixingComplete },
                deliveredCount = groupEntries.count { it.customer.isDelivered },
                folderTotalBill = groupEntries.sumOf { it.customer.totalBill },
                folderTotalJama = groupEntries.sumOf { it.totalPaid },
                folderTotalBaki = groupEntries.sumOf { it.remainingDue },
                availableAdvance = profile?.availableAdvance ?: 0.0,
                advanceHistory = profile?.advanceHistory.orEmpty()
            )
        }.let { list ->
            when (controls.sortOption) {
                LedgerSort.SERIAL_DESC -> list.sortedWith(
                    compareByDescending<CustomerFolderGroup> { group ->
                        group.entries.maxOfOrNull { it.customer.serialNo } ?: 0
                    }.thenByDescending { it.availableAdvance }
                )
                LedgerSort.SERIAL_ASC -> list.sortedWith(
                    compareBy<CustomerFolderGroup> { group ->
                        group.entries.minOfOrNull { it.customer.serialNo } ?: Int.MAX_VALUE
                    }.thenBy { it.displayName.lowercase() }
                )
                LedgerSort.HIGHEST_DUE -> list.sortedWith(
                    compareByDescending<CustomerFolderGroup> { it.folderTotalBaki }
                        .thenByDescending { it.availableAdvance }
                        .thenBy { it.displayName.lowercase() }
                )
                LedgerSort.NAME_AZ -> list.sortedBy { it.displayName.lowercase() }
            }
        }

        StudioKhataUiState(
            allCustomers = customers,
            filteredCustomers = filtered,
            filteredFolders = folders,
            customerWallets = walletProfiles,
            allAdvanceTransactions = advanceTxs,
            summary = summary,
            nextSuggestedSerialNo = nextSerialNo,
            viewMode = controls.viewMode,
            searchQuery = controls.searchQuery,
            activeFilter = controls.activeFilter,
            sortOption = controls.sortOption,
            expandedFolderKeys = controls.expandedFolderKeys,
            isLoading = false,
            isCustomerFormOpen = modals.isCustomerFormOpen,
            editingCustomer = modals.editingCustomer,
            formPrefill = modals.formPrefill,
            paymentModalCustomerId = modals.paymentModalCustomerId,
            detailCustomerId = modals.detailCustomerId,
            mixingModalCustomerId = modals.mixingModalCustomerId,
            deliveryModalCustomerId = modals.deliveryModalCustomerId,
            isAdvanceModalOpen = modals.isAdvanceModalOpen,
            advanceModalCustomerName = modals.advanceModalCustomerName,
            isBackupSheetOpen = modals.isBackupSheetOpen,
            pendingImportJson = modals.pendingImportJson,
            pendingImportRecordCount = modals.pendingImportRecordCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudioKhataUiState()
    )

    fun onViewModeSelected(mode: LedgerViewMode) {
        filterControls.value = filterControls.value.copy(viewMode = mode)
    }

    fun onSearchQueryChange(newQuery: String) {
        filterControls.value = filterControls.value.copy(searchQuery = newQuery)
    }

    fun onFilterSelected(filter: LedgerFilter) {
        filterControls.value = filterControls.value.copy(activeFilter = filter)
    }

    fun onSortSelected(sort: LedgerSort) {
        filterControls.value = filterControls.value.copy(sortOption = sort)
    }

    fun toggleFolderExpanded(folderKey: String) {
        val current = filterControls.value.expandedFolderKeys
        val updated = if (folderKey in current) current - folderKey else current + folderKey
        filterControls.value = filterControls.value.copy(expandedFolderKeys = updated)
    }

    fun openAddCustomerForm(prefill: CustomerFormPrefill? = null) {
        modalState.value = modalState.value.copy(
            isCustomerFormOpen = true,
            editingCustomer = null,
            formPrefill = prefill
        )
    }

    fun openEditCustomerForm(customer: CustomerEntity) {
        modalState.value = modalState.value.copy(
            isCustomerFormOpen = true,
            editingCustomer = customer,
            formPrefill = null,
            detailCustomerId = null
        )
    }

    fun closeCustomerForm() {
        modalState.value = modalState.value.copy(
            isCustomerFormOpen = false,
            editingCustomer = null,
            formPrefill = null
        )
    }

    fun openPaymentModal(customerId: Long) {
        modalState.value = modalState.value.copy(paymentModalCustomerId = customerId)
    }

    fun closePaymentModal() {
        modalState.value = modalState.value.copy(paymentModalCustomerId = null)
    }

    fun openCustomerDetail(customerId: Long) {
        modalState.value = modalState.value.copy(detailCustomerId = customerId)
    }

    fun closeCustomerDetail() {
        modalState.value = modalState.value.copy(detailCustomerId = null)
    }

    fun openMixingModal(customerId: Long) {
        modalState.value = modalState.value.copy(mixingModalCustomerId = customerId)
    }

    fun closeMixingModal() {
        modalState.value = modalState.value.copy(mixingModalCustomerId = null)
    }

    fun openDeliveryModal(customerId: Long) {
        modalState.value = modalState.value.copy(deliveryModalCustomerId = customerId)
    }

    fun closeDeliveryModal() {
        modalState.value = modalState.value.copy(deliveryModalCustomerId = null)
    }

    fun openAdvanceModal(prefillCustomerName: String = "") {
        modalState.value = modalState.value.copy(
            isAdvanceModalOpen = true,
            advanceModalCustomerName = prefillCustomerName
        )
    }

    fun closeAdvanceModal() {
        modalState.value = modalState.value.copy(
            isAdvanceModalOpen = false,
            advanceModalCustomerName = ""
        )
    }

    fun openBackupSheet() {
        modalState.value = modalState.value.copy(isBackupSheetOpen = true)
    }

    fun closeBackupSheet() {
        modalState.value = modalState.value.copy(
            isBackupSheetOpen = false,
            pendingImportJson = null,
            pendingImportRecordCount = 0
        )
    }

    fun saveCustomer(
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
    ) {
        val editing = modalState.value.editingCustomer
        viewModelScope.launch {
            if (editing == null) {
                val result = repository.addCustomer(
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
                val folderKey = KhataFormatters.normalizeCustomerKey(name)
                if (folderKey.isNotEmpty()) {
                    filterControls.value = filterControls.value.copy(
                        expandedFolderKeys = filterControls.value.expandedFolderKeys + folderKey
                    )
                }
                closeCustomerForm()
                val msg = if (result.adjustedFromAdvance > 0.005) {
                    "S. No. #$serialNo save! Advance se ${KhataFormatters.formatInr(result.adjustedFromAdvance)} kata, Bacha Advance: ${KhataFormatters.formatInr(result.remainingAdvance)}"
                } else if (extraAdvanceDeposit > 0.005) {
                    "S. No. #$serialNo aur ${KhataFormatters.formatInr(extraAdvanceDeposit)} Advance Wallet mein save!"
                } else {
                    "S. No. #$serialNo (${name.trim()}) ka khata jod diya gaya!"
                }
                _snackbarEvents.emit(msg)
            } else {
                repository.updateCustomer(
                    existing = editing,
                    serialNo = serialNo,
                    entryDateMillis = entryDateMillis,
                    name = name,
                    address = address,
                    mobile = mobile,
                    workType = workType,
                    totalBill = totalBill,
                    isMixingComplete = isMixingComplete,
                    mixingCompletedAtMillis = mixingCompletedAtMillis,
                    notes = notes
                )
                closeCustomerForm()
                _snackbarEvents.emit("S. No. #$serialNo (${name.trim()}) update ho gaya!")
            }
        }
    }

    fun recordAdvanceDeposit(
        customerName: String,
        amount: Double,
        note: String,
        dateMillis: Long
    ) {
        viewModelScope.launch {
            repository.depositAdvance(
                customerName = customerName,
                amount = amount,
                note = note,
                dateMillis = dateMillis
            )
            closeAdvanceModal()
            _snackbarEvents.emit("${customerName.trim()} ke Advance Wallet mein ${KhataFormatters.formatInr(amount)} jama ho gaya!")
        }
    }

    fun deleteAdvanceTransaction(txId: Long) {
        viewModelScope.launch {
            repository.deleteAdvanceTransaction(txId)
            _snackbarEvents.emit("Advance wallet entry hata di gayi.")
        }
    }

    fun saveMixingStatus(
        customer: CustomerEntity,
        isComplete: Boolean,
        completedAtMillis: Long?
    ) {
        viewModelScope.launch {
            repository.updateMixingStatus(
                customerId = customer.id,
                isComplete = isComplete,
                completedAtMillis = completedAtMillis
            )
            closeMixingModal()
            val msg = if (isComplete) {
                val datePart = completedAtMillis?.let { " • ${KhataFormatters.formatDate(it)}" }.orEmpty()
                "#${customer.serialNo} (${customer.name}): ✓ Mixing Complete$datePart mark ho gaya!"
            } else {
                "#${customer.serialNo} (${customer.name}): Wapas Mixing Pending mark ho gaya."
            }
            _snackbarEvents.emit(msg)
        }
    }

    fun saveDeliveryStatus(
        customer: CustomerEntity,
        isDelivered: Boolean,
        deliveredAtMillis: Long?,
        deliveryMedium: String
    ) {
        viewModelScope.launch {
            repository.updateDeliveryStatus(
                customerId = customer.id,
                isDelivered = isDelivered,
                deliveredAtMillis = deliveredAtMillis,
                deliveryMedium = deliveryMedium
            )
            closeDeliveryModal()
            val msg = if (isDelivered) {
                val mediumPart = if (deliveryMedium.isNotBlank()) " (${deliveryMedium.trim()})" else ""
                val datePart = deliveredAtMillis?.let { " • ${KhataFormatters.formatDate(it)}" }.orEmpty()
                "#${customer.serialNo} (${customer.name}): ✓ De Diya$datePart$mediumPart mark ho gaya!"
            } else {
                "#${customer.serialNo} (${customer.name}): Wapas 'Baki Deni Hai' mark ho gaya."
            }
            _snackbarEvents.emit(msg)
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.deleteCustomer(customer.id)
            if (modalState.value.detailCustomerId == customer.id) {
                closeCustomerDetail()
            }
            if (modalState.value.paymentModalCustomerId == customer.id) {
                closePaymentModal()
            }
            if (modalState.value.mixingModalCustomerId == customer.id) {
                closeMixingModal()
            }
            if (modalState.value.deliveryModalCustomerId == customer.id) {
                closeDeliveryModal()
            }
            _snackbarEvents.emit("S. No. #${customer.serialNo} (${customer.name}) hata diya gaya.")
        }
    }

    fun recordPayment(
        customerId: Long,
        customerName: String,
        amount: Double,
        note: String,
        paymentDateMillis: Long
    ) {
        viewModelScope.launch {
            repository.addPayment(
                customerId = customerId,
                amount = amount,
                note = note,
                paymentDateMillis = paymentDateMillis
            )
            closePaymentModal()
            _snackbarEvents.emit("${KhataFormatters.formatInr(amount)} ($customerName) jama ho gaya!")
        }
    }

    fun deletePayment(paymentId: Long) {
        viewModelScope.launch {
            repository.deletePayment(paymentId)
            _snackbarEvents.emit("Payment entry hata di gayi.")
        }
    }

    suspend fun buildExportBackupJson(): String {
        return repository.exportBackupJson()
    }

    fun onBackupExportedSuccess() {
        viewModelScope.launch {
            _snackbarEvents.emit("JSON Backup safaltapurvak save ho gaya!")
        }
    }

    fun onBackupExportFailed(message: String) {
        viewModelScope.launch {
            _snackbarEvents.emit("Backup export nahi ho saka: $message")
        }
    }

    fun stageImportJson(rawJson: String) {
        val result = KhataBackupSerializer.parseBackupJson(rawJson)
        result.fold(
            onSuccess = { payload ->
                modalState.value = modalState.value.copy(
                    isBackupSheetOpen = true,
                    pendingImportJson = rawJson,
                    pendingImportRecordCount = payload.customers.size + payload.advanceTransactions.size
                )
            },
            onFailure = { err ->
                viewModelScope.launch {
                    _snackbarEvents.emit(err.message ?: "JSON file sahi nahi hai.")
                }
            }
        )
    }

    fun cancelStagedImport() {
        modalState.value = modalState.value.copy(
            pendingImportJson = null,
            pendingImportRecordCount = 0
        )
    }

    fun confirmImportBackup(replaceExisting: Boolean) {
        val rawJson = modalState.value.pendingImportJson ?: return
        viewModelScope.launch {
            val result = repository.importBackupJson(rawJson, replaceExisting)
            result.fold(
                onSuccess = { count ->
                    closeBackupSheet()
                    val modeLabel = if (replaceExisting) "restore" else "jode"
                    _snackbarEvents.emit("$count entries aur advance wallet safaltapurvak $modeLabel gaye!")
                },
                onFailure = { err ->
                    _snackbarEvents.emit(err.message ?: "Import fail ho gaya.")
                }
            )
        }
    }

    fun emitMessage(message: String) {
        viewModelScope.launch {
            _snackbarEvents.emit(message)
        }
    }
}

class StudioKhataViewModelFactory(
    private val repository: StudioKhataRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudioKhataViewModel::class.java)) {
            return StudioKhataViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
