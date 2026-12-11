package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.local.AppSettings
import com.example.ui.components.AnimatedBrainHero
import com.example.ui.components.GameGradientBackground
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.SolarAmber

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val languages = listOf(
        "en" to "English",
        "es" to "Español",
        "fr" to "Français",
        "hi" to "हिन्दी",
        "de" to "Deutsch"
    )
    val currentLanguageName = languages.firstOrNull { it.first == settings.languageCode }?.second ?: "English"

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen")
    ) {
        ScreenTopBar(
            title = "Settings",
            subtitle = "Audio, display, language & privacy",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SettingsToggleRow(Icons.Filled.VolumeUp, "Sound Effects", "Taps, victory & clue cues", settings.soundEnabled, onToggleSound, "settings_sound_toggle")
                    SettingsToggleRow(Icons.Filled.MusicNote, "Music & Ambience", "Playful menu & stage chimes", settings.musicEnabled, onToggleMusic, "settings_music_toggle")
                    SettingsToggleRow(Icons.Filled.Vibration, "Vibration", "Tactile haptic feedback", settings.vibrationEnabled, onToggleVibration, "settings_vibration_toggle")
                    SettingsToggleRow(Icons.Filled.DarkMode, "Dark Mode", "Switch between Dark & Light themes", settings.darkModeEnabled, onToggleDarkMode, "settings_dark_mode_toggle")
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingsActionRow(Icons.Filled.Language, "Language", currentLanguageName, { showLanguageDialog = true }, "settings_language_row")
                    SettingsActionRow(Icons.Filled.Policy, "Privacy Policy", "Teen-safe · Minimal local data", onOpenPrivacyPolicy, "settings_privacy_row")
                    SettingsActionRow(Icons.Filled.Description, "Terms & Conditions", "Fair play & virtual coins rules", { showTermsDialog = true }, "settings_terms_row")
                    SettingsActionRow(Icons.Filled.Info, "About Brain Battle", "v${BuildConfig.VERSION_NAME} · 1,200 Offline Levels", { showAboutDialog = true }, "settings_about_row")
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ErrorCoral.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showResetConfirm = true }
                    .testTag("settings_reset_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = ErrorCoral)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reset Game Progress", style = MaterialTheme.typography.titleMedium, color = ErrorCoral)
                        Text("Clears completed levels, scores, coins, and achievements", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language") },
            text = {
                Column {
                    languages.forEach { (code, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLanguage(code)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.languageCode == code, onClick = {
                                onSelectLanguage(code)
                                showLanguageDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(name, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text("Close") } }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms & Conditions") },
            text = {
                Text(
                    "Brain Battle is an offline-capable brain training game. Brain Coins are virtual in-game currency with no real-world monetary value and cannot be exchanged for real money. Optional rewarded videos are voluntary. Enjoy fair, positive puzzle play!"
                )
            },
            confirmButton = { Button(onClick = { showTermsDialog = false }) { Text("Got It") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About Brain Battle") },
            text = {
                Text(
                    "Brain Battle v${BuildConfig.VERSION_NAME}\n\nTrain Your Brain. Challenge Your Limits!\n\n• 8 Unique Brain Training Game Modes\n• 1,200 Progressive Offline Levels\n• Daily Challenges, Achievements & Cosmetics\n• Teen-Safe Advertising Configuration"
                )
            },
            confirmButton = { Button(onClick = { showAboutDialog = false }) { Text("Close") } }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Progress?") },
            text = { Text("This will permanently erase your local level completions, scores, Brain Coins, and unlocked achievements on this device. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset Everything")
                }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = ElectricCyan)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(tag))
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = SolarAmber)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("privacy_policy_screen")
    ) {
        ScreenTopBar(
            title = "Privacy Policy",
            subtitle = "Safety & Google Play Families compliance",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PolicySection(
                "1. Minimal Data Collection",
                "Brain Battle stores your nickname, avatar selection, level completions, Brain Coins, achievements, and preferences strictly on your local device using Android Room and DataStore. We do not collect your real name, email address, phone number, photos, or contacts."
            )
            PolicySection(
                "2. Zero Sensitive Device Permissions",
                "This app does NOT request location tracking, microphone access, camera access, contacts access, or external storage permissions. Only standard network status (for optional ads) and optional vibration are declared."
            )
            PolicySection(
                "3. Teen & Family-Safe Advertising",
                "Brain Battle integrates Google AdMob configured with Teen-safe maximum ad content ratings (MAX_AD_CONTENT_RATING_T) and Google User Messaging Platform (UMP) consent management. Ads are never shown during active puzzle gameplay, and rewarded ads are strictly voluntary."
            )
            PolicySection(
                "4. Full Offline Play",
                "All 1,200+ puzzle levels, daily challenges, local leaderboard records, and saved progress work offline without an internet connection. You can reset all locally stored game data anytime from Settings."
            )
        }
    }
}

@Composable
private fun PolicySection(heading: String, body: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(heading, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ExitConfirmationScreen(
    onStay: () -> Unit,
    onExitApp: () -> Unit
) {
    GameGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(28.dp)
                .testTag("exit_confirmation_screen"),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedBrainHero(size = 132.dp)
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Leave Brain Battle?",
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your level progress, Brain Coins, achievements, and daily streak are safely saved offline on this device.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onStay,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("exit_keep_playing_button")
            ) {
                Text("Keep Playing")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onExitApp,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, ErrorCoral.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("exit_confirm_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Exit Game", color = ErrorCoral)
            }
        }
    }
}
