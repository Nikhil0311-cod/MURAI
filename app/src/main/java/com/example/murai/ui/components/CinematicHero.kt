package com.example.murai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.ui.theme.MuraiTheme

/**
 * Modern glassmorphic hero component displaying category pill, heading, subtitle, and contextual actions.
 */
@Composable
fun CinematicHero(
    eyebrow: String,
    heading: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onPlayVideoClick: (() -> Unit)? = null,
    onLaunchSimulationClick: (() -> Unit)? = null,
    onOpenDetailClick: (() -> Unit)? = null,
    detailButtonText: String = "Lab Manual"
) {
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val secondaryAccent = MuraiTheme.colors.secondaryAccent
    val surfaceOverlay = MuraiTheme.colors.surfaceOverlay
    val onSurfaceText = MuraiTheme.colors.onSurfaceText

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(surfaceOverlay)
            .border(1.dp, onSurfaceText.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Category Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(primaryAccent.copy(alpha = 0.14f))
                    .border(1.dp, primaryAccent.copy(alpha = 0.30f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = eyebrow.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryAccent,
                    letterSpacing = 1.6.sp
                )
            }

            // Prominent Heading
            Text(
                text = heading,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = onSurfaceText,
                lineHeight = 36.sp
            )

            // Subtitle
            Text(
                text = subtitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = onSurfaceText.copy(alpha = 0.78f),
                lineHeight = 21.sp,
                modifier = Modifier.fillMaxWidth(0.88f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onLaunchSimulationClick != null) {
                    val onAccentText = MuraiTheme.colors.onAccentText
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(primaryAccent)
                            .clickable { onLaunchSimulationClick() }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PrecisionManufacturing,
                                contentDescription = "Launch Simulation",
                                tint = onAccentText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Interactive Simulation",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = onAccentText
                            )
                        }
                    }
                }

                if (onPlayVideoClick != null) {
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(secondaryAccent.copy(alpha = 0.14f))
                            .border(1.dp, secondaryAccent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .clickable { onPlayVideoClick() }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play Video",
                                tint = secondaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Watch Video",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = secondaryAccent
                            )
                        }
                    }
                }

                if (onOpenDetailClick != null) {
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(onSurfaceText.copy(alpha = 0.06f))
                            .border(1.dp, onSurfaceText.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                            .clickable { onOpenDetailClick() }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = detailButtonText,
                                tint = onSurfaceText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = detailButtonText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurfaceText
                            )
                        }
                    }
                }
            }
        }
    }
}
