package com.example.util

import com.example.data.CustomerWithPayments
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object KhataFormatters {

    val WORK_TYPE_PRESETS = listOf(
        "Wedding Video Editing",
        "Pre-Wedding Album",
        "Photo Mixing",
        "Reel / Invitation Edit",
        "Passport / Print",
        "Candid Photography",
        "Drone & Live Setup",
        "Flex / Banner Design"
    )

    val PAYMENT_MODE_PRESETS = listOf(
        "Cash",
        "UPI / PhonePe",
        "GPay",
        "Bank Transfer",
        "Part Payment"
    )

    val DELIVERY_MEDIUM_PRESETS = listOf(
        "Pendrive",
        "Hard Disk",
        "Customer Drive",
        "Google Drive / Link",
        "Album / Print"
    )

    /**
     * Formats amount using authentic Indian numbering system (e.g. ₹1,25,000 or ₹1,250.50).
     */
    fun formatInr(amount: Double): String {
        val isNegative = amount < -0.005
        val absVal = abs(amount)
        val roundedPaise = (absVal * 100.0).roundToLong()
        val whole = roundedPaise / 100L
        val paise = (roundedPaise % 100L).toInt()

        val wholeStr = formatIndianInteger(whole)
        val prefix = if (isNegative) "-₹" else "₹"
        return if (paise == 0) {
            "$prefix$wholeStr"
        } else {
            val paiseStr = paise.toString().padStart(2, '0')
            "$prefix$wholeStr.$paiseStr"
        }
    }

    private fun formatIndianInteger(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val grouped = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$grouped,$lastThree"
    }

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH)
        return sdf.format(Date(millis))
    }

    fun formatShortDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH)
        return sdf.format(Date(millis))
    }

    fun formatFileTimestamp(millis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyyMMdd_HHmm", Locale.ENGLISH)
        return sdf.format(Date(millis))
    }

    fun normalizeCustomerKey(name: String): String {
        return name.trim()
            .replace(Regex("\\s+"), " ")
            .lowercase(Locale.ROOT)
    }

    fun buildMixingSummaryText(
        isComplete: Boolean,
        completedAtMillis: Long?
    ): String {
        if (!isComplete) return "Pending"
        return if (completedAtMillis != null && completedAtMillis > 0L) {
            "Complete (${formatDate(completedAtMillis)})"
        } else {
            "Complete"
        }
    }

    fun buildDeliverySummaryText(
        isDelivered: Boolean,
        deliveryMedium: String,
        deliveredAtMillis: Long?
    ): String {
        if (!isDelivered) return "Nahi (Baki Deni Hai)"
        val details = buildList {
            if (deliveredAtMillis != null && deliveredAtMillis > 0L) add(formatDate(deliveredAtMillis))
            if (deliveryMedium.isNotBlank()) add(deliveryMedium.trim())
        }
        return if (details.isEmpty()) "Haan" else "Haan (${details.joinToString(" • ")})"
    }

    fun buildWhatsAppReminderMessage(record: CustomerWithPayments): String {
        val c = record.customer
        val bill = formatInr(c.totalBill)
        val paid = formatInr(record.totalPaid)
        val due = formatInr(record.remainingDue)
        val mixingText = buildMixingSummaryText(c.isMixingComplete, c.mixingCompletedAtMillis)
        val deliveryText = buildDeliverySummaryText(c.isDelivered, c.deliveryMedium, c.deliveredAtMillis)
        val lastPayment = record.sortedPayments.firstOrNull()
        val lastPaymentLine = if (lastPayment != null) {
            "\nAakhiri Jama: ${formatInr(lastPayment.amount)} (${formatDate(lastPayment.paymentDateMillis)})"
        } else {
            ""
        }
        val addressLine = if (c.address.isNotBlank()) "\nPata: ${c.address}" else ""

        return if (record.isPaid) {
            buildString {
                append("Namaste ${c.name} ji,\n\n")
                append("*Studio Khata Book - Payment Summary*\n")
                append("S. No.: #${c.serialNo}\n")
                append("Entry Tareekh: ${formatDate(c.createdAt)}\n")
                append("Naam: ${c.name}")
                append(addressLine)
                append("\nKaam: ${c.workType}\n")
                append("Mixing Status: $mixingText\n")
                append("De Diya: $deliveryText\n")
                append("Kul Bill: $bill\n")
                append("Kul Jama: $paid\n")
                append("Baki Raqam: ₹0 (Clear / Jama)")
                append(lastPaymentLine)
                append("\n\nAapka poora payment mil gaya hai. Dhanyavaad!")
            }
        } else {
            buildString {
                append("Namaste ${c.name} ji,\n\n")
                append("*Studio Khata Book - Hisab / Payment Reminder*\n")
                append("S. No.: #${c.serialNo}\n")
                append("Entry Tareekh: ${formatDate(c.createdAt)}\n")
                append("Naam: ${c.name}")
                append(addressLine)
                append("\nKaam: ${c.workType}\n")
                append("Mixing Status: $mixingText\n")
                append("De Diya: $deliveryText\n")
                append("Kul Bill: $bill\n")
                append("Ab Tak Jama: $paid\n")
                append("*Baki Raqam: $due*")
                append(lastPaymentLine)
                append("\n\nKripya baki payment jaldi jama karne ki kripa karein. Dhanyavaad!")
            }
        }
    }
}
