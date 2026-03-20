package com.accessbank.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accessbank.model.TextSize
import com.accessbank.ui.components.AccessibilityToggleRow
import com.accessbank.viewmodel.AccessibilityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessibilityScreen(
    onBack: () -> Unit,
    viewModel: AccessibilityViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accessibility", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                actions = {
                    AssistChip(
                        onClick = {},
                        label = { Text("PWD mode", style = MaterialTheme.typography.labelSmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {

            // --- Voice Assistant ---
            item {
                SectionHeader("Voice assistant")
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Voice commands",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "Say \"Check balance\", \"Pay bill\", \"Send ₹500 to Sneha\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.voiceAssistantEnabled,
                                onCheckedChange = viewModel::setVoiceEnabled,
                                modifier = Modifier.semantics { contentDescription = "Voice assistant toggle" }
                            )
                        }
                    }
                }
            }

            // --- Display ---
            item { Spacer(Modifier.height(4.dp)) }
            item { SectionHeader("Display") }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        0.5.dp, MaterialTheme.colorScheme.outline.copy(0.2f)
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        // Text size
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Text size",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextSize.values().forEach { size ->
                                    val isActive = state.textSize == size
                                    val label = when (size) {
                                        TextSize.SMALL -> "A"
                                        TextSize.MEDIUM -> "A"
                                        TextSize.LARGE -> "A"
                                    }
                                    val fontSize = when (size) {
                                        TextSize.SMALL -> MaterialTheme.typography.labelSmall.fontSize
                                        TextSize.MEDIUM -> MaterialTheme.typography.labelMedium.fontSize
                                        TextSize.LARGE -> MaterialTheme.typography.labelLarge.fontSize
                                    }
                                    FilledTonalButton(
                                        onClick = { viewModel.setTextSize(size) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .semantics { contentDescription = "${size.name} text size" },
                                        contentPadding = PaddingValues(0.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = if (isActive) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (isActive) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Text(label, fontSize = fontSize, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(0.1f))
                        AccessibilityToggleRow(
                            label = "High contrast",
                            description = "Increases text and border visibility",
                            checked = state.highContrast,
                            onCheckedChange = viewModel::setHighContrast
                        )
                        AccessibilityToggleRow(
                            label = "Reduce motion",
                            description = "Limits animations and transitions",
                            checked = state.reduceMotion,
                            onCheckedChange = viewModel::setReduceMotion
                        )
                    }
                }
            }

            // --- Input ---
            item { Spacer(Modifier.height(4.dp)) }
            item { SectionHeader("Input & interaction") }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        0.5.dp, MaterialTheme.colorScheme.outline.copy(0.2f)
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        AccessibilityToggleRow(
                            label = "One-tap confirm",
                            description = "Skip double-tap for all actions",
                            checked = state.oneTapConfirm,
                            onCheckedChange = viewModel::setOneTapConfirm
                        )
                        AccessibilityToggleRow(
                            label = "Large tap targets",
                            description = "Bigger buttons, easier for motor impairment",
                            checked = state.largeTapTargets,
                            onCheckedChange = viewModel::setLargeTapTargets
                        )
                        AccessibilityToggleRow(
                            label = "Screen reader",
                            description = "Audio feedback on every tap",
                            checked = state.screenReader,
                            onCheckedChange = viewModel::setScreenReader
                        )
                    }
                }
            }

            // --- Language ---
            item { Spacer(Modifier.height(4.dp)) }
            item { SectionHeader("Language") }

            item {
                val languages = listOf("en" to "English", "hi" to "Hindi", "or" to "Odia", "bn" to "Bengali")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Voice language",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            languages.forEach { (code, name) ->
                                val isSelected = state.preferredLanguage == code
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.setLanguage(code) },
                                    label = { Text(name, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.semantics { contentDescription = "$name language option" }
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = androidx.compose.ui.unit.TextUnit(1f, androidx.compose.ui.unit.TextUnitType.Sp),
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
    )
}
