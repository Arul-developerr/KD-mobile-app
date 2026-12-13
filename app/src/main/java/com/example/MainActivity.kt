package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.firebase.configureAppCheck

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE any Firebase call or ViewModel creation.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ThulirApp()
        }
    }
}
