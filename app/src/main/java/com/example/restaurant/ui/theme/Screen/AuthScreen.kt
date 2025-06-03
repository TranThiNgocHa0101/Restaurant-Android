package com.example.restaurant.ui.theme.Screen

import ads_mobile_sdk.h5
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.restaurant.ui.theme.viewmodel.FirebaseAuthViewModel

@Composable
fun AuthScreen(viewModel: FirebaseAuthViewModel) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("customer") }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(if (isLogin) "Đăng nhập" else "Đăng ký", style = MaterialTheme.typography.headlineMedium)

        if (!isLogin) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên") })
            Spacer(Modifier.height(8.dp))
            DropdownMenuRoleSelector(role) { role = it }
        }

        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Mật khẩu") })

        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            if (isLogin) {
                viewModel.login(email, password)
            } else {
                viewModel.register(email, password, name, role)
            }
        }) {
            Text(if (isLogin) "Đăng nhập" else "Đăng ký")
        }

        TextButton(onClick = { isLogin = !isLogin }) {
            Text(if (isLogin) "Chưa có tài khoản? Đăng ký" else "Đã có tài khoản? Đăng nhập")
        }
    }
}

@Composable
fun DropdownMenuRoleSelector(selectedRole: String, onRoleSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val roles = listOf("customer", "admin")

    Box {
        OutlinedTextField(
            value = selectedRole,
            onValueChange = {},
            label = { Text("Vai trò") },
            readOnly = true,
            modifier = Modifier.fillMaxWidth().clickable { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            roles.forEach {
                DropdownMenuItem(
                    text = { Text(it) },
                    onClick = {
                        onRoleSelected(it)
                        expanded = false
                    }
                )
            }
        }
    }
}
