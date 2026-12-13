package com.example.murai.ui.screens.experiments

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.data.model.Experiment
import com.example.murai.ui.theme.MuraiTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperimentDetailScreen(
    experiment: Experiment,
    onBackClick: () -> Unit,
    onPlayVideoClick: () -> Unit,
    onLaunchSimulationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MuraiTheme.colors.isDarkMode
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val secondaryAccent = MuraiTheme.colors.secondaryAccent
    val surfaceColor = MuraiTheme.colors.surfaceOverlay
    val onSurfaceText = MuraiTheme.colors.onSurfaceText
    val secondaryText = if (isDark) Color(0xFF98989D) else Color(0xFF6E6E73)
    val fillBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)
    val dividerColor = if (isDark) Color(0xFF38383A) else Color(0xFFE5E5EA)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isCompact = maxWidth < 600.dp
        val hPad = if (isCompact) 14.dp else 24.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = hPad)
        ) {
            // Top Navigation & Action Bar (adapts cleanly on phones & tablets)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = if (isCompact) Modifier.fillMaxWidth() else Modifier.weight(1f, fill = false)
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
                            text = "Experiments",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = primaryAccent
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = experiment.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurfaceText,
                            letterSpacing = (-0.4).sp
                        )
                        Text(
                            text = experiment.category,
                            fontSize = 13.sp,
                            color = secondaryText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(primaryAccent)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable { onLaunchSimulationClick() }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PrecisionManufacturing,
                                contentDescription = "Launch Simulation",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Simulation",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(surfaceColor)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable { onPlayVideoClick() }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Watch Video",
                                tint = primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Video",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryAccent
                            )
                        }
                    }
                }
            }

            // Scrollable Apple Inset Grouped Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AppleSectionCard(title = "Aim") {
                    Text(text = experiment.aim, fontSize = 15.sp, color = onSurfaceText, lineHeight = 22.sp)
                }

                @OptIn(ExperimentalLayoutApi::class)
                AppleSectionCard(title = "Apparatus") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        experiment.apparatus.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(fillBg)
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = item,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = onSurfaceText
                                )
                            }
                        }
                    }
                }

                AppleSectionCard(title = "Theory & Principles") {
                    Text(text = experiment.theory, fontSize = 15.sp, color = onSurfaceText, lineHeight = 22.sp)
                }

                AppleSectionCard(title = "Key Formulae") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        experiment.formulae.forEach { formula ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(fillBg)
                                    .padding(14.dp)
                            ) {
                                Text(text = formula.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = primaryAccent)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = formula.formulaText, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = onSurfaceText)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = formula.explanation, fontSize = 13.sp, color = secondaryText, lineHeight = 18.sp)
                            }
                        }
                    }
                }

                AppleSectionCard(title = "Procedure") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        experiment.procedure.forEachIndexed { index, step ->
                            Text(text = "${index + 1}.  $step", fontSize = 15.sp, color = onSurfaceText, lineHeight = 22.sp)
                        }
                    }
                }

                AppleSectionCard(title = "Observation Table") {
                    val table = experiment.observationTable
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(fillBg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(primaryAccent.copy(alpha = 0.12f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            table.headers.forEach { header ->
                                Text(
                                    text = header,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = onSurfaceText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        table.rows.forEach { row ->
                            HorizontalDivider(color = dividerColor, thickness = 0.5.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                row.forEach { cell ->
                                    Text(
                                        text = cell,
                                        style = TextStyle(
                                            fontSize = 13.sp,
                                            color = onSurfaceText,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                AppleSectionCard(title = "Sample Calculations") {
                    Text(
                        text = experiment.calculations,
                        style = TextStyle(fontSize = 15.sp, color = onSurfaceText, lineHeight = 22.sp, fontFeatureSettings = "tnum")
                    )
                }

                AppleSectionCard(title = "Result") {
                    Text(text = experiment.result, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = secondaryAccent, lineHeight = 22.sp)
                }

                AppleSectionCard(title = "Precautions") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        experiment.precautions.forEach { item ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = Color(0xFFFF9F0A),
                                    modifier = Modifier.padding(top = 2.dp).size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = item, fontSize = 14.sp, color = onSurfaceText, lineHeight = 20.sp)
                            }
                        }
                    }
                }

                if (experiment.funFacts.isNotEmpty()) {
                    AppleSectionCard(title = "Did You Know?") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            experiment.funFacts.forEach { fact ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = primaryAccent,
                                        modifier = Modifier.padding(top = 2.dp).size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = fact, fontSize = 14.sp, color = secondaryText, lineHeight = 20.sp)
                                }
                            }
                        }
                    }
                }

                if (experiment.collegeNotes.isNotBlank()) {
                    AppleSectionCard(title = "Viva & Lab Notes") {
                        Text(text = experiment.collegeNotes, fontSize = 14.sp, color = onSurfaceText, lineHeight = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val isDark = MuraiTheme.colors.isDarkMode
    val outerShellBg = if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB)
    val outerBorder = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f)
    val surfaceColor = MuraiTheme.colors.surfaceOverlay
    val onSurfaceText = MuraiTheme.colors.onSurfaceText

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
                letterSpacing = (-0.3).sp,
                modifier = Modifier.semantics { heading() }
            )
            content()
        }
    }
}
