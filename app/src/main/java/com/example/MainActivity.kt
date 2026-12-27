package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AddonsViewModel
import com.example.ui.CineRoamRoot
import com.example.ui.CineRoamViewModel
import com.example.ui.theme.CineRoamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val container = (application as CineRoamApp).container
        setContent {
            CineRoamTheme {
                val vm: CineRoamViewModel = viewModel(
                    factory = CineRoamViewModel.Factory(container)
                )
                val addonsVm: AddonsViewModel = viewModel(
                    factory = AddonsViewModel.Factory(container)
                )
                CineRoamRoot(viewModel = vm, addonsViewModel = addonsVm)
            }
        }
    }
}
