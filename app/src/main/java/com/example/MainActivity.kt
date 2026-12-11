package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.TradeViewModel
import com.example.ui.TradeswayApp
import com.example.ui.theme.TradeswayTheme

class MainActivity : ComponentActivity() {
    private val viewModel: TradeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TradeswayTheme {
                TradeswayApp(viewModel = viewModel)
            }
        }
    }
}
