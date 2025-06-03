package com.example.restaurant.ui.theme.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.restaurant.ui.theme.viewmodel.FirebaseAuthViewModel

@Composable
fun AdminHomeScreen(
    viewModel: FirebaseAuthViewModel,
    navController: NavHostController
) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Trang chủ Admin", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Button(onClick = {
            // Chuyển hướng sang màn hình quản trị
            navController.navigate("adminNav")
        }) {
            Text("Vào quản trị")
        }

        Spacer(Modifier.height(16.dp))

        Button(onClick = { viewModel.logout() }) {
            Text("Đăng xuất")
        }
    }
}
