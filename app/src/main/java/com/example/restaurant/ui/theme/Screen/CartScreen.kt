package com.example.restaurant.ui.theme.Screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.restaurant.ui.theme.viewmodel.CustomerViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@Composable
fun CartScreen(viewModel: CustomerViewModel, onCheckoutSuccess: () -> Unit, onBack: () -> Unit) {
    val cartItems by viewModel.cart.collectAsState()


    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { onBack() }) {
                Text("← Quay lại")
            }
            Spacer(Modifier.width(16.dp))
            Text("Giỏ hàng", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cartItems) { item ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = rememberAsyncImagePainter(item.anhUrl),
                            contentDescription = null,
                            modifier = Modifier.size(60.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(item.tenMon)
                            Text("${item.giaTien} VNĐ")

                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.decreaseQuantity(item) }) {
                            Icon(Icons.Default.Remove, contentDescription = "Giảm")
                        }

                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(40.dp), // Chiều cao tương đương IconButton
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${item.soLuong}",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        IconButton(onClick = { viewModel.increaseQuantity(item) }) {
                            Icon(Icons.Default.Add, contentDescription = "Tăng")
                        }

                        IconButton(onClick = { viewModel.removeFromCart(item) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa")
                        }
                    }
                }
            }
        }



        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"
                val orderId = FirebaseDatabase.getInstance().reference.child("orders").push().key ?: return@Button

                val order = mapOf(
                    "userId" to userId,
                    "items" to cartItems.map {
                        mapOf(
                            "tenMon" to it.tenMon,
                            "giaTien" to it.giaTien,
                            "soLuong" to it.soLuong,
                            "anhUrl" to it.anhUrl
                        )
                    },
                    "total" to cartItems.sumOf { (it.giaTien.toIntOrNull() ?: 0) * it.soLuong },
                    "timestamp" to System.currentTimeMillis()
                )

                FirebaseDatabase.getInstance().reference
                    .child("orders")
                    .child(orderId)
                    .setValue(order)

                viewModel.clearCart()
                onCheckoutSuccess()
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Thanh toán")
        }

    }
}
