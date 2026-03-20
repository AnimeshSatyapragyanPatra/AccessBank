package com.accessbank.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accessbank.model.TransactionCategory
import com.accessbank.repository.Result
import com.accessbank.ui.components.TransactionRow
import com.accessbank.viewmodel.AccessibilityViewModel
import com.accessbank.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    onBack: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
    accessibilityViewModel: AccessibilityViewModel = hiltViewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val accessState by accessibilityViewModel.state.collectAsState()
    var selectedFilter by remember { mutableStateOf<TransactionCategory?>(null) }
    var showFilterMenu by remember { mutableStateOf(false) }

    val filtered = if (selectedFilter == null) uiState.transactions
    else uiState.transactions.filter { it.category == selectedFilter }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction history", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { showFilterMenu = true }) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filter transactions")
                        }
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("All") },
                                onClick = { selectedFilter = null; showFilterMenu = false }
                            )
                            TransactionCategory.values().forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }) },
                                    onClick = { selectedFilter = cat; showFilterMenu = false }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No transactions found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                item {
                    Text(
                        "${filtered.size} transaction${if (filtered.size != 1) "s" else ""}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                items(filtered, key = { it.id.ifBlank { it.hashCode().toString() } }) { txn ->
                    TransactionRow(
                        transaction = txn,
                        largeTapTargets = accessState.largeTapTargets
                    )
                }
            }
        }
    }
}
