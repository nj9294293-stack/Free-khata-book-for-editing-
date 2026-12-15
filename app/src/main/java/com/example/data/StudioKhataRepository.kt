package com.example.data

import kotlinx.coroutines.flow.Flow

class StudioKhataRepository(
    private val dao: StudioKhataDao
) {
    val customersWithPayments: Flow<List<CustomerWithPayments>> =
        dao.observeAllCustomersWithPayments()

    suspend fun addCustomer(
        name: String,
        mobile: String,
        workType: String,
        totalBill: Double,
        initialPaid: Double,
        notes: String
    ): Long {
        val now = System.currentTimeMillis()
        return dao.insertCustomerWithInitialPayment(
            customer = CustomerEntity(
                name = name.trim(),
                mobile = mobile.trim(),
                workType = workType.trim(),
                totalBill = totalBill.coerceAtLeast(0.0),
                notes = notes.trim(),
                createdAt = now
            ),
            initialPaymentAmount = initialPaid.coerceAtLeast(0.0),
            initialPaymentNote = "Aaj Jama (Booking)",
            paymentDateMillis = now
        )
    }

    suspend fun updateCustomer(
        existing: CustomerEntity,
        name: String,
        mobile: String,
        workType: String,
        totalBill: Double,
        notes: String
    ) {
        dao.updateCustomer(
            existing.copy(
                name = name.trim(),
                mobile = mobile.trim(),
                workType = workType.trim(),
                totalBill = totalBill.coerceAtLeast(0.0),
                notes = notes.trim()
            )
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

    suspend fun exportBackupJson(): String {
        val all = dao.getAllCustomersWithPaymentsOnce()
        return KhataBackupSerializer.exportToJson(all)
    }

    suspend fun importBackupJson(
        rawJson: String,
        replaceExisting: Boolean
    ): Result<Int> {
        return KhataBackupSerializer.parseBackupJson(rawJson).mapCatching { payload ->
            dao.restoreBackupRecords(
                records = payload.customers,
                replaceExisting = replaceExisting
            )
        }
    }
}
