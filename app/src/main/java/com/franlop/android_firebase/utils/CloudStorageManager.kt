package com.franlop.android_firebase.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

class CloudStorageManager(private val context: Context) {
    private val firestore = FirebaseFirestore.getInstance()
    private val photosCollection = firestore.collection("photos")
    private val auth = AuthManager(context)

    private val userId: String
        get() = auth.getCurrentUser()?.uid ?: ""

    suspend fun uploadFile(fileName: String, filePath: Uri) {
        if (userId.isBlank()) return

        val imageBase64 = withContext(Dispatchers.IO) {
            val bitmap = context.contentResolver.openInputStream(filePath)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            } ?: throw IllegalStateException("Could not decode image from URI")

            val resizedBitmap = resizeBitmapIfNeeded(bitmap, maxDimension = 800)
            val outputStream = ByteArrayOutputStream()
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)

            if (resizedBitmap != bitmap) {
                resizedBitmap.recycle()
            }
            bitmap.recycle()

            val bytes = outputStream.toByteArray()
            Base64.encodeToString(bytes, Base64.DEFAULT)
        }

        val photoData = hashMapOf(
            "userId" to userId,
            "fileName" to fileName,
            "imageBase64" to imageBase64,
            "timestamp" to System.currentTimeMillis()
        )

        photosCollection.add(photoData).await()
    }

    suspend fun getUserImages(): List<String> {
        if (userId.isBlank()) return emptyList()
        val snapshot = photosCollection
            .whereEqualTo("userId", userId)
            .get()
            .await()

        return snapshot.documents
            .sortedByDescending { it.getLong("timestamp") ?: 0L }
            .mapNotNull { it.getString("imageBase64") }
    }

    private fun resizeBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }

        val scale = minOf(
            maxDimension.toFloat() / width,
            maxDimension.toFloat() / height
        )
        val newWidth = (width * scale).roundToInt().coerceAtLeast(1)
        val newHeight = (height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
