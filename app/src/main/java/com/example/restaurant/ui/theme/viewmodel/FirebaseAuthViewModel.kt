package com.example.restaurant.ui.theme.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FirebaseAuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _userRole = MutableStateFlow<String?>(null) // admin hoặc customer
    val userRole: StateFlow<String?> = _userRole

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun register(email: String, password: String, name: String, role: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val uid = auth.currentUser?.uid ?: return@addOnSuccessListener
                val userData = hashMapOf(
                    "email" to email,
                    "name" to name,
                    "role" to role
                )
                db.collection("users").document(uid).set(userData)
                    .addOnSuccessListener { _userRole.value = role }
                    .addOnFailureListener { _error.value = it.message }
            }
            .addOnFailureListener {
                _error.value = it.message
            }
    }

    fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val uid = auth.currentUser?.uid ?: return@addOnSuccessListener
                db.collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        _userRole.value = doc.getString("role")
                    }
                    .addOnFailureListener { _error.value = it.message }
            }
            .addOnFailureListener {
                _error.value = it.message
            }
    }

    fun logout() {
        auth.signOut()
        _userRole.value = null
    }

    fun clearError() {
        _error.value = null
    }
}
