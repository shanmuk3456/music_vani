package com.vani.music

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vani.music.playback.LiveNotchOverlayBridge
import com.vani.music.ui.navigation.VaniAppShell
import com.vani.music.ui.theme.VaniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            VaniTheme {
                VaniAppShell()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        LiveNotchOverlayBridge.refreshOverlayPermission(Settings.canDrawOverlays(this))
        LiveNotchOverlayBridge.onAppForeground()
    }

    override fun onResume() {
        super.onResume()
        LiveNotchOverlayBridge.refreshOverlayPermission(Settings.canDrawOverlays(this))
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            LiveNotchOverlayBridge.onAppBackground()
        }
    }
}
