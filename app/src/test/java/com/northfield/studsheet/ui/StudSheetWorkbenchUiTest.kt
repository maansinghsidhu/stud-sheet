package com.northfield.studsheet.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.studsheet.MainActivity
import com.northfield.studsheet.ui.theme.StudSheetDarkColors
import com.northfield.studsheet.ui.theme.StudSheetLightColors
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.math.pow

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class StudSheetWorkbenchUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStart_displaysTakeoffWorkbenchAndNavigatesAllTabs() {
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("wall_elevation_canvas").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("metric_total_sheets").assertIsDisplayed()
        composeRule.onNodeWithTag("wall_elevation_canvas").performScrollTo().assertIsDisplayed()

        // Navigate to Framing
        composeRule.onNodeWithTag("nav_tab_FRAMING").performClick()
        composeRule.onNodeWithTag("framing_material_STEEL_358_25GA").performScrollTo().performClick()
        composeRule.onNodeWithTag("framing_spacing_OC_24").performScrollTo().assertIsDisplayed()

        // Navigate to Mud & Export
        composeRule.onNodeWithTag("nav_tab_FINISH").performClick()
        composeRule.onNodeWithTag("finish_level_5").performScrollTo().performClick()
        composeRule.onNodeWithTag("copy_picklist_btn").performScrollTo().assertIsDisplayed()

        // Navigate to AI & Pro and toggle Debug Preview
        composeRule.onNodeWithTag("nav_tab_PRO_HUB").performClick()
        composeRule.onNodeWithTag("debug_pro_preview_switch").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeRule.onNodeWithTag("ai_sample_blueprint_btn").assertIsEnabled()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("ai_sample_blueprint_btn").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("ai_apply_rooms_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ai_apply_rooms_btn").performScrollTo().performClick()
        composeRule.onNodeWithText("AI Plan: Primary Suite", substring = true).assertExists()
    }

    @Test
    fun themeColors_meetWcagAaContrastThresholds() {
        val lightPairs = listOf(
            StudSheetLightColors.onBackground to StudSheetLightColors.background,
            StudSheetLightColors.onSurfaceVariant to StudSheetLightColors.background,
            StudSheetLightColors.primary to StudSheetLightColors.background,
            StudSheetLightColors.onPrimary to StudSheetLightColors.primary,
            StudSheetLightColors.secondary to StudSheetLightColors.background,
            StudSheetLightColors.onPrimaryContainer to StudSheetLightColors.primaryContainer,
            StudSheetLightColors.onSecondaryContainer to StudSheetLightColors.secondaryContainer,
        )
        val darkPairs = listOf(
            StudSheetDarkColors.onBackground to StudSheetDarkColors.background,
            StudSheetDarkColors.onSurfaceVariant to StudSheetDarkColors.background,
            StudSheetDarkColors.primary to StudSheetDarkColors.background,
            StudSheetDarkColors.onPrimary to StudSheetDarkColors.primary,
            StudSheetDarkColors.secondary to StudSheetDarkColors.background,
            StudSheetDarkColors.onPrimaryContainer to StudSheetDarkColors.primaryContainer,
            StudSheetDarkColors.onSecondaryContainer to StudSheetDarkColors.secondaryContainer,
        )

        (lightPairs + darkPairs).forEach { (fg, bg) ->
            val ratio = contrastRatio(fg, bg)
            assertTrue("Contrast ratio $ratio < 4.5 for $fg on $bg", ratio >= 4.5)
        }
    }

    private fun contrastRatio(
        fg: Color,
        bg: Color,
    ): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(c: Color): Double {
        fun channel(v: Float): Double =
            if (v <= 0.03928f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
    }
}
