package com.example.data

import com.example.util.KhataFormatters
import kotlinx.coroutines.flow.Flow

class StudioKhataRepository(
    private val dao: StudioKhataDao
) {
    val customersWithPayments: Flow<List<CustomerWithPayments>> =
        dao.observeAllCustomersWithPayments()

    val advanceTransactions: Flow<List<AdvanceTransactionEntity>> =
        dao.observeAllAdvanceTransactions()

    suspend fun addCustomer(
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
    ): AdvanceAdjustedSaveResult {
        val safeSerial = if (serialNo > 0) serialNo else ((dao.getMaxSerialNo() ?: 0) + 1)
        val cleanName = name.trim()
        val customerKey = KhataFormatters.normalizeCustomerKey(cleanName)
        val effectiveMixingDate = if (isMixingComplete) {
            mixingCompletedAtMillis ?: entryDateMillis
        } else {
            null
        }
        return dao.insertCustomerWithPaymentsAndAdvance(
            customer = CustomerEntity(
                serialNo = safeSerial,
                name = cleanName,
                address = address.trim(),
                mobile = mobile.trim(),
                workType = workType.trim(),
                totalBill = totalBill.coerceAtLeast(0.0),
                isMixingComplete = isMixingComplete,
                mixingCompletedAtMillis = effectiveMixingDate,
                notes = notes.trim(),
                createdAt = entryDateMillis
            ),
            customerKey = customerKey,
            initialPaymentAmount = initialPaid.coerceAtLeast(0.0),
            extraAdvanceDeposit = extraAdvanceDeposit.coerceAtLeast(0.0),
            useAvailableAdvance = useAvailableAdvance,
            transactionDateMillis = entryDateMillis
        )
    }

    suspend fun updateCustomer(
        existing: CustomerEntity,
        serialNo: Int,
        entryDateMillis: Long,
        name: String,
        address: String,
        mobile: String,
        workType: String,
        totalBill: Double,
        isMixingComplete: Boolean,
        mixingCompletedAtMillis: Long?,
        notes: String
    ) {
        val effectiveMixingDate = if (isMixingComplete) {
            mixingCompletedAtMillis ?: existing.mixingCompletedAtMillis ?: System.currentTimeMillis()
        } else {
            null
        }
        dao.updateCustomer(
            existing.copy(
                serialNo = if (serialNo > 0) serialNo else existing.serialNo,
                createdAt = entryDateMillis,
                name = name.trim(),
                address = address.trim(),
                mobile = mobile.trim(),
                workType = workType.trim(),
                totalBill = totalBill.coerceAtLeast(0.0),
                isMixingComplete = isMixingComplete,
                mixingCompletedAtMillis = effectiveMixingDate,
                notes = notes.trim()
            )
        )
    }

    suspend fun updateMixingStatus(
        customerId: Long,
        isComplete: Boolean,
        completedAtMillis: Long?
    ) {
        dao.updateMixingStatus(
            customerId = customerId,
            isComplete = isComplete,
            completedAtMillis = if (isComplete) (completedAtMillis ?: System.currentTimeMillis()) else null
        )
    }

    suspend fun updateDeliveryStatus(
        customerId: Long,
        isDelivered: Boolean,
        deliveredAtMillis: Long?,
        deliveryMedium: String
    ) {
        dao.updateDeliveryStatus(
            customerId = customerId,
            isDelivered = isDelivered,
            deliveredAtMillis = if (isDelivered) (deliveredAtMillis ?: System.currentTimeMillis()) else null,
            deliveryMedium = if (isDelivered) deliveryMedium.trim() else ""
        )
    }

    suspend fun deleteCustomer(customerId: Long) {
        dao.deleteCustomerById(customerId)
    }

    suspend fun addPayment(
        customerId: Long,
        amount: Double,
        note: String,
        paymentDateMillis: Long
    ): Long {
        return dao.insertPayment(
            PaymentEntity(
                customerId = customerId,
                amount = amount.coerceAtLeast(0.0),
                note = note.trim(),
                paymentDateMillis = paymentDateMillis,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deletePayment(paymentId: Long) {
        dao.deletePaymentById(paymentId)
    }

    suspend fun depositAdvance(
        customerName: String,
        amount: Double,
        note: String,
        dateMillis: Long
    ): Long {
        val cleanName = customerName.trim()
        val key = KhataFormatters.normalizeCustomerKey(cleanName)
        return dao.insertAdvanceTransaction(
            AdvanceTransactionEntity(
                customerKey = key,
                customerDisplayName = cleanName,
                amount = amount.coerceAtLeast(0.0),
                type = AdvanceTxType.DEPOSIT,
                note = note.trim().ifEmpty { "Advance Jama" },
                transactionDateMillis = dateMillis,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteAdvanceTransaction(txId: Long) {
        dao.deleteAdvanceTransactionById(txId)
    }

    suspend fun exportBackupJson(): String {
        val allCustomers = dao.getAllCustomersWithPaymentsOnce()
        val allAdvances = dao.getAllAdvanceTransactionsOnce()
        return KhataBackupSerializer.exportToJson(allCustomers, allAdvances)
    }

    suspend fun importBackupJson(
        rawJson: String,
        replaceExisting: Boolean
    ): Result<Int> {
        return KhataBackupSerializer.parseBackupJson(rawJson).mapCatching { payload ->
            dao.restoreBackupRecords(
                records = payload.customers,
                advanceRecords = payload.advanceTransactions,
                replaceExisting = replaceExisting
            )
        }
    }
}
