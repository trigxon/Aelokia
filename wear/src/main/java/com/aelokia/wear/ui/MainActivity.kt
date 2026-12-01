package com.aelokia.wear.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.aelokia.wear.WearApp
import com.aelokia.wear.ui.theme.AelokiaWearTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val app by lazy { WearApp.instance }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            app.syncClient.loadCachedDataItems()
            app.syncClient.refreshPhoneConnection()
            app.syncClient.requestFullState()
        }

        setContent {
            val activeState by app.repository.activePlaybackState.collectAsState()
            AelokiaWearTheme(artworkUrl = activeState.artworkUrl) {
                WearAppRoot(app = app)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            app.syncClient.refreshPhoneConnection()
            app.syncClient.requestFullState()
        }
    }
}
