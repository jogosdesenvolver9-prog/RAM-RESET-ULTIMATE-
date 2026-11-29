package com.kaikodev.ramreset

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kaikodev.ramreset.ui.RamResetApp
import com.kaikodev.ramreset.ui.RamViewModel
import com.kaikodev.ramreset.ui.theme.RamResetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RamResetTheme {
                RamResetApp(viewModel = viewModel<RamViewModel>())
            }
        }
    }
}
