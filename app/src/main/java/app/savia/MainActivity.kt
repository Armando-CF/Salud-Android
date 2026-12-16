package app.savia

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.savia.reminders.ReminderScheduler
import app.savia.ui.components.DismissKeyboardOnTapOutside
import app.savia.ui.components.LocalWallpaper
import app.savia.ui.profile.OnboardingScreen
import app.savia.ui.lock.AppLockGate
import app.savia.ui.nav.AppNav
import app.savia.ui.theme.SaviaTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        Savia.io { ReminderScheduler.rescheduleAll(applicationContext) }
        if (savedInstanceState == null) openProfileFrom(intent)
        setContent {
            val themeMode by Savia.prefs.themeMode.flow.collectAsStateWithLifecycle()
            val onboarded by Savia.prefs.onboardingDone.flow.collectAsStateWithLifecycle()
            // Iconos de las barras del sistema acordes al tema elegido en la app (no solo al del teléfono).
            val dark = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            LaunchedEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            val activeProfile by Savia.activeId.collectAsStateWithLifecycle()
            val wallpaper by Savia.prefs.wallpaper.flow.collectAsStateWithLifecycle()
            SaviaTheme(themeMode) {
                CompositionLocalProvider(LocalWallpaper provides wallpaper) { DismissKeyboardOnTapOutside {
                    if (!onboarded) {
                        OnboardingScreen(onDone = { Savia.prefs.onboardingDone.value = true })
                    } else {
                        // Al cambiar de perfil se recrea toda la navegación: cada perfil tiene su propia base de datos.
                        AppLockGate(this) { key(activeProfile) { AppNav() } }
                    }
                } }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openProfileFrom(intent)
    }

    /** Si la app se abre desde un aviso de otro perfil (p. ej. la vacuna de una mascota), muestra ese perfil. */
    private fun openProfileFrom(intent: Intent?) {
        val id = intent?.getIntExtra(ReminderScheduler.EXTRA_PROFILE_ID, -1) ?: -1
        if (id > 0 && id in Savia.profileIds && id != Savia.activeId.value) Savia.switchTo(id)
    }
}
