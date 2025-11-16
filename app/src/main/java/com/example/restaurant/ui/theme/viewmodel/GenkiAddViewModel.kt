package com.example.restaurant.ui.theme.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurant.App
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.InputStream

class GenkiAddViewModel : ViewModel() {
    private val _cycleName = MutableStateFlow("")
    val cycleName: StateFlow<String> = _cycleName

    private val _step1 = MutableStateFlow("")
    val step1: StateFlow<String> = _step1

    private val _step2 = MutableStateFlow("")
    val step2: StateFlow<String> = _step2

    private val _imageUri1 = MutableStateFlow<Uri?>(null)
    val imageUri1: StateFlow<Uri?> = _imageUri1

    private val _step3 = MutableStateFlow("")
    val step3: StateFlow<String> = _step3

    fun setCycleName(value: String) {
        _cycleName.value = value
    }

    fun setStep1(value: String) {
        _step1.value = value
    }

    fun setStep2(value: String) {
        _step2.value = value
    }
    fun setStep3(value: String) {
        _step3.value = value
    }

    fun setImageUri1(uri: Uri?) {
        _imageUri1.value = uri
    }

    companion object {
        internal const val CLOUDINARY_UPLOAD_URL =
            "https://api.cloudinary.com/v1_1/dkogrqsdw/image/upload"
        const val CLOUDINARY_UPLOAD_PRESET = "skinsense"
    }


    fun saveCycle(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            Log.d("GenkiAddViewModel", "saveCycle started")

            val fields = mutableMapOf<String, Any>()

            if (cycleName.value.isNotBlank()) {
                fields["cycleName"] = cycleName.value
            }
            if (step1.value.isNotBlank()) {
                fields["tenMon"] = step1.value
            }
            if (step2.value.isNotBlank()) {
                fields["moTa"] = step2.value
            }
            if (step3.value.isNotBlank()) {
                fields["giaTien"] = step3.value
            }

            val imageUri = imageUri1.value
            if (imageUri != null) {
                val imageUrl = uploadImageToCloudinary(imageUri)
                if (imageUrl != null) {
                    fields["anhUrl"] = imageUrl
                } else {
                    Log.d("GenkiAddViewModel", "Image upload failed")
                    onResult(false, "Lỗi khi tải ảnh lên Cloudinary")
                    return@launch
                }
            }

            if (fields.isEmpty()) {
                onResult(false, "Không có dữ liệu nào để lưu")
                return@launch
            }

            val ref = FirebaseDatabase.getInstance().getReference("genki_cycles")
            val newKey = ref.push().key
            if (newKey == null) {
                Log.d("GenkiAddViewModel", "Failed to generate new key")
                onResult(false, "Không thể tạo khóa mới")
                return@launch
            }

            ref.child(newKey).setValue(fields).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    clearFields()
                    onResult(true, "Lưu thành công")
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Lỗi khi lưu vào Firebase"
                    onResult(false, errorMsg)
                }
            }
        }
    }

    private fun clearFields() {
        _cycleName.value = ""
        _step1.value = ""
        _step2.value = ""
        _step3.value = ""
        _imageUri1.value = null

    }

    private suspend fun uploadImageToCloudinary(imageUri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val contentResolver = App.getInstance().contentResolver

                val inputStream: InputStream =
                    contentResolver.openInputStream(imageUri) ?: return@withContext null

                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("upload_preset", CLOUDINARY_UPLOAD_PRESET)
                    .addFormDataPart(
                        "file", "image.jpg",
                        inputStream.readBytes().toRequestBody("image/*".toMediaTypeOrNull())
                    )
                    .build()

                val request = Request.Builder()
                    .url(CLOUDINARY_UPLOAD_URL)
                    .post(requestBody)
                    .build()

                val client = OkHttpClient()
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val json = JSONObject(response.body?.string() ?: "")
                    json.getString("secure_url")
                } else {
                    Log.e("Upload", "Upload failed: ${response.code} ${response.message}")
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
}


