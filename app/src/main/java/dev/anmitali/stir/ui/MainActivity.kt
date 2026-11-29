package dev.anmitali.stir.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import dev.anmitali.stir.ui.home.HomeTab
import dev.anmitali.stir.ui.theme.StirTheme

const val EXTRA_OPEN_TAB = "dev.anmitali.stir.extra.OPEN_TAB"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val requestedTab = HomeTab.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_OPEN_TAB) }
        setContent {
            StirTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StirApp(requestedTab)
                }
            }
        }
    }
}
