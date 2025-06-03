package com.example.restaurant.ui.theme.Model

data class Order(
    val id: String = "",
    val userId: String = "",
    val timestamp: String = "",
    val items: Map<String, OrderItem> = emptyMap(),
    val total: Int = 0
)