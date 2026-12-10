package dev.hostapp.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.hostapp.mobile.core.navigation.HostAppNavHost
import dev.hostapp.mobile.core.ui.theme.PearlTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PearlTheme {
                HostAppNavHost()
            }
        }
    }
}
