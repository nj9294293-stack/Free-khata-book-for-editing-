package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.KhataSummary
import com.example.ui.theme.KpiAmountTextStyle
import com.example.ui.theme.LocalKhataSemanticColors
import com.example.util.KhataFormatters

@Composable
fun StudioBannerHeader(
    onBackupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_studio_banner_1797321744380),
            contentDescription = stringResource(id = R.string.cd_studio_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            semantic.bannerOverlayStart,
                            semantic.bannerOverlayEnd
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.app_full_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = R.string.studio_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            FilledTonalButton(
                onClick = onBackupClick,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_backup_sheet_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color.White.copy(alpha = 0.18f),
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Backup,
                    contentDescription = stringResource(id = R.string.cd_backup_button),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Backup",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun SummaryKpiSection(
    summary: KhataSummary,
    onAddAdvanceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current
    val hasDue = summary.totalDue > 0.005

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 600.dp

            val kulBillCard: @Composable (Modifier) -> Unit = { mod ->
                KpiStatCard(
                    label = stringResource(id = R.string.kpi_kul_bill),
                    value = KhataFormatters.formatInr(summary.totalBill),
                    subtitle = "Total Amount",
                    icon = Icons.Rounded.ReceiptLong,
                    accentColor = semantic.billIndigo,
                    containerTint = semantic.billIndigoContainer,
                    testTag = "kpi_kul_bill_card",
                    modifier = mod
                )
            }
            val kulJamaCard: @Composable (Modifier) -> Unit = { mod ->
                KpiStatCard(
                    label = stringResource(id = R.string.kpi_kul_jama),
                    value = KhataFormatters.formatInr(summary.totalPaid),
                    subtitle = "Total Received",
                    icon = Icons.Rounded.CheckCircle,
                    accentColor = semantic.paidGreen,
                    containerTint = semantic.paidGreenContainer,
                    testTag = "kpi_kul_jama_card",
                    modifier = mod
                )
            }
            val kulBakiCard: @Composable (Modifier) -> Unit = { mod ->
                KpiStatCard(
                    label = stringResource(id = R.string.kpi_kul_baki),
                    value = KhataFormatters.formatInr(summary.totalDue),
                    subtitle = if (hasDue) "${summary.pendingCustomersCount} kaam baki" else "Sabhi clear!",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accentColor = if (hasDue) semantic.dueRed else semantic.paidGreen,
                    containerTint = if (hasDue) semantic.dueRedContainer else semantic.paidGreenContainer,
                    testTag = "kpi_kul_baki_card",
                    modifier = mod
                )
            }
            val kulGrahakCard: @Composable (Modifier) -> Unit = { mod ->
                KpiStatCard(
                    label = stringResource(id = R.string.kpi_kul_grahak),
                    value = summary.totalCustomers.toString(),
                    subtitle = "${summary.mixingCompleteCount} Mix • ${summary.deliveredCount}/${summary.totalEntries} De Diya",
                    icon = Icons.Rounded.Groups,
                    accentColor = semantic.customerGold,
                    containerTint = semantic.customerGoldContainer,
                    testTag = "kpi_kul_grahak_card",
                    modifier = mod
                )
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    kulBillCard(Modifier.weight(1f))
                    kulJamaCard(Modifier.weight(1f))
                    kulBakiCard(Modifier.weight(1f))
                    kulGrahakCard(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        kulBillCard(Modifier.weight(1f))
                        kulJamaCard(Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        kulBakiCard(Modifier.weight(1f))
                        kulGrahakCard(Modifier.weight(1f))
                    }
                }
            }
        }

        // Kul Bacha Advance (Customer Advance Wallet) Highlight Strip
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("kpi_kul_advance_card"),
            shape = RoundedCornerShape(18.dp),
            color = semantic.customerGoldContainer,
            border = BorderStroke(1.dp, semantic.customerGold.copy(alpha = 0.35f)),
            tonalElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Savings,
                            contentDescription = null,
                            tint = semantic.customerGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(id = R.string.kpi_kul_advance),
                            style = MaterialTheme.typography.labelMedium,
                            color = semantic.customerGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = KhataFormatters.formatInr(summary.totalRemainingAdvance),
                            style = KpiAmountTextStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (summary.activeWalletCustomersCount > 0) {
                                "${summary.activeWalletCustomersCount} grahak wallet mein advance bacha hai"
                            } else {
                                "2-3 mixings ke liye advance jama karein"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                FilledTonalButton(
                    onClick = onAddAdvanceClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("header_advance_jodein_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(id = R.string.action_advance_jodein),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    label: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    containerTint: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(containerTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = KpiAmountTextStyle,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
