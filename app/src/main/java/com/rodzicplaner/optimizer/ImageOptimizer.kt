package com.rodzicplaner.optimizer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageOptimizer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val maxImageSize = 1024 * 1024 // 1MB
    private val maxDimension = 1920 // Max width or height
    private val compressionQuality = 85

    suspend fun optimizeImage(
        inputUri: Uri,
        outputFile: File,
        maxSize: Int = maxImageSize,
        maxDimension: Int = maxDimension
    ): OptimizationResult {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(inputUri)
                val originalBitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (originalBitmap == null) {
                    return@withContext OptimizationResult(
                        success = false,
                        originalSize = 0,
                        optimizedSize = 0,
                        compressionRatio = 0.0,
                        message = "Failed to decode image"
                    )
                }

                val originalSize = getBitmapSize(originalBitmap)
                
                // Check if optimization is needed
                if (originalSize <= maxSize && originalBitmap.width <= maxDimension && originalBitmap.height <= maxDimension) {
                    // Image is already optimized, just copy it
                    copyImage(inputUri, outputFile)
                    return@withContext OptimizationResult(
                        success = true,
                        originalSize = originalSize,
                        optimizedSize = originalSize,
                        compressionRatio = 1.0,
                        message = "Image already optimized"
                    )
                }

                // Resize image if needed
                val resizedBitmap = resizeBitmap(originalBitmap, maxDimension)
                
                // Compress image
                val compressedBitmap = compressBitmap(resizedBitmap, maxSize)
                
                // Save optimized image
                val success = saveBitmap(compressedBitmap, outputFile)
                
                val optimizedSize = outputFile.length()
                val compressionRatio = if (originalSize > 0) optimizedSize.toDouble() / originalSize else 1.0

                // Recycle bitmaps to free memory
                originalBitmap.recycle()
                resizedBitmap.recycle()
                compressedBitmap.recycle()

                OptimizationResult(
                    success = success,
                    originalSize = originalSize,
                    optimizedSize = optimizedSize,
                    compressionRatio = compressionRatio,
                    message = if (success) "Image optimized successfully" else "Failed to save optimized image"
                )

            } catch (e: Exception) {
                Log.e("ImageOptimizer", "Error optimizing image", e)
                OptimizationResult(
                    success = false,
                    originalSize = 0,
                    optimizedSize = 0,
                    compressionRatio = 0.0,
                    message = "Error: ${e.message}"
                )
            }
        }
    }

    private fun resizeBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }

        val scale = minOf(
            maxDimension.toFloat() / width,
            maxDimension.toFloat() / height
        )

        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    private fun compressBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
        var quality = compressionQuality
        var compressedBitmap = bitmap

        while (getBitmapSize(compressedBitmap) > maxSize && quality > 10) {
            quality -= 10
            val byteArrayOutputStream = ByteArrayOutputStream()
            compressedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream)
            val compressedByteArray = byteArrayOutputStream.toByteArray()
            compressedBitmap = BitmapFactory.decodeByteArray(compressedByteArray, 0, compressedByteArray.size)
            byteArrayOutputStream.close()
        }

        return compressedBitmap
    }

    private fun getBitmapSize(bitmap: Bitmap): Int {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val size = byteArrayOutputStream.size()
        byteArrayOutputStream.close()
        return size
    }

    private fun saveBitmap(bitmap: Bitmap, outputFile: File): Boolean {
        return try {
            val fileOutputStream = FileOutputStream(outputFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, compressionQuality, fileOutputStream)
            fileOutputStream.close()
            true
        } catch (e: Exception) {
            Log.e("ImageOptimizer", "Error saving bitmap", e)
            false
        }
    }

    private fun copyImage(inputUri: Uri, outputFile: File): Boolean {
        return try {
            val inputStream = context.contentResolver.openInputStream(inputUri)
            val outputStream = FileOutputStream(outputFile)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            true
        } catch (e: Exception) {
            Log.e("ImageOptimizer", "Error copying image", e)
            false
        }
    }

    fun getImageInfo(uri: Uri): ImageInfo? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream, null, options)
            inputStream?.close()

            ImageInfo(
                width = options.outWidth,
                height = options.outHeight,
                mimeType = options.outMimeType ?: "unknown",
                size = getFileSize(uri)
            )
        } catch (e: Exception) {
            Log.e("ImageOptimizer", "Error getting image info", e)
            null
        }
    }

    private fun getFileSize(uri: Uri): Long {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val size = inputStream?.available()?.toLong() ?: 0L
            inputStream?.close()
            size
        } catch (e: Exception) {
            0L
        }
    }
}

data class OptimizationResult(
    val success: Boolean,
    val originalSize: Long,
    val optimizedSize: Long,
    val compressionRatio: Double,
    val message: String
)

data class ImageInfo(
    val width: Int,
    val height: Int,
    val mimeType: String,
    val size: Long
)
