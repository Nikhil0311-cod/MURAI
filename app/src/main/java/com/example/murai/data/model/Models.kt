package com.example.murai.data.model

import androidx.compose.ui.graphics.Color

/**
 * Data model for a Physics Experiment.
 */
data class Experiment(
    val id: String,
    val title: String,
    val shortTitle: String? = null,
    val shortDescription: String,
    val category: String,
    val imagePlaceholderKey: String,
    val videoResourceKey: String,
    val simulationPath: String? = null,
    val aim: String,
    val apparatus: List<String>,
    val theory: String,
    val formulae: List<FormulaItem>,
    val procedure: List<String>,
    val observationTable: ObservationTableData,
    val calculations: String,
    val result: String,
    val precautions: List<String>,
    val funFacts: List<String>,
    val collegeNotes: String
)

data class FormulaItem(
    val symbol: String,
    val name: String,
    val formulaText: String,
    val explanation: String
)

data class ObservationTableData(
    val headers: List<String>,
    val rows: List<List<String>>
)

/**
 * Data model for Physics Resource / Reference materials.
 */
data class ResourceItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val imagePlaceholderKey: String,
    val summaryText: String,
    val keyFormulas: List<FormulaItem>,
    val detailedContent: String
)

/**
 * Navigation tabs for Murai.
 */
enum class MuraiTab(val title: String) {
    EXPERIMENTS("Experiments"),
    RESOURCES("Resources"),
    SETTINGS("Settings")
}

/**
 * Settings configuration data.
 */
data class SettingsData(
    val isDarkMode: Boolean = false,
    val enableHardwareAcceleration: Boolean = true
)

/**
 * Extracted palette colors derived dynamically from background images.
 */
data class DynamicPalette(
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val mutedAccent: Color,
    val surfaceOverlay: Color,
    val onAccentText: Color,
    val onSurfaceText: Color
) {
    companion object {
        val FallbackDark = DynamicPalette(
            primaryAccent = Color(0xFF3B82F6),   // Crisp Royal Blue (reference pill)
            secondaryAccent = Color(0xFF34D399), // Soft Mint Green
            mutedAccent = Color(0xFF23262E),     // Inner Ghost Pill Surface
            surfaceOverlay = Color(0xFF1B1D22),  // Elevated Inner Capsule Surface
            onAccentText = Color(0xFFFFFFFF),
            onSurfaceText = Color(0xFFECEEF2)
        )

        val FallbackLight = DynamicPalette(
            primaryAccent = Color(0xFF2563EB),   // Crisp Blue
            secondaryAccent = Color(0xFF10B981), // Crisp Emerald
            mutedAccent = Color(0xFFF3F4F6),     // Soft Ghost Pill Surface
            surfaceOverlay = Color(0xFFFFFFFF),  // Elevated Inner Capsule Surface
            onAccentText = Color(0xFFFFFFFF),
            onSurfaceText = Color(0xFF111827)
        )
    }
}
