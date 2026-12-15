package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class KhataBackupPayload(
    val version: Int = 1,
    val appName: String = "Studio Khata Book",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val customers: List<BackupCustomerRecord> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackupCustomerRecord(
    val name: String,
    val mobile: String = "",
    val workType: String = "",
    val totalBill: Double = 0.0,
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

object KhataBackupSerializer {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(KhataBackupPayload::class.java).indent("  ")

    fun exportToJson(records: List<CustomerWithPayments>): String {
        val payload = KhataBackupPayload(
            version = 1,
            appName = "Studio Khata Book",
            exportedAtMillis = System.currentTimeMillis(),
            customers = records.map { entry ->
                BackupCustomerRecord(
                    name = entry.customer.name,
                    mobile = entry.customer.mobile,
                    workType = entry.customer.workType,
                    totalBill = entry.customer.totalBill,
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
            require(parsed.customers.isNotEmpty()) { "Is backup file mein koi grahak record nahi mila." }
            parsed
        }
    }
}
