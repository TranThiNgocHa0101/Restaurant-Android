package com.example.restaurant.ui.theme.Screen

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.restaurant.ui.theme.viewmodel.AdminViewModel
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun AdminNavHost(viewModel: AdminViewModel) {
    val internalNavController = rememberNavController()

    val items = listOf(
        NavItem("menulist", "Menu", Icons.AutoMirrored.Filled.List),
        NavItem("orders", "Orders", Icons.Filled.ShoppingCart),
        NavItem("users", "Users", Icons.Filled.Person),
        NavItem("addItem", "Add", Icons.Filled.Add)
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by internalNavController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            NavigationBar {
                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentRoute == item.route,
                        onClick = {
                            if (currentRoute != item.route) {
                                internalNavController.navigate(item.route) {
                                    popUpTo(internalNavController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = internalNavController,
            startDestination = "menulist",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("menulist") {
                AdminMenuListScreen(viewModel)
            }
            composable("orders") {
                AdminOrderListScreen(viewModel)
            }
            composable("users") {
                AdminUserListScreen(viewModel)
            }
            composable("addItem") {
                AdminAddEditMenuItemScreen(
                    viewModel = viewModel,
                    onSaveSuccess = { internalNavController.navigate("orders") }
                )
            }
        }
    }
}

data class NavItem(val route: String, val label: String, val icon: ImageVector)