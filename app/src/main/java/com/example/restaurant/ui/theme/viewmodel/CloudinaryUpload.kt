package com.example.restaurant.ui.theme.viewmodel

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException

fun uploadImageToCloudinary(file: File, onSuccess: (String) -> Unit, onError: (Exception) -> Unit) {
    val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
        .addFormDataPart("file", file.name, file.asRequestBody("image/*".toMediaTypeOrNull()))
        .addFormDataPart("upload_preset", "ml_default") // Thay bằng preset Cloudinary
        .build()

    val request = Request.Builder()
        .url("https://api.cloudinary.com/v1_1/dstxze4fb/image/upload") // Thay bằng cloud_name Cloudinary
        .post(requestBody)
        .build()

    OkHttpClient().newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            onError(e)
        }

        override fun onResponse(call: Call, response: Response) {
            response.body?.string()?.let {
                val json = JSONObject(it)
                val url = json.getString("secure_url")
                onSuccess(url)
            }
        }
    })
}
