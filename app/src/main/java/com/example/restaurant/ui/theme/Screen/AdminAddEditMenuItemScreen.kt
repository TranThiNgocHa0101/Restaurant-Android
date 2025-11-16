package com.example.restaurant.ui.theme.Screen


import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.restaurant.ui.theme.Model.MenuItem
import com.example.restaurant.ui.theme.viewmodel.AdminViewModel
import com.example.restaurant.ui.theme.viewmodel.toFile
import com.example.restaurant.ui.theme.viewmodel.uploadImageToCloudinary

@Composable
fun AdminAddEditMenuItemScreen(
    viewModel: AdminViewModel,
    itemId: String? = null,
    existingItem: MenuItem? = null,
    onSaveSuccess: () -> Unit
) {
    var name by remember { mutableStateOf(existingItem?.tenMon ?: "") }
    var price by remember { mutableStateOf(existingItem?.giaTien?.toString() ?: "") }
    var description by remember { mutableStateOf(existingItem?.moTa ?: "") }
    var imageUrl by remember { mutableStateOf(existingItem?.anhUrl ?: "") }

    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                val file = it.toFile(context)
                uploadImageToCloudinary(
                    file,
                    onSuccess = { uploadedUrl -> imageUrl = uploadedUrl },
                    onError = {}
                )
            }
        }
    )

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        OutlinedTextField(value = name, onValueChange = { price= it }, label = { Text("Tên món") })
        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Giá") })
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Mô tả") })

        Button(onClick = {
            launcher.launch("image/*")
        }) {
            Text("Tải ảnh lên")
        }

        if (imageUrl.isNotEmpty()) {
            AsyncImage(model = imageUrl, contentDescription = null, modifier = Modifier.height(120.dp))
        }

        Button(
            onClick = {
                val menuItem = MenuItem(
                    tenMon = name,
                    giaTien = (price.toIntOrNull() ?: 0).toString(),
                    moTa = description,
                    anhUrl = imageUrl
                )
                viewModel.addOrUpdateMenuItem(itemId, menuItem)
                onSaveSuccess()
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Lưu")
        }
    }
}
