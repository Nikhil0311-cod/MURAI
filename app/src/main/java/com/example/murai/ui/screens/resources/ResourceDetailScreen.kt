package com.example.murai.ui.screens.resources

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.data.model.ResourceItem
import com.example.murai.ui.theme.MuraiTheme

@Composable
fun ResourceDetailScreen(
    resource: ResourceItem,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MuraiTheme.colors.isDarkMode
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val surfaceColor = MuraiTheme.colors.surfaceOverlay
    val onSurfaceText = MuraiTheme.colors.onSurfaceText
    val secondaryText = if (isDark) Color(0xFF98989D) else Color(0xFF6E6E73)
    val fillBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val hPad = if (maxWidth < 600.dp) 14.dp else 24.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = hPad)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(surfaceColor)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { onBackClick() }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Resources",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryAccent
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = resource.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurfaceText,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = resource.category,
                        fontSize = 13.sp,
                        color = secondaryText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ResourceSectionCard(title = "Overview", isDark = isDark, surfaceColor = surfaceColor, onSurfaceText = onSurfaceText) {
                    Text(text = resource.description, fontSize = 15.sp, color = onSurfaceText, lineHeight = 22.sp)
                }

                if (resource.keyFormulas.isNotEmpty()) {
                    ResourceSectionCard(title = "Key Formulas & Constants", isDark = isDark, surfaceColor = surfaceColor, onSurfaceText = onSurfaceText) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            resource.keyFormulas.forEach { item ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(fillBg)
                                        .padding(14.dp)
                                ) {
                                    Text(text = item.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = primaryAccent)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = item.formulaText, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = onSurfaceText)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = item.explanation, fontSize = 13.sp, color = secondaryText, lineHeight = 18.sp)
                                }
                            }
                        }
                    }
                }

                ResourceSectionCard(title = "Detailed Reference", isDark = isDark, surfaceColor = surfaceColor, onSurfaceText = onSurfaceText) {
                    Text(text = resource.detailedContent, fontSize = 15.sp, color = onSurfaceText, lineHeight = 23.sp)
                }
            }
        }
    }
}

@Composable
private fun ResourceSectionCard(
    title: String,
    isDark: Boolean,
    surfaceColor: Color,
    onSurfaceText: Color,
    content: @Composable () -> Unit
) {
    val outerShellBg = if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB)
    val outerBorder = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f)
    val hairline = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(outerShellBg)
            .border(1.dp, outerBorder, RoundedCornerShape(26.dp))
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(surfaceColor)
                .border(1.dp, hairline, RoundedCornerShape(20.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = onSurfaceText,
                letterSpacing = (-0.3).sp
            )
            content()
        }
    }
}
