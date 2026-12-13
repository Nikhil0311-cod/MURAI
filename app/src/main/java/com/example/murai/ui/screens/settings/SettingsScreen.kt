package com.example.murai.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.data.model.SettingsData
import com.example.murai.ui.theme.MuraiTheme

@Composable
fun SettingsScreen(
    settings: SettingsData,
    onSettingsChanged: (SettingsData) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MuraiTheme.colors.isDarkMode
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val appleGreen = MuraiTheme.colors.secondaryAccent
    val surfaceColor = MuraiTheme.colors.surfaceOverlay
    val onSurfaceText = MuraiTheme.colors.onSurfaceText
    val secondaryText = if (isDark) Color(0xFF98989D) else Color(0xFF6E6E73)
    val dividerColor = if (isDark) Color(0xFF38383A) else Color(0xFFE5E5EA)
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = surfaceColor,
            titleContentColor = onSurfaceText,
            textContentColor = secondaryText,
            title = { Text("Reset Preferences?", fontWeight = FontWeight.Bold) },
            text = { Text("This restores Light Appearance and GPU Hardware Acceleration to their default values.") },
            confirmButton = {
                TextButton(onClick = {
                    onSettingsChanged(SettingsData())
                    showResetDialog = false
                }) {
                    Text("Reset", color = Color(0xFFFF3B30), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = primaryAccent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
            // Appearance & Engine Grouped Card
            SettingsGroupedCard(
                title = "Appearance & Performance",
                icon = Icons.Default.Palette,
                accentColor = primaryAccent,
                isDark = isDark,
                surfaceColor = surfaceColor,
                secondaryText = secondaryText
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dark Appearance",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = onSurfaceText
                        )
                        Text(
                            text = if (settings.isDarkMode) "Neutral dark surfaces for low-light labs" else "Crisp light surfaces for daytime clarity",
                            fontSize = 13.sp,
                            color = secondaryText
                        )
                    }

                    Switch(
                        checked = settings.isDarkMode,
                        onCheckedChange = { isChecked ->
                            onSettingsChanged(settings.copy(isDarkMode = isChecked))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = appleGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = if (isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }

                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hardware Acceleration",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = onSurfaceText
                        )
                        Text(
                            text = "Use GPU compositing for 60 fps interactive simulations",
                            fontSize = 13.sp,
                            color = secondaryText
                        )
                    }

                    Switch(
                        checked = settings.enableHardwareAcceleration,
                        onCheckedChange = { isChecked ->
                            onSettingsChanged(settings.copy(enableHardwareAcceleration = isChecked))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = appleGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = if (isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // About Grouped Card
            SettingsGroupedCard(
                title = "System & Offline Engine",
                icon = Icons.Default.Storage,
                accentColor = primaryAccent,
                isDark = isDark,
                surfaceColor = surfaceColor,
                secondaryText = secondaryText
            ) {
                SettingsInfoRow("Application", "Murai Physics Lab", onSurfaceText, secondaryText)
                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)
                SettingsInfoRow("Simulation Engine", "Local HTML5 / Canvas WebView", onSurfaceText, secondaryText)
                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)
                SettingsInfoRow("Video Engine", "Media3 ExoPlayer (Offline)", onSurfaceText, secondaryText)
                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)
                SettingsInfoRow("Network Mode", "100% Offline", onSurfaceText, appleGreen)
            }

            // Offline Kiosk Info
            SettingsGroupedCard(
                title = "About Offline Lab Mode",
                icon = Icons.Default.Info,
                accentColor = primaryAccent,
                isDark = isDark,
                surfaceColor = surfaceColor,
                secondaryText = secondaryText
            ) {
                Text(
                    text = "All experiment theory, formulae, observation tables, local video walkthroughs, and interactive physics simulations run completely offline on-device without requiring an internet connection.",
                    fontSize = 14.sp,
                    color = secondaryText,
                    lineHeight = 20.sp
                )

                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { showResetDialog = true },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Reset Preferences to Defaults",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFF3B30)
                    )
                }
            }
        }
    }

@Composable
private fun SettingsInfoRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 15.sp, color = labelColor)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = valueColor)
    }
}

@Composable
private fun SettingsGroupedCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    surfaceColor: Color,
    secondaryText: Color,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = secondaryText, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = secondaryText
            )
        }

        val hairline = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
        val outerShellBg = if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB)
        val outerBorder = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(outerShellBg)
                .border(1.dp, outerBorder, RoundedCornerShape(24.dp))
                .padding(5.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(19.dp))
                    .background(surfaceColor)
                    .border(1.dp, hairline, RoundedCornerShape(19.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
            }
        }
    }
}
