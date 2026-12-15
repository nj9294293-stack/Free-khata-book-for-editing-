package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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

enum class LedgerFilter {
    ALL,
    PENDING,
    PAID
}

enum class LedgerSort(val label: String) {
    NEWEST("Naya Pehle"),
    HIGHEST_DUE("Zyada Baki"),
    NAME_AZ("Naam A-Z")
}

data class KhataSummary(
    val totalBill: Double = 0.0,
    val totalPaid: Double = 0.0,
    val totalDue: Double = 0.0,
    val totalCustomers: Int = 0,
    val pendingCustomersCount: Int = 0,
    val paidCustomersCount: Int = 0
)

data class StudioKhataUiState(
    val allCustomers: List<CustomerWithPayments> = emptyList(),
    val filteredCustomers: List<CustomerWithPayments> = emptyList(),
    val summary: KhataSummary = KhataSummary(),
    val searchQuery: String = "",
    val activeFilter: LedgerFilter = LedgerFilter.ALL,
    val sortOption: LedgerSort = LedgerSort.NEWEST,
    val isLoading: Boolean = true,
    val isCustomerFormOpen: Boolean = false,
    val editingCustomer: CustomerEntity? = null,
    val paymentModalCustomerId: Long? = null,
    val detailCustomerId: Long? = null,
    val isBackupSheetOpen: Boolean = false,
    val pendingImportJson: String? = null,
    val pendingImportRecordCount: Int = 0
) {
    val paymentModalCustomer: CustomerWithPayments?
        get() = paymentModalCustomerId?.let { id -> allCustomers.firstOrNull { it.customer.id == id } }

    val detailCustomer: CustomerWithPayments?
        get() = detailCustomerId?.let { id -> allCustomers.firstOrNull { it.customer.id == id } }
}

private data class ModalControlsState(
    val isCustomerFormOpen: Boolean = false,
    val editingCustomer: CustomerEntity? = null,
    val paymentModalCustomerId: Long? = null,
    val detailCustomerId: Long? = null,
    val isBackupSheetOpen: Boolean = false,
    val pendingImportJson: String? = null,
    val pendingImportRecordCount: Int = 0
)

class StudioKhataViewModel(
    private val repository: StudioKhataRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val activeFilter = MutableStateFlow(LedgerFilter.ALL)
    private val sortOption = MutableStateFlow(LedgerSort.NEWEST)
    private val modalState = MutableStateFlow(ModalControlsState())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<StudioKhataUiState> = combine(
        repository.customersWithPayments,
        searchQuery,
        activeFilter,
        sortOption,
        modalState
    ) { customers, query, filter, sort, modals ->
        val totalBill = customers.sumOf { it.customer.totalBill }
        val totalPaid = customers.sumOf { it.totalPaid }
        val totalDue = customers.sumOf { it.remainingDue }
        val paidCount = customers.count { it.isPaid }
        val pendingCount = customers.size - paidCount

        val summary = KhataSummary(
            totalBill = totalBill,
            totalPaid = totalPaid,
            totalDue = totalDue,
            totalCustomers = customers.size,
            pendingCustomersCount = pendingCount,
            paidCustomersCount = paidCount
        )

        val trimmedQuery = query.trim().lowercase()
        val filtered = customers.asSequence()
            .filter { entry ->
                when (filter) {
                    LedgerFilter.ALL -> true
                    LedgerFilter.PENDING -> !entry.isPaid
                    LedgerFilter.PAID -> entry.isPaid
                }
            }
            .filter { entry ->
                if (trimmedQuery.isEmpty()) {
                    true
                } else {
                    entry.customer.name.lowercase().contains(trimmedQuery) ||
                        entry.customer.mobile.lowercase().contains(trimmedQuery) ||
                        entry.customer.workType.lowercase().contains(trimmedQuery) ||
                        entry.customer.notes.lowercase().contains(trimmedQuery)
                }
            }
            .let { seq ->
                when (sort) {
                    LedgerSort.NEWEST -> seq.sortedByDescending { it.customer.createdAt }
                    LedgerSort.HIGHEST_DUE -> seq.sortedWith(
                        compareByDescending<CustomerWithPayments> { it.remainingDue }
                            .thenByDescending { it.customer.createdAt }
                    )
                    LedgerSort.NAME_AZ -> seq.sortedBy { it.customer.name.lowercase() }
                }
            }
            .toList()

        StudioKhataUiState(
            allCustomers = customers,
            filteredCustomers = filtered,
            summary = summary,
            searchQuery = query,
            activeFilter = filter,
            sortOption = sort,
            isLoading = false,
            isCustomerFormOpen = modals.isCustomerFormOpen,
            editingCustomer = modals.editingCustomer,
            paymentModalCustomerId = modals.paymentModalCustomerId,
            detailCustomerId = modals.detailCustomerId,
            isBackupSheetOpen = modals.isBackupSheetOpen,
            pendingImportJson = modals.pendingImportJson,
            pendingImportRecordCount = modals.pendingImportRecordCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudioKhataUiState()
    )

    fun onSearchQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onFilterSelected(filter: LedgerFilter) {
        activeFilter.value = filter
    }

    fun onSortSelected(sort: LedgerSort) {
        sortOption.value = sort
    }

    fun openAddCustomerForm() {
        modalState.value = modalState.value.copy(
            isCustomerFormOpen = true,
            editingCustomer = null
        )
    }

    fun openEditCustomerForm(customer: CustomerEntity) {
        modalState.value = modalState.value.copy(
            isCustomerFormOpen = true,
            editingCustomer = customer,
            detailCustomerId = null
        )
    }

    fun closeCustomerForm() {
        modalState.value = modalState.value.copy(
            isCustomerFormOpen = false,
            editingCustomer = null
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
        name: String,
        mobile: String,
        workType: String,
        totalBill: Double,
        initialPaid: Double,
        notes: String
    ) {
        val editing = modalState.value.editingCustomer
        viewModelScope.launch {
            if (editing == null) {
                repository.addCustomer(
                    name = name,
                    mobile = mobile,
                    workType = workType,
                    totalBill = totalBill,
                    initialPaid = initialPaid,
                    notes = notes
                )
                closeCustomerForm()
                _snackbarEvents.emit("${name.trim()} ka khata jod diya gaya!")
            } else {
                repository.updateCustomer(
                    existing = editing,
                    name = name,
                    mobile = mobile,
                    workType = workType,
                    totalBill = totalBill,
                    notes = notes
                )
                closeCustomerForm()
                _snackbarEvents.emit("${name.trim()} ki jankari update ho gayi!")
            }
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
            _snackbarEvents.emit("${customer.name} ka record delete ho gaya.")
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
                    pendingImportRecordCount = payload.customers.size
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
                    _snackbarEvents.emit("$count grahak records safaltapurvak $modeLabel gaye!")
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
