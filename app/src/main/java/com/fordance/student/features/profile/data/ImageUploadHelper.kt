package com.fordance.student.features.profile.data

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min

@Singleton
class ImageUploadHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val MAX_DIMENSION_PX = 1024
        private const val MAX_BYTES = 5 * 1024 * 1024 // 5 MB
        private const val JPEG_QUALITY = 85
    }

    fun prepareAvatarMultipart(uri: Uri): MultipartBody.Part {
        val resolver = context.contentResolver
        val decodedBitmap = decodeBitmap(resolver, uri)

        // Scale down to MAX_DIMENSION_PX if still larger
        val finalBitmap = scaleDownIfNeeded(decodedBitmap, MAX_DIMENSION_PX)

        // Compress as JPEG
        val output = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        if (finalBitmap !== decodedBitmap) {
            finalBitmap.recycle()
        }
        decodedBitmap.recycle()

        val bytes = output.toByteArray()
        if (bytes.size > MAX_BYTES) {
            throw IllegalArgumentException("Kích thước ảnh vượt quá giới hạn 5 MB.")
        }

        val requestBody = bytes.toRequestBody("image/jpeg".toMediaType())
        return MultipartBody.Part.createFormData(
            name = "avatar",
            filename = "avatar_${System.currentTimeMillis()}.jpg",
            body = requestBody
        )
    }

    private fun decodeBitmap(resolver: ContentResolver, uri: Uri): Bitmap {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return try {
                val source = ImageDecoder.createSource(resolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val width = info.size.width
                    val height = info.size.height
                    val longest = max(width, height)
                    if (longest > MAX_DIMENSION_PX) {
                        val ratio = min(
                            MAX_DIMENSION_PX.toFloat() / width,
                            MAX_DIMENSION_PX.toFloat() / height
                        )
                        val targetWidth = (width * ratio).toInt().coerceAtLeast(1)
                        val targetHeight = (height * ratio).toInt().coerceAtLeast(1)
                        decoder.setTargetSize(targetWidth, targetHeight)
                    }
                }
            } catch (e: FileNotFoundException) {
                throw IllegalArgumentException("Không thể đọc tệp ảnh đã chọn.", e)
            } catch (e: SecurityException) {
                throw IllegalArgumentException("Không có quyền truy cập tệp ảnh đã chọn.", e)
            } catch (e: ImageDecoder.DecodeException) {
                throw IllegalArgumentException("Tệp đã chọn không phải là hình ảnh hợp lệ.", e)
            }
        }

        // Fallback for Android 8.0 - 8.1 (API 26-27)
        // Pass 1: Read bounds only to avoid OOM on large camera images
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = resolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Không thể đọc tệp ảnh đã chọn.")
        boundsStream.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }

        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
            throw IllegalArgumentException("Tệp đã chọn không phải là hình ảnh hợp lệ.")
        }

        // Compute power-of-two subsampling factor
        var inSampleSize = 1
        val maxOrigDim = max(boundsOptions.outWidth, boundsOptions.outHeight)
        while (maxOrigDim / (inSampleSize * 2) >= MAX_DIMENSION_PX) {
            inSampleSize *= 2
        }

        // Pass 2: Decode subsampled bitmap
        val decodeOptions = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        val decodeStream = resolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Không thể đọc tệp ảnh đã chọn.")
        return decodeStream.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: throw IllegalArgumentException("Không thể giải mã hình ảnh đã chọn.")
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val longest = max(width, height)
        if (longest <= maxDim) return bitmap

        val ratio = min(maxDim.toFloat() / width, maxDim.toFloat() / height)
        val newWidth = (width * ratio).toInt().coerceAtLeast(1)
        val newHeight = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
