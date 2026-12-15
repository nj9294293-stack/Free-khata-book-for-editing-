package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.StudioKhataDatabase
import com.example.data.StudioKhataRepository
import com.example.ui.StudioKhataScreen
import com.example.ui.StudioKhataViewModel
import com.example.ui.StudioKhataViewModelFactory
import com.example.ui.theme.StudioKhataTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val database = StudioKhataDatabase.getInstance(applicationContext)
        val repository = StudioKhataRepository(database.khataDao())
        val viewModelFactory = StudioKhataViewModelFactory(repository)

        setContent {
            StudioKhataTheme {
                val viewModel: StudioKhataViewModel = viewModel(factory = viewModelFactory)
                StudioKhataScreen(viewModel = viewModel)
            }
        }
    }
}
