package com.gabrielfreire.wardex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gabrielfreire.wardex.ui.navigation.WardexNavHost
import com.gabrielfreire.wardex.ui.theme.WardexTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WardexTheme {
                WardexNavHost()
            }
        }
    }
}
