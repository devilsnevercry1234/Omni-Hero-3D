package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppRoot
import com.example.ui.theme.OmniHeroTheme
import com.example.viewmodel.OmniHeroViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OmniHeroTheme {
                val vm: OmniHeroViewModel = viewModel()
                AppRoot(viewModel = vm)
            }
        }
    }
}
