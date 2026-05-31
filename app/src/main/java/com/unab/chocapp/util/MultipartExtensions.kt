package com.unab.chocapp.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

/** Convierte un String al RequestBody de tipo text/plain requerido por @PartMap. */
fun String.toRequestBody(): RequestBody =
    this.toRequestBody("text/plain".toMediaType())

/**
 * Convierte una Uri de imagen a MultipartBody.Part, comprimiendo a máximo [maxSizeKb] KB.
 * Usa JPEG para minimizar el peso sin perder fidelidad visible.
 */
fun Uri.toMultipartPart(
    context: Context,
    fieldName: String,
    maxSizeKb: Int = 800
): MultipartBody.Part {
    val raw = context.contentResolver.openInputStream(this)!!.use { it.readBytes() }
    val compressed = compressImage(raw, maxSizeKb)
    val body = compressed.toRequestBody("image/jpeg".toMediaType())
    val filename = "${fieldName}_${System.currentTimeMillis()}.jpg"
    return MultipartBody.Part.createFormData(fieldName, filename, body)
}

/** Comprime un ByteArray de imagen iterando la calidad JPEG hasta cumplir el límite de tamaño. */
fun compressImage(bytes: ByteArray, maxSizeKb: Int = 800): ByteArray {
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    val stream = ByteArrayOutputStream()
    var quality = 90
    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
    while (stream.size() / 1024 > maxSizeKb && quality > 30) {
        stream.reset()
        quality -= 10
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
    }
    return stream.toByteArray()
}
