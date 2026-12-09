package com.eartraining

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.eartraining.ui.EmptyThemeScreen
import com.eartraining.ui.theme.EarTrainingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EarTrainingTheme {
                EmptyThemeScreen()
            }
        }
    }
}
