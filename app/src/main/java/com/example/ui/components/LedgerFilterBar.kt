package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.KhataSummary
import com.example.ui.LedgerFilter
import com.example.ui.LedgerSort
import com.example.ui.LedgerViewMode
import com.example.ui.theme.LocalKhataSemanticColors

@Composable
fun LedgerSearchAndFilterBar(
    viewMode: LedgerViewMode,
    searchQuery: String,
    activeFilter: LedgerFilter,
    sortOption: LedgerSort,
    summary: KhataSummary,
    onViewModeSelected: (LedgerViewMode) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (LedgerFilter) -> Unit,
    onSortSelected: (LedgerSort) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // View Switcher: Serial / All Entries vs Customer Folders
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ViewModeTab(
                    label = "${stringResource(id = R.string.view_all_entries)} (${summary.totalEntries})",
                    icon = Icons.Rounded.ViewList,
                    selected = viewMode == LedgerViewMode.ALL_ENTRIES,
                    onClick = { onViewModeSelected(LedgerViewMode.ALL_ENTRIES) },
                    testTag = "view_mode_all_entries",
                    modifier = Modifier.weight(1f)
                )
                ViewModeTab(
                    label = "${stringResource(id = R.string.view_customer_folders)} (${summary.totalCustomers})",
                    icon = Icons.Rounded.FolderSpecial,
                    selected = viewMode == LedgerViewMode.CUSTOMER_FOLDERS,
                    onClick = { onViewModeSelected(LedgerViewMode.CUSTOMER_FOLDERS) },
                    testTag = "view_mode_customer_folders",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Fast Search Bar (matches Serial No., Name, Address, Mobile, Work)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_customers_input"),
            placeholder = {
                Text(
                    text = stringResource(id = R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.testTag("clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.cd_clear_search)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )

        // 4 Filter Chips + Sort Dropdown
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = activeFilter == LedgerFilter.ALL,
                onClick = { onFilterSelected(LedgerFilter.ALL) },
                modifier = Modifier.testTag("filter_all_chip"),
                label = { Text("${stringResource(id = R.string.filter_all)} (${summary.totalEntries})") },
                leadingIcon = if (activeFilter == LedgerFilter.ALL) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )

            FilterChip(
                selected = activeFilter == LedgerFilter.PENDING,
                onClick = { onFilterSelected(LedgerFilter.PENDING) },
                modifier = Modifier.testTag("filter_pending_chip"),
                label = { Text("${stringResource(id = R.string.filter_pending)} (${summary.pendingCustomersCount})") },
                leadingIcon = if (activeFilter == LedgerFilter.PENDING) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.dueRedContainer,
                    selectedLabelColor = semantic.dueRed,
                    selectedLeadingIconColor = semantic.dueRed
                )
            )

            FilterChip(
                selected = activeFilter == LedgerFilter.PAID,
                onClick = { onFilterSelected(LedgerFilter.PAID) },
                modifier = Modifier.testTag("filter_paid_chip"),
                label = { Text("${stringResource(id = R.string.filter_paid)} (${summary.paidCustomersCount})") },
                leadingIcon = if (activeFilter == LedgerFilter.PAID) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.paidGreenContainer,
                    selectedLabelColor = semantic.paidGreen,
                    selectedLeadingIconColor = semantic.paidGreen
                )
            )

            FilterChip(
                selected = activeFilter == LedgerFilter.MIXING_COMPLETE,
                onClick = { onFilterSelected(LedgerFilter.MIXING_COMPLETE) },
                modifier = Modifier.testTag("filter_mixing_complete_chip"),
                label = { Text("${stringResource(id = R.string.filter_mixing_complete)} (${summary.mixingCompleteCount})") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.whatsappTealContainer,
                    selectedLabelColor = semantic.whatsappTeal,
                    selectedLeadingIconColor = semantic.whatsappTeal
                )
            )

            FilterChip(
                selected = activeFilter == LedgerFilter.DELIVERED,
                onClick = { onFilterSelected(LedgerFilter.DELIVERED) },
                modifier = Modifier.testTag("filter_delivered_chip"),
                label = { Text("${stringResource(id = R.string.filter_delivered)} (${summary.deliveredCount})") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Usb,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.paidGreenContainer,
                    selectedLabelColor = semantic.paidGreen,
                    selectedLeadingIconColor = semantic.paidGreen
                )
            )

            FilterChip(
                selected = activeFilter == LedgerFilter.NOT_DELIVERED,
                onClick = { onFilterSelected(LedgerFilter.NOT_DELIVERED) },
                modifier = Modifier.testTag("filter_not_delivered_chip"),
                label = { Text("${stringResource(id = R.string.filter_not_delivered)} (${summary.notDeliveredCount})") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.partialAmberContainer,
                    selectedLabelColor = semantic.partialAmber,
                    selectedLeadingIconColor = semantic.partialAmber
                )
            )

            Box {
                FilterChip(
                    selected = sortOption != LedgerSort.SERIAL_DESC,
                    onClick = { sortMenuExpanded = true },
                    modifier = Modifier.testTag("sort_options_chip"),
                    label = { Text(sortOption.label) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    LedgerSort.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                onSortSelected(option)
                                sortMenuExpanded = false
                            },
                            trailingIcon = if (option == sortOption) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewModeTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
