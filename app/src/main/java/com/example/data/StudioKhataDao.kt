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

    @Query("SELECT * FROM advance_transactions ORDER BY transactionDateMillis DESC, createdAt DESC")
    fun observeAllAdvanceTransactions(): Flow<List<AdvanceTransactionEntity>>

    @Query("SELECT * FROM advance_transactions ORDER BY transactionDateMillis DESC, createdAt DESC")
    suspend fun getAllAdvanceTransactionsOnce(): List<AdvanceTransactionEntity>

    @Query("SELECT * FROM advance_transactions WHERE customerKey = :customerKey")
    suspend fun getAdvanceTransactionsForCustomerOnce(customerKey: String): List<AdvanceTransactionEntity>

    @Query("SELECT MAX(serialNo) FROM customers")
    suspend fun getMaxSerialNo(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Query(
        """
        UPDATE customers
        SET isMixingComplete = :isComplete,
            mixingCompletedAtMillis = :completedAtMillis
        WHERE id = :customerId
        """
    )
    suspend fun updateMixingStatus(
        customerId: Long,
        isComplete: Boolean,
        completedAtMillis: Long?
    )

    @Query(
        """
        UPDATE customers
        SET isDelivered = :isDelivered,
            deliveredAtMillis = :deliveredAtMillis,
            deliveryMedium = :deliveryMedium
        WHERE id = :customerId
        """
    )
    suspend fun updateDeliveryStatus(
        customerId: Long,
        isDelivered: Boolean,
        deliveredAtMillis: Long?,
        deliveryMedium: String
    )

    @Query("DELETE FROM customers WHERE id = :customerId")
    suspend fun deleteCustomerById(customerId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Query("DELETE FROM payments WHERE id = :paymentId")
    suspend fun deletePaymentById(paymentId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvanceTransaction(tx: AdvanceTransactionEntity): Long

    @Query("DELETE FROM advance_transactions WHERE id = :txId")
    suspend fun deleteAdvanceTransactionById(txId: Long)

    @Query("DELETE FROM customers")
    suspend fun deleteAllCustomers()

    @Query("DELETE FROM advance_transactions")
    suspend fun deleteAllAdvanceTransactions()

    @Transaction
    suspend fun insertCustomerWithPaymentsAndAdvance(
        customer: CustomerEntity,
        customerKey: String,
        initialPaymentAmount: Double,
        extraAdvanceDeposit: Double,
        useAvailableAdvance: Boolean,
        transactionDateMillis: Long
    ): AdvanceAdjustedSaveResult {
        val now = System.currentTimeMillis()
        val availableBefore = if (useAvailableAdvance && customerKey.isNotEmpty()) {
            val txs = getAdvanceTransactionsForCustomerOnce(customerKey)
            val deposited = txs.filter { it.type == AdvanceTxType.DEPOSIT }.sumOf { it.amount }
            val deducted = txs.filter { it.type == AdvanceTxType.DEDUCTION }.sumOf { it.amount }
            (deposited - deducted).coerceAtLeast(0.0)
        } else {
            0.0
        }

        val adjustedFromAdvance = if (useAvailableAdvance) {
            minOf(customer.totalBill.coerceAtLeast(0.0), availableBefore)
        } else {
            0.0
        }

        val customerId = insertCustomer(customer)

        if (adjustedFromAdvance > 0.005) {
            insertPayment(
                PaymentEntity(
                    customerId = customerId,
                    amount = adjustedFromAdvance,
                    note = "Advance Wallet se Kata (Auto-Adjust)",
                    paymentDateMillis = transactionDateMillis,
                    createdAt = now
                )
            )
            insertAdvanceTransaction(
                AdvanceTransactionEntity(
                    customerKey = customerKey,
                    customerDisplayName = customer.name,
                    amount = adjustedFromAdvance,
                    type = AdvanceTxType.DEDUCTION,
                    note = "S. No. #${customer.serialNo} (${customer.workType}) mein auto-deduct",
                    linkedCustomerId = customerId,
                    linkedSerialNo = customer.serialNo,
                    transactionDateMillis = transactionDateMillis,
                    createdAt = now
                )
            )
        }

        if (initialPaymentAmount > 0.005) {
            insertPayment(
                PaymentEntity(
                    customerId = customerId,
                    amount = initialPaymentAmount,
                    note = "Aaj Jama (Booking)",
                    paymentDateMillis = transactionDateMillis,
                    createdAt = now + 1L
                )
            )
        }

        if (extraAdvanceDeposit > 0.005 && customerKey.isNotEmpty()) {
            insertAdvanceTransaction(
                AdvanceTransactionEntity(
                    customerKey = customerKey,
                    customerDisplayName = customer.name,
                    amount = extraAdvanceDeposit,
                    type = AdvanceTxType.DEPOSIT,
                    note = "S. No. #${customer.serialNo} ke saath Advance Jama",
                    linkedCustomerId = customerId,
                    linkedSerialNo = customer.serialNo,
                    transactionDateMillis = transactionDateMillis,
                    createdAt = now + 2L
                )
            )
        }

        val remainingAfter = (availableBefore - adjustedFromAdvance + extraAdvanceDeposit).coerceAtLeast(0.0)
        return AdvanceAdjustedSaveResult(
            customerId = customerId,
            adjustedFromAdvance = adjustedFromAdvance,
            remainingAdvance = remainingAfter
        )
    }

    @Transaction
    suspend fun restoreBackupRecords(
        records: List<BackupCustomerRecord>,
        advanceRecords: List<BackupAdvanceRecord>,
        replaceExisting: Boolean
    ): Int {
        if (replaceExisting) {
            deleteAllCustomers()
            deleteAllAdvanceTransactions()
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
                    mixingCompletedAtMillis = record.mixingCompletedAtMillis,
                    isDelivered = record.isDelivered,
                    deliveredAtMillis = record.deliveredAtMillis,
                    deliveryMedium = record.deliveryMedium.trim(),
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

        for (adv in advanceRecords) {
            if (adv.amount > 0.0 && adv.customerDisplayName.isNotBlank()) {
                val normalizedKey = adv.customerKey.trim().ifEmpty {
                    adv.customerDisplayName.trim().replace(Regex("\\s+"), " ").lowercase()
                }
                val safeType = if (adv.type == AdvanceTxType.DEDUCTION) {
                    AdvanceTxType.DEDUCTION
                } else {
                    AdvanceTxType.DEPOSIT
                }
                insertAdvanceTransaction(
                    AdvanceTransactionEntity(
                        customerKey = normalizedKey,
                        customerDisplayName = adv.customerDisplayName.trim(),
                        amount = adv.amount,
                        type = safeType,
                        note = adv.note.trim(),
                        linkedSerialNo = adv.linkedSerialNo,
                        transactionDateMillis = if (adv.transactionDateMillis > 0L) {
                            adv.transactionDateMillis
                        } else {
                            System.currentTimeMillis()
                        },
                        createdAt = if (adv.createdAt > 0L) adv.createdAt else System.currentTimeMillis()
                    )
                )
            }
        }
        return importedCount
    }
}

data class AdvanceAdjustedSaveResult(
    val customerId: Long,
    val adjustedFromAdvance: Double,
    val remainingAdvance: Double
)
