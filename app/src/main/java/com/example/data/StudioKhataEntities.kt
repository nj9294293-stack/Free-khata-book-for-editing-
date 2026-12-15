package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serialNo: Int = 1,
    val name: String,
    val address: String = "",
    val mobile: String,
    val workType: String,
    val totalBill: Double,
    val isMixingComplete: Boolean = false,
    val mixingCompletedAtMillis: Long? = null,
    val isDelivered: Boolean = false,
    val deliveredAtMillis: Long? = null,
    val deliveryMedium: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["customerId"])]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val amount: Double,
    val note: String = "",
    val paymentDateMillis: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

object AdvanceTxType {
    const val DEPOSIT = "DEPOSIT"
    const val DEDUCTION = "DEDUCTION"
}

@Entity(
    tableName = "advance_transactions",
    indices = [Index(value = ["customerKey"])]
)
data class AdvanceTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerKey: String,
    val customerDisplayName: String,
    val amount: Double,
    val type: String = AdvanceTxType.DEPOSIT,
    val note: String = "",
    val linkedCustomerId: Long? = null,
    val linkedSerialNo: Int? = null,
    val transactionDateMillis: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomerWithPayments(
    @Embedded val customer: CustomerEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "customerId"
    )
    val payments: List<PaymentEntity>
) {
    val sortedPayments: List<PaymentEntity>
        get() = payments.sortedWith(
            compareByDescending<PaymentEntity> { it.paymentDateMillis }
                .thenByDescending { it.createdAt }
        )

    val totalPaid: Double
        get() = payments.sumOf { it.amount }

    val remainingDue: Double
        get() = (customer.totalBill - totalPaid).coerceAtLeast(0.0)

    val isPaid: Boolean
        get() = remainingDue <= 0.005

    val isPartiallyPaid: Boolean
        get() = !isPaid && totalPaid > 0.005

    val paymentProgress: Float
        get() = if (customer.totalBill <= 0.0) {
            1f
        } else {
            (totalPaid / customer.totalBill).toFloat().coerceIn(0f, 1f)
        }
}
