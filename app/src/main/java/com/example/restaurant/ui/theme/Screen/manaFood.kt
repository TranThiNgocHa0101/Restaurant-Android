package com.example.restaurant.ui.theme.Screen

import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.restaurant.ui.theme.viewmodel.GenkiAddViewModel
import com.google.firebase.database.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.InputStream

// Data class đại diện món ăn
data class MonAn(
    val id: String = "",
    val tenMon: String = "",
    val moTa: String = "",
    val giaTien: String = "",
    val anhUrl: String = ""  // URL ảnh món ăn
)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun QuanLyMonAnScreen(onExit: @Composable () -> Unit) {
    var currentScreen by remember { mutableStateOf("quan_ly_mon_an") } // Theo dõi màn hình hiện tại
    val dbRef = remember { FirebaseDatabase.getInstance().reference.child("genki_cycles") }
    var monAnList by remember { mutableStateOf(listOf<MonAn>()) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var editingMonAn by remember { mutableStateOf<MonAn?>(null) }
    var showAddMonAnDialog by remember { mutableStateOf(false) }

    // Hàm lấy danh sách món ăn từ Firebase
    fun getMonAnFlow() = callbackFlow<List<MonAn>> {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<MonAn>()
                for (child in snapshot.children) {
                    val id = child.key ?: ""
                    val tenMon = child.child("tenMon").getValue(String::class.java) ?: ""
                    val moTa = child.child("moTa").getValue(String::class.java) ?: ""
                    val giaTien = child.child("giaTien").getValue(String::class.java) ?: ""
                    val anhUrl = child.child("anhUrl").getValue(String::class.java) ?: ""
                    list.add(MonAn(id, tenMon, moTa, giaTien, anhUrl))
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        dbRef.addValueEventListener(listener)
        awaitClose { dbRef.removeEventListener(listener) }
    }

    LaunchedEffect(Unit) {
        try {
            getMonAnFlow().collectLatest {
                monAnList = it
                loading = false
            }
        } catch (e: Exception) {
            errorMessage = e.message
            loading = false
        }
    }

    Scaffold(
        bottomBar = {
            AdminFooterBar(
                onHomeClick = { currentScreen = "admin" }, // Chuyển đến màn hình Admin
                onCycleManaClick = { currentScreen = "quan_ly_mon_an" }, // Ở lại màn hình hiện tại
                onAddClick = { currentScreen = "genki_add" } // Chuyển đến GenkiAddScreen
            )
        }
    ) { innerPadding ->
        when (currentScreen) {
            "quan_ly_mon_an" -> {
                // Nội dung chính cho việc quản lý món ăn
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(innerPadding)
                        .padding(16.dp)
                        .background(Color(0xFFF8F9FA))
                ) {
                    Text(
                        "🍽️ Quản lý món ăn",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(bottom = 20.dp, top = 20.dp)
                            .border(2.dp, Color.Black, shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        color = Color(0xFF37474F)
                    )

                    // Hiển thị hộp thoại thêm món ăn
                    if (showAddMonAnDialog) {
                        AddMonAnDialog(
                            onDismiss = { showAddMonAnDialog = false },
                            onSave = { tenMon, moTa, giaTien, anhUrl ->
                                val newKey = dbRef.push().key
                                if (newKey != null) {
                                    val monAnMoi = MonAn(newKey, tenMon, moTa, giaTien, anhUrl)
                                    dbRef.child(newKey).setValue(monAnMoi)
                                        .addOnSuccessListener { showAddMonAnDialog = false }
                                        .addOnFailureListener { e -> errorMessage = "Thêm thất bại: ${e.message}" }
                                } else {
                                    errorMessage = "Không thể tạo món mới."
                                }
                            }
                        )
                    }

                    // Nút để hiển thị hộp thoại thêm món ăn
                    Button(
                        onClick = { showAddMonAnDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("➕ Thêm món ăn", color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Hiển thị chỉ báo tải hoặc thông báo lỗi
                    if (loading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else if (errorMessage != null) {
                        Text("❌ Lỗi: $errorMessage", color = Color.Red)
                    } else {
                        // Hiển thị danh sách món ăn
                        Column(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .fillMaxWidth()
                        ) {
                            // Header cho bảng
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFECEFF1), shape = RoundedCornerShape(8.dp))
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                TableHeaderCell("ID")
                                TableHeaderCell("Tên món")
                                TableHeaderCell("Mô tả")
                                TableHeaderCell("Giá tiền")
                                TableHeaderCell("Ảnh")
                                TableHeaderCell("Thao tác")
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Hiển thị từng món ăn
                            monAnList.forEach { monAn ->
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
                                        TableCell(monAn.id)
                                        TableCell(monAn.tenMon)
                                        TableCell(monAn.moTa)
                                        TableCell(monAn.giaTien)

                                        // Hiển thị ảnh
                                        Box(
                                            modifier = Modifier
                                                .width(120.dp)
                                                .height(80.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.LightGray),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (monAn.anhUrl.isNotBlank()) {
                                                AsyncImage(
                                                    model = monAn.anhUrl,
                                                    contentDescription = "Ảnh món ăn",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(180.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                                                )
                                            } else {
                                                Text(
                                                    "Không có ảnh",
                                                    fontSize = 12.sp,
                                                    color = Color.DarkGray,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { editingMonAn = monAn },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("✏️ Sửa", color = Color.Black)
                                            }

                                            Button(
                                                onClick = {
                                                    dbRef.child(monAn.id).removeValue()
                                                        .addOnFailureListener { e -> errorMessage = "Xóa thất bại: ${e.message}" }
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


                    if (editingMonAn != null) {
                        EditMonAnDialog(
                            monAn = editingMonAn!!,
                            onDismiss = { editingMonAn = null },
                            onSave = { updatedMonAn ->
                                dbRef.child(updatedMonAn.id).setValue(updatedMonAn)
                                    .addOnSuccessListener { editingMonAn = null }
                                    .addOnFailureListener { e -> errorMessage = "Cập nhật thất bại: ${e.message}" }
                            }
                        )
                    }
                }
            }
            "genki_add" -> {

                val genkiAddViewModel: GenkiAddViewModel = viewModel()
                GenkiAddScreen(
                    viewModel = genkiAddViewModel,
                    onExit = { currentScreen = "admin"},
                    onSignOut = { currentScreen="quan_ly_mon_an" }
                )

            }
            "adminNav"-> {
                AdminScreen()
            }


        }
    }
}


@Composable
fun AddMonAnDialog(
    onDismiss: () -> Unit,
    onSave: (tenMon: String, moTa: String, giaTien: String, anhUrl: String) -> Unit
) {
    var tenMon by remember { mutableStateOf("") }
    var moTa by remember { mutableStateOf("") }
    var giaTien by remember { mutableStateOf("") }
    var anhUri by remember { mutableStateOf<Uri?>(null) }
    var anhUrl by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        anhUri = uri
        if (uri != null) {
            isUploading = true
            uploadImageToCloudinary(context, uri) { url ->
                anhUrl = url ?: ""
                isUploading = false
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    "Thêm món ăn mới",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Ảnh minh họa
                if (anhUrl.isNotBlank()) {
                    AsyncImage(
                        model = anhUrl,
                        contentDescription = "Ảnh món ăn",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Chọn ảnh
                Button(
                    onClick = { launcher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81D4FA)),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUploading
                ) {
                    Text(if (isUploading) "Đang tải ảnh..." else "Chọn ảnh món ăn")
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = tenMon,
                    onValueChange = { tenMon = it },
                    label = { Text("Tên món ăn") },
                    isError = error?.contains("Tên món") == true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = moTa,
                    onValueChange = { moTa = it },
                    label = { Text("Mô tả") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = giaTien,
                    onValueChange = { giaTien = it },
                    label = { Text("Giá tiền") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = error?.contains("Giá tiền") == true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Hủy")
                    }

                    Button(
                        onClick = {
                            if (tenMon.isBlank()) {
                                error = "Tên món không được để trống"
                                return@Button
                            }
                            if (giaTien.isBlank()) {
                                error = "Giá tiền không được để trống"
                                return@Button
                            }
                            error = null
                            onSave(tenMon, moTa, giaTien, anhUrl)
                        },
                        enabled = !isUploading
                    ) {
                        Text("Lưu")
                    }
                }
            }
        }
    }
}
@Composable
fun EditMonAnDialog(
    monAn: MonAn,
    onDismiss: () -> Unit,
    onSave: (MonAn) -> Unit
) {
    var tenMon by remember { mutableStateOf(monAn.tenMon) }
    var moTa by remember { mutableStateOf(monAn.moTa) }
    var giaTien by remember { mutableStateOf(monAn.giaTien) }
    var anhUri by remember { mutableStateOf<Uri?>(null) }
    var anhUrl by remember { mutableStateOf(monAn.anhUrl) }
    var isUploading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            anhUri = it
            isUploading = true
            uploadImageToCloudinary(context, it) { url ->
                if (url != null) anhUrl = url
                isUploading = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        text = {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Chỉnh sửa món ăn",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (anhUrl.isNotBlank()) {
                    AsyncImage(
                        model = anhUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Button(
                    onClick = { launcher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUploading
                ) {
                    Text(text = if (isUploading) "Đang tải ảnh..." else "Chọn ảnh mới")
                }

                if (isUploading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
                }

                OutlinedTextField(
                    value = tenMon,
                    onValueChange = { tenMon = it },
                    label = { Text("Tên món") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )

                OutlinedTextField(
                    value = moTa,
                    onValueChange = { moTa = it },
                    label = { Text("Mô tả") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )

                OutlinedTextField(
                    value = giaTien,
                    onValueChange = { giaTien = it },
                    label = { Text("Giá tiền") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )

                if (error != null) {
                    Text(
                        text = error!!,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Hủy")
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = {
                            if (tenMon.isBlank()) {
                                error = "Tên món không được để trống"
                                return@Button
                            }
                            if (giaTien.isBlank()) {
                                error = "Giá tiền không được để trống"
                                return@Button
                            }
                            error = null
                            val updated = monAn.copy(
                                tenMon = tenMon.trim(),
                                moTa = moTa.trim(),
                                giaTien = giaTien.trim(),
                                anhUrl = anhUrl
                            )
                            onSave(updated)
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isUploading
                    ) {
                        Text("Lưu")
                    }
                }
            }
        },
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clip(RoundedCornerShape(20.dp))
    )
}



fun uploadImageToCloudinary(
    context: Context,
    imageUri: Uri,
    onResult: (url: String?) -> Unit
) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
            if (inputStream == null) {
                withContext(Dispatchers.Main) { onResult(null) }
                return@launch
            }
            val bytes = inputStream.readBytes()
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", "image.jpg",
                    bytes.toRequestBody("image/jpeg".toMediaTypeOrNull()))
                .addFormDataPart("upload_preset", GenkiAddViewModel.CLOUDINARY_UPLOAD_PRESET)
                .build()

            val request = Request.Builder()
                .url(GenkiAddViewModel.CLOUDINARY_UPLOAD_URL)
                .post(requestBody)
                .build()

            val client = OkHttpClient()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                val responseBody = response.body?.string()
                val json = JSONObject(responseBody ?: "{}")
                val url = json.optString("secure_url", null)
                withContext(Dispatchers.Main) { onResult(url) }
            } else {
                withContext(Dispatchers.Main) { onResult(null) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) { onResult(null) }
        }
    }
}