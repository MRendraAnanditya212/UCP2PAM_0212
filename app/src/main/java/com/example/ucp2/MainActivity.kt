package com.example.ucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2.navigation.TernakKuNavGraph
import com.example.ucp2.ui.theme.TernakKuTheme

/**
 * Activity tunggal (Single-Activity) untuk aplikasi manajemen ternak TernakKU.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TernakKuApplication
        setContent {
            TernakKuTheme {
                TernakKuNavGraph(app = app)
            }
        }
    }
}
