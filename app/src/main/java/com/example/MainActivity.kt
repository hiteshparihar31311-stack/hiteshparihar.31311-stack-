package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.example.ui.HinoyaAppShell
import com.example.ui.HinoyaViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = HinoyaViewModel(application)
        setContent {
            MyApplicationTheme {
                val configuration = LocalConfiguration.current
                val isExpanded = configuration.screenWidthDp >= 600

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HinoyaAppShell(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize(),
                        isExpandedScreen = isExpanded
                    )
                }
            }
        }
    }
}
