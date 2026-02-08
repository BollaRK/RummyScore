package com.example.rummyscore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import com.example.rummyscore.ui.LocalAppContainer
import com.example.rummyscore.ui.RummyScoreApp
import com.example.rummyscore.ui.theme.RummyScoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as RummyScoreApplication).container
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                RummyScoreTheme {
                    Surface {
                        RummyScoreApp()
                    }
                }
            }
        }
    }
}
