package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioKhataDao {

    @Transaction
    @Query("SELECT * FROM customers ORDER BY serialNo DESC, createdAt DESC")
    fun observeAllCustomersWithPayments(): Flow<List<CustomerWithPayments>>

    @Transaction
    @Query("SELECT * FROM customers ORDER BY serialNo DESC, createdAt DESC")
    suspend fun getAllCustomersWithPaymentsOnce(): List<CustomerWithPayments>

    @Query("SELECT MAX(serialNo) FROM customers")
    suspend fun getMaxSerialNo(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Query("UPDATE customers SET isMixingComplete = :isComplete WHERE id = :customerId")
    suspend fun updateMixingStatus(customerId: Long, isComplete: Boolean)

    @Query("DELETE FROM customers WHERE id = :customerId")
    suspend fun deleteCustomerById(customerId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Query("DELETE FROM payments WHERE id = :paymentId")
    suspend fun deletePaymentById(paymentId: Long)

    @Query("DELETE FROM customers")
    suspend fun deleteAllCustomers()

    @Transaction
    suspend fun insertCustomerWithInitialPayment(
        customer: CustomerEntity,
        initialPaymentAmount: Double,
        initialPaymentNote: String,
        paymentDateMillis: Long
    ): Long {
        val customerId = insertCustomer(customer)
        if (initialPaymentAmount > 0.0) {
            insertPayment(
                PaymentEntity(
                    customerId = customerId,
                    amount = initialPaymentAmount,
                    note = initialPaymentNote.ifBlank { "Aaj Jama (Advance)" },
                    paymentDateMillis = paymentDateMillis,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
        return customerId
    }

    @Transaction
    suspend fun restoreBackupRecords(
        records: List<BackupCustomerRecord>,
        replaceExisting: Boolean
    ): Int {
        if (replaceExisting) {
            deleteAllCustomers()
        }
        var nextAutoSerial = (getMaxSerialNo() ?: 0) + 1
        var importedCount = 0
        for (record in records) {
            val cleanName = record.name.trim()
            if (cleanName.isEmpty()) continue
            val assignedSerial = if (record.serialNo > 0) {
                if (record.serialNo >= nextAutoSerial) {
                    nextAutoSerial = record.serialNo + 1
                }
                record.serialNo
            } else {
                nextAutoSerial++
            }

            val newCustomerId = insertCustomer(
                CustomerEntity(
                    serialNo = assignedSerial,
                    name = cleanName,
                    address = record.address.trim(),
                    mobile = record.mobile.trim(),
                    workType = record.workType.trim().ifEmpty { "Studio Work" },
                    totalBill = record.totalBill.coerceAtLeast(0.0),
                    isMixingComplete = record.isMixingComplete,
                    notes = record.notes.trim(),
                    createdAt = if (record.createdAt > 0L) record.createdAt else System.currentTimeMillis()
                )
            )
            record.payments.forEach { payment ->
                if (payment.amount > 0.0) {
                    insertPayment(
                        PaymentEntity(
                            customerId = newCustomerId,
                            amount = payment.amount,
                            note = payment.note.trim(),
                            paymentDateMillis = if (payment.paymentDateMillis > 0L) {
                                payment.paymentDateMillis
                            } else {
                                System.currentTimeMillis()
                            },
                            createdAt = if (payment.createdAt > 0L) {
                                payment.createdAt
                            } else {
                                System.currentTimeMillis()
                            }
                        )
                    )
                }
            }
            importedCount++
        }
        return importedCount
    }
}
