package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.local.TokenManager
import com.example.ternakku.navigasi.TernakNavigasi
import com.example.ternakku.repositori.TernakRepository
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val repository = TernakRepository(tokenManager)

        setContent {
            TernakKUTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.provideFactory(repository)
                )
                val hewanViewModel: HewanViewModel = viewModel(
                    factory = HewanViewModel.provideFactory(repository)
                )

                TernakNavigasi(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}