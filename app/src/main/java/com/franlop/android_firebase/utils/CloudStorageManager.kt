package com.franlop.android_firebase.utils

import android.content.Context
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import kotlinx.coroutines.tasks.await

class CloudStorageManager(context: Context) {
    private val storage = FirebaseStorage.getInstance()
    private val auth = AuthManager(context)
    private val userId: String
        get() = auth.getCurrentUser()?.uid ?: ""

    private fun getStorageReference(): StorageReference {
        return storage.reference.child("photos").child(userId)
    }

    suspend fun uploadFile(fileName: String, filePath: Uri) {
        if (userId.isBlank()) return
        val fileRef = getStorageReference().child(fileName)
        fileRef.putFile(filePath).await()
    }

    suspend fun getUserImages(): List<String> {
        if (userId.isBlank()) return emptyList()
        val imageUrls = mutableListOf<String>()
        val listResult = getStorageReference().listAll().await()
        for (item in listResult.items) {
            val url = item.downloadUrl.await().toString()
            imageUrls.add(url)
        }
        return imageUrls
    }
}
