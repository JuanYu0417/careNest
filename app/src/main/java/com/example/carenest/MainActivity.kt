package com.example.carenest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.carenest.ui.navigation.CareNestNavHost
import com.example.carenest.ui.theme.CareNestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareNestTheme {
                CareNestNavHost()
            }
        }
    }
}
