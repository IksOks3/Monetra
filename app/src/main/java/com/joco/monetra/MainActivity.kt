package com.joco.monetra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.joco.monetra.ui.navigation.MonetraNavGraph
import com.joco.monetra.ui.theme.MonetraTheme

// Main activity that launches the Monetra app.
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enables drawing behind system bars.
        enableEdgeToEdge()

        // Sets the app UI content using Compose.
        setContent {

            // Applies custom app theme.
            MonetraTheme {

                // Starts the main navigation graph.
                MonetraNavGraph()
            }
        }
    }
}