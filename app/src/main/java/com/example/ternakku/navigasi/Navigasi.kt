package com.example.ternakku.navigasi

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.view.FormHewanScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

object RuteNavigasi {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "detail/{hewanId}"
    const val TAMBAH = "tambah"
    const val EDIT = "edit/{hewanId}"

    fun detailRoute(id: Int) = "detail/$id"
    fun editRoute(id: Int) = "edit/$id"
}

@Composable
fun TernakNavigasi(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val navController = rememberNavController()
    val startDestination = if (authViewModel.isLoggedIn()) {
        RuteNavigasi.HOME
    } else {
        RuteNavigasi.LOGIN
    }

    val kembaliKeLogin = {
        navController.navigate(RuteNavigasi.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(RuteNavigasi.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(RuteNavigasi.HOME) {
                        popUpTo(RuteNavigasi.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(RuteNavigasi.REGISTER)
                }
            )
        }

        composable(RuteNavigasi.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(RuteNavigasi.HOME) {
            HomeScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onItemClick = { id ->
                    navController.navigate(RuteNavigasi.detailRoute(id))
                },
                onAddClick = {
                    navController.navigate(RuteNavigasi.TAMBAH)
                },
                onLogout = kembaliKeLogin
            )
        }

        composable(
            route = RuteNavigasi.DETAIL,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            DetailHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onEditClick = { id ->
                    navController.navigate(RuteNavigasi.editRoute(id))
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onUnauthorized = kembaliKeLogin
            )
        }

        composable(RuteNavigasi.TAMBAH) {
            FormHewanScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onUnauthorized = kembaliKeLogin
            )
        }

        composable(
            route = RuteNavigasi.EDIT,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            FormHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onUnauthorized = kembaliKeLogin
            )
        }
    }
}