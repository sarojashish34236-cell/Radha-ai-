package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.firebase.configureAppCheck
import com.example.ui.RadhaApp
import com.example.ui.theme.RadhaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE any UI, ViewModels, or AI calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            RadhaTheme {
                RadhaApp()
            }
        }
    }
}
