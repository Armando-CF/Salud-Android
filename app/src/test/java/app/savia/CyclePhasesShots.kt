package app.savia

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.rememberNavController
import app.savia.ui.cycle.CyclePhasesScreen
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.robolectric.annotation.Config

/** Guía "Conoce tu ciclo". Capturas en app/build/shots/cycle_phases_*.png */
class CyclePhasesShots : ScreenshotBase() {

    @Test
    @Config(sdk = [35], qualifiers = "w411dp-h2500dp-xhdpi")
    fun todayWithData() {
        DemoData.seed()
        shotWhen("cycle_phases", "Preguntas frecuentes") { CyclePhasesScreen(rememberNavController()) }
    }

    @Test
    @Config(sdk = [35], qualifiers = "w411dp-h2500dp-xhdpi")
    fun emptyDark() {
        shotWhen("cycle_phases_empty_dark", "Preguntas frecuentes", dark = true) { CyclePhasesScreen(rememberNavController()) }
        compose.onNodeWithTag("ph-day").assertTextEquals("Día 1")
        compose.onNodeWithTag("ph-name").assertTextEquals("Menstruación")
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h2500dp-xhdpi")
    fun tabsAndFaq() {
        shotWhen("cycle_phases_empty", "Preguntas frecuentes") { CyclePhasesScreen(rememberNavController()) }
        compose.onNodeWithText("Ovulación").performClick()
        compose.onNodeWithTag("ph-name").assertTextEquals("Ovulación")
        compose.onNodeWithTag("ph-day").assertTextEquals("Día 14")
        compose.onNodeWithText("Lútea").performClick()
        compose.onNodeWithTag("ph-name").assertTextEquals("Fase lútea")
        compose.onNodeWithText("¿Qué es la ventana fértil?").performScrollTo().performClick()
        compose.onNodeWithText("lo que viven los espermatozoides", substring = true).assertIsDisplayed()
        compose.onRoot().captureRoboImage("build/shots/cycle_phases_lutea_small.png")
    }

    @Test
    @Config(sdk = [35], qualifiers = "w411dp-h2500dp-xhdpi")
    fun ovulationDark() {
        DemoData.seed()
        shotWhen("cycle_phases_dark", "Preguntas frecuentes", dark = true) { CyclePhasesScreen(rememberNavController()) }
        compose.onNodeWithText("Ovulación").performClick()
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/shots/cycle_phases_ovulation_dark.png")
    }
}
