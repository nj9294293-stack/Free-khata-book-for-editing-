package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomerEntity
import com.example.data.CustomerWithPayments
import com.example.ui.theme.AmountTextStyle
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters

@Composable
fun MixingStatusBadge(
    isComplete: Boolean,
    completedAtMillis: Long? = null,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current
    val fgColor = if (isComplete) semantic.whatsappTeal else semantic.partialAmber
    val bgColor = if (isComplete) semantic.whatsappTealContainer else semantic.partialAmberContainer
    val label = if (isComplete) {
        if (completedAtMillis != null && completedAtMillis > 0L) {
            "✓ Mixing Complete • ${KhataFormatters.formatDate(completedAtMillis)}"
        } else {
            "✓ ${stringResource(id = R.string.label_mixing_complete)}"
        }
    } else {
        stringResource(id = R.string.label_mixing_pending)
    }

    Surface(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isComplete) Icons.Rounded.TaskAlt else Icons.Rounded.PendingActions,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SerialNumberTag(
    serialNo: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Text(
            text = "#$serialNo",
            style = AmountTextStyle.copy(fontSize = 13.sp),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun DeliveryStatusBadge(
    customer: CustomerEntity,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current
    val isDelivered = customer.isDelivered
    val fgColor = if (isDelivered) semantic.paidGreen else semantic.billIndigo
    val bgColor = if (isDelivered) semantic.paidGreenContainer else semantic.billIndigoContainer

    val label = if (isDelivered) {
        val datePart = customer.deliveredAtMillis?.takeIf { it > 0L }?.let { KhataFormatters.formatDate(it) }
        val mediumPart = customer.deliveryMedium.trim().takeIf { it.isNotEmpty() }
        when {
            datePart != null && mediumPart != null -> "✓ De Diya • $datePart ($mediumPart)"
            datePart != null -> "✓ De Diya • $datePart"
            mediumPart != null -> "✓ De Diya ($mediumPart)"
            else -> "✓ De Diya"
        }
    } else {
        stringResource(id = R.string.action_de_diya)
    }

    Surface(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isDelivered) Icons.Rounded.CheckCircle else Icons.Rounded.Usb,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerLedgerCard(
    record: CustomerWithPayments,
    onCardClick: () -> Unit,
    onToggleMixingClick: () -> Unit,
    onDeliveryClick: () -> Unit,
    onJamaKareinClick: () -> Unit,
    onCopyWhatsAppClick: () -> Unit,
    onShareWhatsAppClick: () -> Unit,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current
    val customer = record.customer

    val statusColor: Color
    val statusBg: Color
    val statusLabel: String
    when {
        record.isPaid -> {
            statusColor = semantic.paidGreen
            statusBg = semantic.paidGreenContainer
            statusLabel = stringResource(id = R.string.status_paid)
        }
        record.isPartiallyPaid -> {
            statusColor = semantic.partialAmber
            statusBg = semantic.partialAmberContainer
            statusLabel = stringResource(id = R.string.status_partial)
        }
        else -> {
            statusColor = semantic.dueRed
            statusBg = semantic.dueRedContainer
            statusLabel = stringResource(id = R.string.status_pending)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onCardClick)
            .testTag("customer_card_${customer.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (record.isPaid) MaterialTheme.colorScheme.outlineVariant else statusColor.copy(alpha = 0.25f)
        ),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row: Serial No., Name/Mobile/Address, Payment Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                SerialNumberTag(serialNo = customer.serialNo)

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customer.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (customer.address.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = customer.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (customer.mobile.isNotBlank()) customer.mobile else "Mobile nahi diya",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (customer.mobile.isNotBlank()) {
                            IconButton(
                                onClick = onCallClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("call_customer_button_${customer.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = stringResource(id = R.string.cd_call_customer),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusBg
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Work / Service + Entry Date Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MovieCreation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = customer.workType,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = KhataFormatters.formatDate(customer.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mixing Complete & Delivery ("De Diya") status badges with dates
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MixingStatusBadge(
                    isComplete = customer.isMixingComplete,
                    completedAtMillis = customer.mixingCompletedAtMillis,
                    onClick = onToggleMixingClick,
                    testTag = "mixing_badge_${customer.id}"
                )
                DeliveryStatusBadge(
                    customer = customer,
                    onClick = onDeliveryClick,
                    testTag = "de_diya_button_${customer.id}"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3-Column Financial Breakdown
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        AmountColumn(
                            title = "Kul Bill",
                            amount = KhataFormatters.formatInr(customer.totalBill),
                            amountColor = semantic.billIndigo,
                            modifier = Modifier.weight(1f)
                        )
                        AmountColumn(
                            title = "Jama (${record.payments.size})",
                            amount = KhataFormatters.formatInr(record.totalPaid),
                            amountColor = semantic.paidGreen,
                            modifier = Modifier.weight(1f),
                            alignment = Alignment.CenterHorizontally
                        )
                        AmountColumn(
                            title = "Baki",
                            amount = KhataFormatters.formatInr(record.remainingDue),
                            amountColor = statusColor,
                            modifier = Modifier.weight(1f),
                            alignment = Alignment.End
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { record.paymentProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (record.isPaid) semantic.paidGreen else statusColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row (all >= 48.dp touch target)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onJamaKareinClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("jama_karein_button_${customer.id}"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = if (record.isPaid) {
                        ButtonDefaults.buttonColors(
                            containerColor = semantic.paidGreenContainer,
                            contentColor = semantic.paidGreen
                        )
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                ) {
                    Icon(
                        imageVector = if (record.isPaid) Icons.Rounded.CheckCircle else Icons.Rounded.AddCard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (record.isPaid) "Jama (+)" else stringResource(id = R.string.action_jama_karein),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onCopyWhatsAppClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("whatsapp_copy_button_${customer.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, semantic.whatsappTeal.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = semantic.whatsappTeal
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.action_whatsapp_copy),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = semantic.whatsappTealContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onShareWhatsAppClick,
                        modifier = Modifier.testTag("whatsapp_share_button_${customer.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(id = R.string.cd_share_reminder),
                            tint = semantic.whatsappTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerLedgerTableHeader(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "S. No.",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(0.65f)
            )
            Text(
                text = "Grahak, Pata & Mobile",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1.7f)
            )
            Text(
                text = "Kaam & Mixing",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1.6f)
            )
            Text(
                text = "Kul Bill",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f)
            )
            Text(
                text = "Jama",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f)
            )
            Text(
                text = "Baki",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f)
            )
            Text(
                text = "Action",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1.7f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerLedgerTableRow(
    record: CustomerWithPayments,
    onRowClick: () -> Unit,
    onToggleMixingClick: () -> Unit,
    onDeliveryClick: () -> Unit,
    onJamaKareinClick: () -> Unit,
    onCopyWhatsAppClick: () -> Unit,
    onShareWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current
    val customer = record.customer
    val dueColor = when {
        record.isPaid -> semantic.paidGreen
        record.isPartiallyPaid -> semantic.partialAmber
        else -> semantic.dueRed
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onRowClick)
            .testTag("customer_table_row_${customer.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(0.65f)) {
                SerialNumberTag(serialNo = customer.serialNo)
            }

            Column(modifier = Modifier.weight(1.7f)) {
                Text(
                    text = customer.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = listOfNotNull(
                    customer.address.takeIf { it.isNotBlank() },
                    customer.mobile.takeIf { it.isNotBlank() }
                ).joinToString(" • ").ifEmpty { "—" }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Entry: ${KhataFormatters.formatDate(customer.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.weight(1.6f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = customer.workType,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MixingStatusBadge(
                        isComplete = customer.isMixingComplete,
                        completedAtMillis = customer.mixingCompletedAtMillis,
                        onClick = onToggleMixingClick,
                        testTag = "mixing_table_badge_${customer.id}"
                    )
                    DeliveryStatusBadge(
                        customer = customer,
                        onClick = onDeliveryClick,
                        testTag = "de_diya_table_button_${customer.id}"
                    )
                }
            }

            Text(
                text = KhataFormatters.formatInr(customer.totalBill),
                style = AmountTextStyle.copy(fontSize = 14.sp),
                color = semantic.billIndigo,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f)
            )

            Text(
                text = KhataFormatters.formatInr(record.totalPaid),
                style = AmountTextStyle.copy(fontSize = 14.sp),
                color = semantic.paidGreen,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f)
            )

            Text(
                text = if (record.isPaid) "Clear" else KhataFormatters.formatInr(record.remainingDue),
                style = AmountTextStyle.copy(fontSize = 14.sp),
                color = dueColor,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f)
            )

            Row(
                modifier = Modifier.weight(1.7f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onJamaKareinClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("jama_karein_table_button_${customer.id}"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.action_jama_karein),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onCopyWhatsAppClick,
                    modifier = Modifier.testTag("whatsapp_copy_table_button_${customer.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(id = R.string.action_whatsapp_copy),
                        tint = semantic.whatsappTeal
                    )
                }
                IconButton(
                    onClick = onShareWhatsAppClick,
                    modifier = Modifier.testTag("whatsapp_share_table_button_${customer.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(id = R.string.cd_share_reminder),
                        tint = semantic.whatsappTeal
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
internal fun AmountColumn(
    title: String,
    amount: String,
    amountColor: Color,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = amount,
            style = AmountTextStyle,
            color = amountColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptyKhataIllustrationCard(
    onAddFirstCustomer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_khata_1797321744720),
                contentDescription = stringResource(id = R.string.cd_empty_khata),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(id = R.string.empty_ledger_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.empty_ledger_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onAddFirstCustomer,
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_add_first_customer_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pehli Entry Jodein",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun EmptySearchResultsCard(
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.empty_search_title),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.empty_search_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = onResetFilters,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("reset_search_filters_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Filter Reset Karein")
            }
        }
    }
}
