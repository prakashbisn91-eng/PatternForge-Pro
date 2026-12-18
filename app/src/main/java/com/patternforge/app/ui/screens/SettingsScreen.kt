package com.patternforge.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.patternforge.app.model.AccentPalette
import com.patternforge.app.model.PatternProgressState
import com.patternforge.app.model.PatternSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: PatternProgressState,
    onUpdateSettings: (PatternSettings) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onReset: () -> Unit
) {
    val s = state.settings
    var backupText by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pro Settings & Backup", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingToggle("Dark Mode", s.darkMode) { onUpdateSettings(s.copy(darkMode = it)) }
                SettingToggle("Sound Effects", s.soundEnabled) { onUpdateSettings(s.copy(soundEnabled = it)) }
                SettingToggle("Hinglish Hints", s.hinglishMode) { onUpdateSettings(s.copy(hinglishMode = it)) }
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Accent Theme", fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccentPalette.entries.take(2).forEach { pal ->
                        FilterChip(
                            selected = s.accent == pal,
                            onClick = { onUpdateSettings(s.copy(accent = pal)) },
                            label = { Text(pal.title) }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccentPalette.entries.drop(2).forEach { pal ->
                        FilterChip(
                            selected = s.accent == pal,
                            onClick = { onUpdateSettings(s.copy(accent = pal)) },
                            label = { Text(pal.title) }
                        )
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Daily Pattern Drill Goal", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 15, 25, 40).forEach { target ->
                        FilterChip(
                            selected = s.dailyTargetDrills == target,
                            onClick = { onUpdateSettings(s.copy(dailyTargetDrills = target)) },
                            label = { Text("$target") }
                        )
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("JSON Progress Backup", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = backupText,
                    onValueChange = { backupText = it },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                    placeholder = { Text("Exported JSON appears here or paste to restore...") }
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            backupText = onExportJson()
                            statusMsg = "Exported! Copy and save safely."
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Export") }
                    OutlinedButton(
                        onClick = {
                            statusMsg = if (onImportJson(backupText)) "Restored successfully!" else "Invalid JSON."
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Restore") }
                }
                if (statusMsg.isNotEmpty()) {
                    Text(statusMsg, style = MaterialTheme.typography.labelMedium, color = Color(0xFF38BDF8))
                }
            }
        }

        OutlinedButton(
            onClick = {
                onReset()
                statusMsg = "Progress reset to Day 1 (ELO 1000)."
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Reset Progress", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.Medium)
        Switch(checked = checked, onCheckedChange = onChanged)
    }
}
