package com.example.restaurant.ui.theme.viewmodel

import androidx.lifecycle.ViewModel
import com.example.restaurant.ui.theme.Model.CartItem
import com.example.restaurant.ui.theme.Model.MenuItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CustomerViewModel : ViewModel() {
    private val db = FirebaseDatabase.getInstance().reference

    private val _menuItems = MutableStateFlow<List<MenuItem>>(emptyList())
    val menuItems: StateFlow<List<MenuItem>> = _menuItems

    private val _cart = MutableStateFlow<List<MenuItem>>(emptyList())
    val cart: StateFlow<List<MenuItem>> = _cart

    init {
        loadMenuItems()
    }

    private fun loadMenuItems() {
        db.child("genki_cycles").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(MenuItem::class.java) }
                _menuItems.value = items
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun increaseQuantity(item: MenuItem) {
        val updatedCart = _cart.value.map {
            if (it.tenMon == item.tenMon) it.copy(soLuong = it.soLuong + 1) else it
        }
        _cart.value = updatedCart
    }

    fun decreaseQuantity(item: MenuItem) {
        val updatedCart = _cart.value.mapNotNull {
            when {
                it.tenMon == item.tenMon && it.soLuong > 1 -> it.copy(soLuong = it.soLuong - 1)
                it.tenMon == item.tenMon -> null
                else -> it
            }
        }
        _cart.value = updatedCart
    }


    fun addToCart(item: MenuItem) {
        _cart.value = _cart.value + item
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun searchMenu(query: String): List<MenuItem> {
        return _menuItems.value.filter {
            it.tenMon.contains(query, ignoreCase = true)
        }
    }
    fun removeFromCart(item: MenuItem) {
        _cart.value = _cart.value.filterNot { it.tenMon == item.tenMon }
    }
}
