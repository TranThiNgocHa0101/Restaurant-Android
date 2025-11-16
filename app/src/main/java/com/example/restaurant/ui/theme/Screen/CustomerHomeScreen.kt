package com.example.restaurant.ui.theme.Screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.restaurant.ui.theme.viewmodel.CustomerViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.layout.ContentScale
import androidx.navigation.NavController
import androidx.compose.foundation.layout.Box


@Composable
fun CustomerHomeScreen(viewModel: CustomerViewModel = viewModel(),
                       navController: NavController
) {
    val menuItems by viewModel.menuItems.collectAsState()
    val searchQuery = remember { mutableStateOf("")}

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Menu", style = MaterialTheme.typography.headlineMedium)

            // Nút giỏ hàng là icon
            IconButton(onClick = { navController.navigate("cart") }) {
                BadgedBox(badge = {

                        Badge { Text("${viewModel.cart.collectAsState().value.size}") }
                }) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Giỏ hàng"
                    )
                }
            }
        }

        OutlinedTextField(
            value = searchQuery.value,
            onValueChange = { searchQuery.value = it },
            label = { Text("Tìm món...") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        )

        val filteredItems = if (searchQuery.value.isNotBlank()) {
            viewModel.searchMenu(searchQuery.value)
        } else {
            menuItems
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(filteredItems) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(8.dp)) {
                        Image(
                            painter = rememberAsyncImagePainter(item.anhUrl),
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.tenMon, style = MaterialTheme.typography.titleMedium)
                            Text(item.moTa, style = MaterialTheme.typography.bodySmall)
                            Text("${item.giaTien} VNĐ", style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(onClick = { viewModel.addToCart(item) }) {
                            Text("Thêm")
                        }
                    }
                }
            }
        }
    }
}

