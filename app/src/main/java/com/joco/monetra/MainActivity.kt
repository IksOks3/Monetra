package com.joco.monetra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.joco.monetra.ui.navigation.MonetraNavGraph
import com.joco.monetra.ui.theme.MonetraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MonetraTheme {
                MonetraNavGraph()
            }
        }
    }
}