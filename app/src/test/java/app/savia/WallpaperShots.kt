package app.savia

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.compose.rememberNavController
import app.savia.ui.components.LocalWallpaper
import app.savia.ui.components.WALLPAPERS
import app.savia.ui.home.HomeScreen
import app.savia.ui.profile.SettingsScreen
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.annotation.Config

/** Fondos decorativos: capturas con cada mosaico y el selector de Ajustes. */
class WallpaperShots : ScreenshotBase() {

    @Test
    fun hearts() {
        DemoData.seed()
        shotWhen("wall_hearts", "Síntomas recientes") {
            CompositionLocalProvider(LocalWallpaper provides "hearts") { HomeScreen(rememberNavController()) }
        }
    }

    @Test
    fun flowersDark() {
        DemoData.seed()
        shotWhen("wall_flowers_dark", "Síntomas recientes", dark = true) {
            CompositionLocalProvider(LocalWallpaper provides "flowers") { HomeScreen(rememberNavController()) }
        }
    }

    @Test
    fun cats() {
        DemoData.seed()
        shotWhen("wall_cats", "Síntomas recientes") {
            CompositionLocalProvider(LocalWallpaper provides "cats") { HomeScreen(rememberNavController()) }
        }
    }

    @Test
    fun dogsDark() {
        DemoData.seed()
        shotWhen("wall_dogs_dark", "Síntomas recientes", dark = true) {
            CompositionLocalProvider(LocalWallpaper provides "dogs") { HomeScreen(rememberNavController()) }
        }
    }

    @Test
    fun suns() {
        DemoData.seed()
        shotWhen("wall_suns", "Síntomas recientes") {
            CompositionLocalProvider(LocalWallpaper provides "suns") { HomeScreen(rememberNavController()) }
        }
    }

    @Test
    @Config(sdk = [35], qualifiers = "w411dp-h1500dp-xhdpi")
    fun picker() {
        Savia.prefs.wallpaper.value = "stars"
        shot("wall_settings") {
            CompositionLocalProvider(LocalWallpaper provides "stars") { SettingsScreen(rememberNavController()) }
        }
        assertEquals("stars", Savia.prefs.wallpaper.value)
        assertEquals(listOf("none", "hearts", "flowers", "stars", "cats", "dogs", "suns"), WALLPAPERS.map { it.first })
        Savia.prefs.wallpaper.value = "none"
    }
}
