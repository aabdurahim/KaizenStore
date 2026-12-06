package com.example.kaizenstore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kaizenstore.ui.KaizenApp
import com.example.kaizenstore.ui.theme.KaizenTheme
import com.example.kaizenstore.viewmodel.KaizenViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KaizenTheme {
                val vm: KaizenViewModel = viewModel()
                KaizenApp(vm)
            }
        }
    }
}
