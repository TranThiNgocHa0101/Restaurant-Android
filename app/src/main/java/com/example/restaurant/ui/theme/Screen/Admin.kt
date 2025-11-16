@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.restaurant.ui.theme.Screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.restaurant.ui.theme.viewmodel.GenkiAddViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class User(
    val id: String = "",
    val email: String = "",
    val name: String = "",
    val role: String = ""
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AdminScreen() {
    var currentScreen by remember { mutableStateOf("admin") } // Trạng thái màn hình hiện tại

    when (currentScreen) {
        "admin" -> {
            AdminContent(
                onAddClick = { currentScreen = "genki_add" },
                onHomeClick = { currentScreen = "admin" },
                onCycleManaClick = { currentScreen = "quan_ly_mon_an" },

            )
        }
        "genki_add" -> {
            val genkiAddViewModel: GenkiAddViewModel = viewModel()
            GenkiAddScreen(
                viewModel = genkiAddViewModel,
                onExit = { currentScreen = "admin" },
                onSignOut = { /* Đăng xuất */ }
            )
        }
        "quan_ly_mon_an" -> {
            QuanLyMonAnScreen {
                QuanLyMonAnScreen(
                    onExit = { currentScreen = "admin" }
                )
            }
        }
    }
}

@Composable
fun AdminContent(
    onAddClick: () -> Unit,
    onHomeClick: () -> Unit,
    onCycleManaClick: () -> Unit,
) {
    val db = remember { FirebaseFirestore.getInstance() }
    var userList by remember { mutableStateOf(listOf<User>()) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var editingUser by remember { mutableStateOf<User?>(null) }
    var showAddUserDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit, userList.size) {
        try {
            val snapshot = db.collection("users").get().await()
            userList = snapshot.documents.map { doc ->
                User(
                    id = doc.id,
                    email = doc.getString("email") ?: "",
                    name = doc.getString("name") ?: "",
                    role = doc.getString("role") ?: ""
                )
            }
            loading = false
        } catch (e: Exception) {
            errorMessage = e.message
            loading = false
        }
    }

    Scaffold(
        bottomBar = {
            AdminFooterBar(
                onHomeClick = onHomeClick,
                onCycleManaClick = onCycleManaClick,
                onAddClick = onAddClick // Chuyển hướng đến GenkiAddScreen
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .background(Color(0xFFF8F9FA))
        ){
            Text(
                "👩‍💼 Management User",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(bottom = 20.dp, top = 20.dp, start = 20.dp, end = 20.dp)
                    .border(
                        width = 2.dp,
                        color = Color.Black,
                        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                    )
                    .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                color = Color(0xFF37474F)
            )

            if (showAddUserDialog) {
                AddUserDialog(
                    onDismiss = { showAddUserDialog = false },
                    onSave = { email, name, role ->
                        val newUser = hashMapOf(
                            "email" to email,
                            "name" to name,
                            "role" to role
                        )

                        db.collection("users")
                            .add(newUser)
                            .addOnSuccessListener { documentReference ->
                                val createdUser = User(
                                    id = documentReference.id,
                                    email = email,
                                    name = name,
                                    role = role
                                )
                                userList = userList + createdUser
                                showAddUserDialog = false
                            }
                            .addOnFailureListener { e ->
                                errorMessage = "Thêm thất bại: ${e.message}"
                            }
                    }
                )
            }

            // 👉 Nút "Thêm người dùng"
            Button(
                onClick = { showAddUserDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("➕ Thêm người dùng", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (errorMessage != null) {
                Text("❌ Lỗi: $errorMessage", color = Color.Red)
            } else {
                Column(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFECEFF1), shape = RoundedCornerShape(8.dp))
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TableHeaderCell("ID")
                        TableHeaderCell("Email")
                        TableHeaderCell("Tên")
                        TableHeaderCell("Quyền")
                        TableHeaderCell("Thao tác")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    userList.forEach { user ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TableCell(user.id)
                                TableCell(user.email)
                                TableCell(user.name)
                                TableCell(user.role)

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            editingUser = user
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("✏️ Sửa", color = Color.Black)
                                    }

                                    Button(
                                        onClick = {
                                            db.collection("users").document(user.id)
                                                .delete()
                                                .addOnSuccessListener {
                                                    userList = userList.filterNot { it.id == user.id }
                                                }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("🗑️ Xóa", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dialog sửa user
            if (editingUser != null) {
                EditUserDialog(
                    user = editingUser!!,
                    onDismiss = { editingUser = null },
                    onSave = { updatedUser ->
                        db.collection("users").document(updatedUser.id)
                            .set(updatedUser)
                            .addOnSuccessListener {
                                userList = userList.map {
                                    if (it.id == updatedUser.id) updatedUser else it
                                }
                                editingUser = null
                            }
                    }
                )
            }
        }
    }
}

@Composable
fun TableHeaderCell(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        modifier = Modifier
            .width(120.dp)
            .padding(4.dp),
        textAlign = TextAlign.Center,
        color = Color(0xFF263238)
    )
}

@Composable
fun TableCell(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        modifier = Modifier
            .width(120.dp)
            .padding(4.dp),
        textAlign = TextAlign.Center,
        color = Color(0xFF455A64)
    )
}

@Composable
fun EditUserDialog(
    user: User,
    onDismiss: () -> Unit,
    onSave: (User) -> Unit
) {
    var email by remember { mutableStateOf(user.email) }
    var name by remember { mutableStateOf(user.name) }
    var role by remember { mutableStateOf(user.role) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Chỉnh sửa người dùng",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF2E7D32)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF4CAF50),
                        focusedLabelColor = Color(0xFF4CAF50)
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF4CAF50),
                        focusedLabelColor = Color(0xFF4CAF50)
                    )
                )


                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = role,
                    onValueChange = { /* Không cho sửa role */ },
                    label = { Text("Quyền") },
                    singleLine = true,
                    enabled = false, // disable để không sửa được role
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        disabledTextColor = Color.Black,
                        disabledBorderColor = Color(0xFF81C784),
                        disabledLabelColor = Color(0xFF4CAF50)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(user.copy(email = email, name = name, role = role))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text("Lưu", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = Color(0xFF4CAF50))
            }
        }
    )
}
@Composable
fun AddUserDialog(
    onDismiss: () -> Unit,
    onSave: (email: String, name: String, role: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("customer") } // ✅ Mặc định là "customer"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Thêm người dùng mới",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF1E88E5)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE3F2FD), shape = RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF1E88E5),
                        focusedLabelColor = Color(0xFF1E88E5)
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF1E88E5),
                        focusedLabelColor = Color(0xFF1E88E5)
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Customer",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEEEEEE), RoundedCornerShape(4.dp))
                        .padding(15.dp),
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalRole = if (role.isBlank()) "customer" else role // ✅ Bảo vệ mặc định
                    onSave(email, name, "customer")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
            ) {
                Text("Lưu", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = Color(0xFF1E88E5))
            }
        }
    )
}
@Composable
fun AdminFooterBar(
    onHomeClick: () -> Unit,
    onCycleManaClick: () -> Unit,
    onAddClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        BottomAppBar(
            containerColor = Color(0xFFE0F7FF),
            tonalElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Nút Home
                FloatingActionButton(
                    onClick = onHomeClick,
                    modifier = Modifier.size(56.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = "Trang chủ",
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                }

                // Nút Quản lý chu trình
                FloatingActionButton(
                    onClick = onCycleManaClick,
                    modifier = Modifier.size(56.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = "Quản lý chu trình",
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                }
            }
        }

        // Nút thêm điểm danh ở giữa và nhô cao hơn
        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .size(72.dp)
                .align(Alignment.BottomCenter)
                .offset(y = (-50).dp), // Nhô cao hơn bằng cách offset
            containerColor = MaterialTheme.colorScheme.primary,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PostAdd,
                contentDescription = "Thêm điểm danh",
                modifier = Modifier.size(34.dp),
                tint = Color.White
            )
        }
    }
}