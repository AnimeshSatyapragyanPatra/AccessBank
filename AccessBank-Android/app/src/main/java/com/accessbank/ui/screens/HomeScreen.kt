package com.accessbank.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accessbank.service.VoiceState
import com.accessbank.ui.components.*
import com.accessbank.viewmodel.AccessibilityViewModel
import com.accessbank.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToAccessibility: () -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToBills: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
    accessibilityViewModel: AccessibilityViewModel = hiltViewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val accessState by accessibilityViewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Good morning,",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "AccessBank",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToAccessibility,
                        modifier = Modifier
                            .size(if (accessState.largeTapTargets) 52.dp else 40.dp)
                            .semantics { contentDescription = "Open accessibility settings" }
                    ) {
                        Icon(
                            Icons.Default.Accessibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (accessState.voiceAssistantEnabled) {
                VoiceButton(
                    voiceState = uiState.voiceState,
                    onStart = homeViewModel::startVoice,
                    onStop = homeViewModel::stopVoice,
                    minTapSize = if (accessState.largeTapTargets) 72.dp else 56.dp
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Balance card
            item {
                if (uiState.isLoading) {
                    Card(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else {
                    BalanceCard(
                        accountNumber = uiState.account?.accountNumber ?: "XXXX",
                        balance = uiState.account?.balance ?: 0.0
                    )
                }
            }

            // Voice confirmation banner
            if (uiState.voiceConfirmationText != null) {
                item {
                    VoiceConfirmationBanner(text = uiState.voiceConfirmationText!!)
                }
            }

            // Voice state indicator
            if (uiState.voiceState is VoiceState.Listening) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Listening... speak your command",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Quick actions
            item {
                Text(
                    "Quick actions",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        label = "Voice pay",
                        icon = { Icon(Icons.Default.Mic, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)) },
                        onClick = homeViewModel::startVoice,
                        largeTapTargets = accessState.largeTapTargets,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Transfer",
                        icon = { Icon(Icons.Default.SwapHoriz, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp)) },
                        onClick = { /* open transfer */ },
                        largeTapTargets = accessState.largeTapTargets,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Bills",
                        icon = { Icon(Icons.Default.Receipt, null, tint = MaterialTheme.colorScheme.tertiary ?: MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)) },
                        onClick = onNavigateToBills,
                        largeTapTargets = accessState.largeTapTargets,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "History",
                        icon = { Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp)) },
                        onClick = onNavigateToTransactions,
                        largeTapTargets = accessState.largeTapTargets,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent transactions header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent transactions",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onNavigateToTransactions) {
                        Text("See all")
                    }
                }
            }

            // Transactions
            if (uiState.transactions.isEmpty() && !uiState.isLoading) {
                item {
                    Text(
                        "No transactions yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            } else {
                items(uiState.transactions.take(5)) { txn ->
                    TransactionRow(
                        transaction = txn,
                        largeTapTargets = accessState.largeTapTargets
                    )
                }
            }
        }
    }

    // Error snackbar
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            homeViewModel.dismissError()
        }
        Snackbar(modifier = Modifier.padding(16.dp)) {
            Text(error)
        }
    }

    // Transfer success dialog
    uiState.transferResult?.let { result ->
        AlertDialog(
            onDismissRequest = homeViewModel::dismissTransferResult,
            title = { Text("Transfer complete") },
            text = { Text(result) },
            confirmButton = {
                TextButton(onClick = homeViewModel::dismissTransferResult) { Text("OK") }
            }
        )
    }
}
