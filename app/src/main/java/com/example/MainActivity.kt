package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.SCAIDatabase
import com.example.data.SCAIRepository
import com.example.ui.SCAIScreen
import com.example.ui.SCAIViewModel
import com.example.ui.SCAIViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Room Database, DAO and Repository
    val database = SCAIDatabase.getDatabase(this)
    val dao = database.scaiDao()
    val repository = SCAIRepository(dao)

    // Instantiate our ViewModel with its Factory
    val viewModel: SCAIViewModel by viewModels {
      SCAIViewModelFactory(application, repository)
    }

    setContent {
      MyApplicationTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
          // Render the main dashboard screen within the scaffold padding
          SCAIScreen(viewModel = viewModel)
        }
      }
    }
  }
}

