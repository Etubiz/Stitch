package com.etubi.stitch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.etubi.stitch.navigation.AppRoot
import com.etubi.stitch.ui.theme.StitchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StitchTheme {
                AppRoot()
            }
        }
    }
}