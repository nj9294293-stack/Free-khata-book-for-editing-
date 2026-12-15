package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.KhataSummary
import com.example.ui.LedgerFilter
import com.example.ui.LedgerSort
import com.example.ui.theme.LocalKhataSemanticColors

@Composable
fun LedgerSearchAndFilterBar(
    searchQuery: String,
    activeFilter: LedgerFilter,
    sortOption: LedgerSort,
    summary: KhataSummary,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (LedgerFilter) -> Unit,
    onSortSelected: (LedgerSort) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKhataSemanticColors.current
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_customers_input"),
            placeholder = {
                Text(
                    text = stringResource(id = R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium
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

        Spacer(modifier = Modifier.height(10.dp))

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
                label = { Text("${stringResource(id = R.string.filter_all)} (${summary.totalCustomers})") },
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

            Box {
                FilterChip(
                    selected = sortOption != LedgerSort.NEWEST,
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
