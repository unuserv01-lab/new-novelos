package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.BudgetLedgerEntity
import com.example.data.local.NovelOsSettings
import com.example.data.model.ImageProviderOption
import com.example.data.model.TextProviderOption
import com.example.data.model.TtsProviderOption
import com.example.data.model.VideoProviderOption
import com.example.domain.SecretRedactor
import com.example.ui.components.EditorialCard
import com.example.ui.components.HonestLimitsPanel
import com.example.ui.components.SectionOverline
import com.example.ui.components.StatusTag
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOchre
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonRust
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageEmerald
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: NovelOsSettings,
    budgetLedger: List<BudgetLedgerEntity>,
    onUpdateTextProvider: (TextProviderOption) -> Unit,
    onUpdateImageProvider: (ImageProviderOption) -> Unit,
    onUpdateTtsProvider: (TtsProviderOption) -> Unit,
    onUpdateBudgetLimit: (Double) -> Unit,
    onUpdateMaxRegen: (Int) -> Unit,
    onSaveGeminiKey: (String) -> Unit,
    onSaveOpenRouterKey: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var budgetInput by remember(settings.budgetLimitUsd) {
        mutableStateOf(String.format(Locale.US, "%.2f", settings.budgetLimitUsd))
    }
    var geminiInput by remember { mutableStateOf("") }
    var openRouterInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("SAFETY GATES & PROVIDERS", style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                Text("Studio Settings", style = MaterialTheme.typography.headlineLarge, color = BoneWhite)
            }
        }

        item {
            HonestLimitsPanel(initiallyExpanded = true)
        }

        // BudgetGuard & Max Regen
        item {
            EditorialCard {
                SectionOverline("BudgetGuard & Regeneration", "Default $0.00")
                Spacer(Modifier.height(8.dp))
                Text(
                    "NovelOS reserves estimated cost BEFORE calling any paid provider. Exceeding this cap pauses the episode (paused_budget) without losing passed panels.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedParchment
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = budgetInput,
                        onValueChange = { budgetInput = it },
                        label = { Text("Budget Limit (USD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = budgetInput.toDoubleOrNull() ?: 0.0
                            onUpdateBudgetLimit(parsed)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("save_budget_limit_button")
                    ) {
                        Text("Apply", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Max Regen per Panel/Shot: ${settings.maxRegenAttempts}", style = MaterialTheme.typography.bodyMedium, color = BoneWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onUpdateMaxRegen((settings.maxRegenAttempts - 1).coerceAtLeast(1)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("-", color = BoneWhite) }
                        OutlinedButton(
                            onClick = { onUpdateMaxRegen((settings.maxRegenAttempts + 1).coerceAtMost(10)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("+", color = AntiqueGold) }
                    }
                }
            }
        }

        // Image Provider Selection
        item {
            EditorialCard {
                SectionOverline("Image Generation Provider", "Mock-first")
                Spacer(Modifier.height(8.dp))
                ImageProviderOption.entries.forEach { option ->
                    ProviderOptionRow(
                        label = option.label,
                        badge = if (option.isMock) "MOCK ($0.00)" else "NOT LIVE-VERIFIED",
                        badgeFg = if (option.isMock) SageEmerald else AmberOchre,
                        badgeBg = if (option.isMock) SageContainer else AmberContainer,
                        selected = settings.imageProvider == option,
                        onClick = { onUpdateImageProvider(option) }
                    )
                }
            }
        }

        // Text Provider Selection
        item {
            EditorialCard {
                SectionOverline("Script / Text Provider", "Mock-first")
                Spacer(Modifier.height(8.dp))
                TextProviderOption.entries.forEach { option ->
                    ProviderOptionRow(
                        label = option.label,
                        badge = if (option.isMock) "MOCK ($0.00)" else "NOT LIVE-VERIFIED",
                        badgeFg = if (option.isMock) SageEmerald else AmberOchre,
                        badgeBg = if (option.isMock) SageContainer else AmberContainer,
                        selected = settings.textProvider == option,
                        onClick = { onUpdateTextProvider(option) }
                    )
                }
            }
        }

        // TTS Provider Selection
        item {
            EditorialCard {
                SectionOverline("TTS Voice Provider", "Indonesian Default")
                Spacer(Modifier.height(8.dp))
                TtsProviderOption.entries.forEach { option ->
                    ProviderOptionRow(
                        label = option.label,
                        badge = if (option.isMock) "MOCK SILENT" else "FREE • NOT LIVE-VERIFIED",
                        badgeFg = if (option.isMock) SageEmerald else AmberOchre,
                        badgeBg = if (option.isMock) SageContainer else AmberContainer,
                        selected = settings.ttsProvider == option,
                        onClick = { onUpdateTtsProvider(option) }
                    )
                }
            }
        }

        // Video Engines (Disabled real AI video)
        item {
            EditorialCard {
                SectionOverline("Video Motion Engine", "Honest Limits")
                Spacer(Modifier.height(8.dp))
                VideoProviderOption.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianBg)
                            .border(1.dp, if (option.enabled) AntiqueGold.copy(alpha = 0.5f) else HairlineBorder, RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (option.enabled) Icons.Default.RadioButtonChecked else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (option.enabled) AntiqueGold else MutedParchment,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    option.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (option.enabled) BoneWhite else MutedParchment.copy(alpha = 0.6f)
                                )
                            }
                            Text(option.note, style = MaterialTheme.typography.labelSmall, color = MutedParchment)
                        }
                        if (!option.enabled) {
                            StatusTag("DISABLED", MutedParchment, ObsidianBg)
                        }
                    }
                }
            }
        }

        // Opt-In API Keys (never hardcoded, never leaked)
        item {
            EditorialCard {
                SectionOverline("Opt-In API Keys (Device-Local)", "Never Hardcoded")
                Spacer(Modifier.height(6.dp))
                Text(
                    "Keys are stored only in local DataStore, masked on screen, and automatically redacted from error logs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedParchment
                )
                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Key, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Gemini Key: ${SecretRedactor.maskForDisplay(settings.geminiApiKey)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BoneWhite
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = geminiInput,
                        onValueChange = { geminiInput = it },
                        label = { Text("Paste Gemini API Key") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onSaveGeminiKey(geminiInput)
                            geminiInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBronze, contentColor = AntiqueGold),
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Save") }
                }

                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Key, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "OpenRouter Key: ${SecretRedactor.maskForDisplay(settings.openRouterApiKey)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BoneWhite
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = openRouterInput,
                        onValueChange = { openRouterInput = it },
                        label = { Text("Paste OpenRouter Key") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onSaveOpenRouterKey(openRouterInput)
                            openRouterInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBronze, contentColor = AntiqueGold),
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Save") }
                }
            }
        }

        if (budgetLedger.isNotEmpty()) {
            item {
                SectionOverline("BudgetGuard Ledger (${budgetLedger.size} events)")
            }
            items(budgetLedger.take(10), key = { it.id }) { entry ->
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${entry.stepName} • ${entry.provider}", style = MaterialTheme.typography.labelLarge, color = BoneWhite)
                            Text("Episode ${entry.episodeId} • Unit ${entry.shotId}", style = MaterialTheme.typography.labelSmall, color = MutedParchment)
                        }
                        StatusTag(
                            text = "${entry.status} $${"%.2f".format(entry.amountUsd)}",
                            fgColor = if (entry.status == "BLOCKED_BUDGET") CrimsonRust else SageEmerald,
                            bgColor = ObsidianBg
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderOptionRow(
    label: String,
    badge: String,
    badgeFg: androidx.compose.ui.graphics.Color,
    badgeBg: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) DeepBronze else ObsidianBg)
            .border(1.dp, if (selected) AntiqueGold else HairlineBorder, RoundedCornerShape(6.dp))
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (selected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) AntiqueGold else MutedParchment,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = BoneWhite)
        }
        StatusTag(badge, badgeFg, badgeBg)
    }
}
