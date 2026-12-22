package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.TVMegaApp
import com.example.viewmodels.TVMegaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TVMegaApplication).container
        val viewModel = ViewModelProvider(
            this,
            TVMegaViewModel.Factory(
                catalogRepository = container.catalogRepository,
                userDataRepository = container.userDataRepository,
                preferencesManager = container.preferencesManager,
                networkMonitor = container.networkMonitor,
            ),
        )[TVMegaViewModel::class.java]

        setContent {
            TVMegaApp(viewModel = viewModel)
        }
    }
}
