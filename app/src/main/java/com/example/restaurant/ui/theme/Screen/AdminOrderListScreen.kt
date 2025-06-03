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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.restaurant.ui.theme.viewmodel.AdminViewModel

@Composable
fun AdminOrderListScreen(viewModel: AdminViewModel) {
    val orders by viewModel.orders.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadOrders() }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(orders) { order ->
            Card(modifier = Modifier.padding(vertical = 8.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Mã đơn: ${order.id}", fontWeight = FontWeight.Bold)
                    Text("Khách hàng: ${order.userId}")
                    Text("Thời gian: ${order.timestamp}")
                    order.items.forEach { (_, item) ->
                        Text("${item.name} x${item.quantity} - ${item.price}đ")
                    }
                    Text("Tổng cộng: ${order.total}đ", modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}
