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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AnimatedBrainHero
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GameGradientBackground
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSpark
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VividCoral

@Composable
fun WelcomeScreen(
    initialNickname: String,
    onStartPlaying: (nickname: String, avatarId: String) -> Unit
) {
    var nickname by remember { mutableStateOf(initialNickname) }
    val starterAvatars = listOf("avatar_bolt", "avatar_owl", "avatar_rocket")
    var selectedAvatar by remember { mutableStateOf("avatar_bolt") }

    GameGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .testTag("welcome_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedBrainHero(size = 132.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Welcome to Brain Battle",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = ElectricCyan,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HighlightPill("8 Modes", ElectricCyan, Modifier.weight(1f))
                HighlightPill("1,200 Levels", SolarAmber, Modifier.weight(1f))
                HighlightPill("100% Offline", EmeraldSpark, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Choose Your Starter Avatar",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        starterAvatars.forEach { av ->
                            val isSelected = selectedAvatar == av
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) ElectricCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) ElectricCyan else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .clickable { selectedAvatar = av }
                                    .testTag("welcome_avatar_$av")
                            ) {
                                AvatarBadge(
                                    avatarId = av,
                                    size = 56.dp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { if (it.length <= 20) nickname = it },
                        label = { Text("Player Nickname (stored locally)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("welcome_nickname_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Privacy-first: no account required and zero personal data collected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryGradientButton(
                text = "Start Training",
                icon = Icons.Filled.PlayArrow,
                gradientColors = listOf(ElectricCyan, VividCoral),
                onClick = { onStartPlaying(nickname.ifBlank { "Brain Challenger" }, selectedAvatar) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_start_button")
            )
        }
    }
}

@Composable
private fun HighlightPill(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
        )
    }
}
