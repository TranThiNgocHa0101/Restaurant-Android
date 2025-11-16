package com.example.restaurant.ui.theme.viewmodel

import androidx.lifecycle.ViewModel
import com.example.restaurant.ui.theme.Model.MenuItem
import com.example.restaurant.ui.theme.Model.Order
import com.example.restaurant.ui.theme.Model.User
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AdminViewModel : ViewModel() {
    private val db = FirebaseDatabase.getInstance().reference

    private val _menuItems = MutableStateFlow<List<MenuItem>>(emptyList())
    val menuItems: StateFlow<List<MenuItem>> = _menuItems
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users

    fun loadMenuItems() {
        db.child("genki_cycles").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val result = snapshot.children.mapNotNull { it.getValue(MenuItem::class.java) }
                _menuItems.value = result
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun addOrUpdateMenuItem(itemId: String?, menuItem: MenuItem) {
        val id = itemId ?: db.child("genki_cycles").push().key ?: return
        db.child("genki_cycles").child(id).setValue(menuItem)
    }

    fun loadOrders() {
        db.child("orders").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val result = snapshot.children.mapNotNull { it.getValue(Order::class.java)?.copy(id = it.key ?: "") }
                _orders.value = result
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun loadUsers() {
        db.child("users").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val result = snapshot.children.mapNotNull { it.getValue(User::class.java) }
                _users.value = result
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
