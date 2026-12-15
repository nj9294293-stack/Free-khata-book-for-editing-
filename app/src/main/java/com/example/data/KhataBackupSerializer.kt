package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class KhataBackupPayload(
    val version: Int = 5,
    val appName: String = "Studio Khata Book",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val customers: List<BackupCustomerRecord> = emptyList(),
    val advanceTransactions: List<BackupAdvanceRecord> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackupCustomerRecord(
    val serialNo: Int = 0,
    val name: String,
    val address: String = "",
    val mobile: String = "",
    val workType: String = "",
    val totalBill: Double = 0.0,
    val isMixingComplete: Boolean = false,
    val mixingCompletedAtMillis: Long? = null,
    val isDelivered: Boolean = false,
    val deliveredAtMillis: Long? = null,
    val deliveryMedium: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val payments: List<BackupPaymentRecord> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackupPaymentRecord(
    val amount: Double,
    val note: String = "",
    val paymentDateMillis: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupAdvanceRecord(
    val customerKey: String = "",
    val customerDisplayName: String,
    val amount: Double,
    val type: String = AdvanceTxType.DEPOSIT,
    val note: String = "",
    val linkedSerialNo: Int? = null,
    val transactionDateMillis: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

object KhataBackupSerializer {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(KhataBackupPayload::class.java).indent("  ")

    fun exportToJson(
        records: List<CustomerWithPayments>,
        advanceTransactions: List<AdvanceTransactionEntity>
    ): String {
        val payload = KhataBackupPayload(
            version = 5,
            appName = "Studio Khata Book",
            exportedAtMillis = System.currentTimeMillis(),
            customers = records.map { entry ->
                BackupCustomerRecord(
                    serialNo = entry.customer.serialNo,
                    name = entry.customer.name,
                    address = entry.customer.address,
                    mobile = entry.customer.mobile,
                    workType = entry.customer.workType,
                    totalBill = entry.customer.totalBill,
                    isMixingComplete = entry.customer.isMixingComplete,
                    mixingCompletedAtMillis = entry.customer.mixingCompletedAtMillis,
                    isDelivered = entry.customer.isDelivered,
                    deliveredAtMillis = entry.customer.deliveredAtMillis,
                    deliveryMedium = entry.customer.deliveryMedium,
                    notes = entry.customer.notes,
                    createdAt = entry.customer.createdAt,
                    payments = entry.sortedPayments.map { p ->
                        BackupPaymentRecord(
                            amount = p.amount,
                            note = p.note,
                            paymentDateMillis = p.paymentDateMillis,
                            createdAt = p.createdAt
                        )
                    }
                )
            },
            advanceTransactions = advanceTransactions.map { tx ->
                BackupAdvanceRecord(
                    customerKey = tx.customerKey,
                    customerDisplayName = tx.customerDisplayName,
                    amount = tx.amount,
                    type = tx.type,
                    note = tx.note,
                    linkedSerialNo = tx.linkedSerialNo,
                    transactionDateMillis = tx.transactionDateMillis,
                    createdAt = tx.createdAt
                )
            }
        )
        return adapter.toJson(payload)
    }

    fun parseBackupJson(rawJson: String): Result<KhataBackupPayload> {
        return runCatching {
            val trimmed = rawJson.trim()
            require(trimmed.isNotEmpty()) { "Backup file khali hai." }
            val parsed = adapter.fromJson(trimmed)
                ?: throw IllegalArgumentException("Backup JSON format sahi nahi hai.")
            require(parsed.customers.isNotEmpty() || parsed.advanceTransactions.isNotEmpty()) {
                "Is backup file mein koi grahak ya advance record nahi mila."
            }
            parsed
        }
    }
}
