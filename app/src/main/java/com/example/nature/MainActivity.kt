package com.example.nature

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nature.data.ThemeMode
import com.example.nature.ui.AppViewModel
import com.example.nature.ui.navigation.NatureNavHost
import com.example.nature.ui.theme.NatureTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()

    /**
     * Застосунок лише українською, тож примусово ставимо українську локаль ресурсів.
     * Інакше на телефоні з англійською мовою Android бере англійські правила множини
     * і пише «30 з 493 717 спостереження» замість «спостережень».
     */
    override fun attachBaseContext(newBase: Context) {
        val configuration = Configuration(newBase.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("uk-UA"))
        }
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash з іконкою; після першого кадру тема перемикається на Theme.Nature.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { appViewModel.themeMode.value == null }
        enableEdgeToEdge()
        setContent {
            val savedThemeMode by appViewModel.themeMode.collectAsStateWithLifecycle()
            val themeMode = savedThemeMode ?: ThemeMode.SYSTEM
            val darkTheme = themeMode.isDark(systemInDark = isSystemInDarkTheme())

            // Іконки статус-бару й навігації мають відповідати обраній темі застосунку,
            // а не системній — інакше в «темній» темі на світлому телефоні вони зникнуть.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                )
                onDispose {}
            }

            NatureTheme(darkTheme = darkTheme) {
                NatureNavHost(
                    isDarkTheme = darkTheme,
                    themeMode = themeMode,
                    onThemeModeChange = appViewModel::onThemeModeChange
                )
            }
        }
    }
}
