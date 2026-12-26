package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.DispatchDatabase
import com.example.data.DispatchRepository
import com.example.ui.DispatchApp
import com.example.ui.DispatchViewModel
import com.example.ui.theme.TruckDispatchTheme

class MainActivity : ComponentActivity() {
  private val viewModel: DispatchViewModel by viewModels {
    val db = DispatchDatabase.getInstance(applicationContext)
    val repo = DispatchRepository(db.dispatchDao())
    DispatchViewModel.Factory(repo)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      TruckDispatchTheme {
        DispatchApp(viewModel = viewModel)
      }
    }
  }
}
