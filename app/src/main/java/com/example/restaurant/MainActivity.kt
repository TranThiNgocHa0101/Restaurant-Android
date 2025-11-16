package com.example.restaurant

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.restaurant.ui.theme.Screen.*
import com.example.restaurant.ui.theme.viewmodel.AdminViewModel
import com.example.restaurant.ui.theme.viewmodel.CustomerViewModel
import com.example.restaurant.ui.theme.viewmodel.FirebaseAuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val navController = rememberNavController()
            val authViewModel: FirebaseAuthViewModel = viewModel()
            val adminViewModel: AdminViewModel = viewModel()
            val customerViewModel : CustomerViewModel = viewModel()
            val userRole by authViewModel.userRole.collectAsState()
            val error by authViewModel.error.collectAsState()

            NavHost(navController = navController, startDestination = "home") {
                composable("home") {
                    when {
                        userRole == null || userRole!!.isEmpty() -> {
                            AuthScreen(authViewModel)
                        }
                        userRole == "admin" -> {
                            AdminHomeScreen(authViewModel, navController)
                        }
                        userRole == "customer" -> {
                            CustomerHomeScreen(viewModel = customerViewModel, navController = navController)
                        }
                        else -> {
                            AuthScreen(authViewModel)
                        }
                    }
                }
                composable("adminNav") {
                    AdminScreen()
                }
                composable("cart") {
                    CartScreen(
                        viewModel = customerViewModel,
                        onCheckoutSuccess = {
                            navController.popBackStack("home", inclusive = false)
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

            }

            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                authViewModel.clearError()
            }
        }
    }
}