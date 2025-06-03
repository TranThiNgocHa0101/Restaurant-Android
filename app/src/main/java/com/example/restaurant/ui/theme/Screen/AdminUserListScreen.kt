package com.example.restaurant.ui.theme.Screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.restaurant.ui.theme.viewmodel.AdminViewModel

@Composable
fun AdminUserListScreen(viewModel: AdminViewModel) {
    val users by viewModel.users.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadUsers() }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(users) { user ->
            Card(modifier = Modifier.padding(vertical = 8.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Email: ${user.email}")
                    Text("Vai trò: ${user.role}")
                    Text("UID: ${user.uid}")
                }
            }
        }
    }
}
