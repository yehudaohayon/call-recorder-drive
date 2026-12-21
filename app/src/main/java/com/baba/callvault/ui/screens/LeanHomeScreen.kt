/*
 * CallVault: FOSS call recording, self-contained over embedded ADB
 *  Copyright (C) 2026-present The CallVault Authors
 *  This software is licensed under the GNU General Public License v3 or later.
 */

package com.baba.callvault.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.baba.callvault.ui.viewmodels.HomeViewModel

/**
 * Lean home screen: one clear status, a short setup guide, and the latest recordings.
 * English only, no library management, no player, no extra features.
 */
@Composable
fun LeanHomeScreen(
    viewModel: HomeViewModel,
    onOpenSettings: () -> Unit,
    onOpenRepairForm: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val status = state.status

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Call Recorder",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Records every call automatically and saves it to your Google Drive.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (status.isReady)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (status.isReady) "✓ Ready to record" else "⚠ Not recording yet",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(status.titleResId),
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = stringResource(status.suggestionResId),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!status.isReady) {
                    Spacer(Modifier.height(4.dp))
                    Button(onClick = onOpenRepairForm) { Text("Fix setup") }
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("How it works", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                GuideStep("1", "Allow the permissions the app asks for (phone, contacts, call log, notifications).")
                GuideStep("2", "Turn on Developer options and Wireless debugging, and keep them on.")
                GuideStep("3", "Pair once with the 6-digit code from Wireless debugging → Pair device with pairing code.")
                GuideStep("4", "Choose a Google Drive folder. Every recording is copied there automatically.")
                GuideStep("5", "Allow Autostart and set battery to “No restrictions”, so recording keeps working.")
                GuideStep("6", "Make a short test call and check the file appears below and in Drive.")
                Text(
                    "After restarting the phone, connect to Wi-Fi once so recording can resume. " +
                        "Wi-Fi Calling calls may not be recorded.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onOpenRepairForm, modifier = Modifier.weight(1f)) {
                Text("Setup & pairing")
            }
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                Text("Settings")
            }
        }

        Text("Latest recordings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (state.recordings.isEmpty()) {
            Text(
                if (state.hasLoaded) "No recordings yet. Make a test call."
                else "Loading…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            state.recordings.take(10).forEach { item ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(item.displayName, style = MaterialTheme.typography.bodyMedium)
                        val meta = listOfNotNull(
                            item.displayDate,
                            item.source.name.lowercase().replaceFirstChar { it.uppercase() }
                        ).joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(
                                meta,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (state.recordings.size > 10) {
                Text(
                    "…and ${state.recordings.size - 10} more in your Drive folder.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun GuideStep(number: String, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(number, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
