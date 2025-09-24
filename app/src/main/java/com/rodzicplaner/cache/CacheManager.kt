package com.rodzicplaner.cache

import android.content.Context
import android.util.LruCache
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CacheManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val memoryCache = LruCache<String, Any>(50) // Max 50 items in memory
    private val cacheDir = File(context.cacheDir, "app_cache")
    
    init {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
    }

    suspend fun put(key: String, value: Any, ttl: Long = 3600000): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Store in memory cache
                memoryCache.put(key, value)
                
                // Store in disk cache
                val cacheFile = File(cacheDir, "$key.cache")
                val metadataFile = File(cacheDir, "$key.meta")
                
                when (value) {
                    is String -> cacheFile.writeText(value)
                    is ByteArray -> cacheFile.writeBytes(value)
                    else -> {
                        // For other types, convert to string (simplified)
                        cacheFile.writeText(value.toString())
                    }
                }
                
                // Store metadata (TTL)
                metadataFile.writeText(System.currentTimeMillis().toString())
                
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    suspend fun get(key: String): Any? {
        return withContext(Dispatchers.IO) {
            try {
                // Check memory cache first
                memoryCache.get(key)?.let { return@withContext it }
                
                // Check disk cache
                val cacheFile = File(cacheDir, "$key.cache")
                val metadataFile = File(cacheDir, "$key.meta")
                
                if (!cacheFile.exists() || !metadataFile.exists()) {
                    return@withContext null
                }
                
                // Check TTL
                val timestamp = metadataFile.readText().toLongOrNull() ?: 0L
                val ttl = 3600000L // Default 1 hour
                if (System.currentTimeMillis() - timestamp > ttl) {
                    // Expired, remove files
                    cacheFile.delete()
                    metadataFile.delete()
                    return@withContext null
                }
                
                // Read from disk
                val content = cacheFile.readText()
                
                // Store back in memory cache
                memoryCache.put(key, content)
                
                content
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun getString(key: String): String? {
        return get(key) as? String
    }

    suspend fun getByteArray(key: String): ByteArray? {
        return get(key) as? ByteArray
    }

    suspend fun remove(key: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Remove from memory cache
                memoryCache.remove(key)
                
                // Remove from disk cache
                val cacheFile = File(cacheDir, "$key.cache")
                val metadataFile = File(cacheDir, "$key.meta")
                
                val cacheDeleted = !cacheFile.exists() || cacheFile.delete()
                val metadataDeleted = !metadataFile.exists() || metadataFile.delete()
                
                cacheDeleted && metadataDeleted
            } catch (e: Exception) {
                false
            }
        }
    }

    suspend fun clear(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Clear memory cache
                memoryCache.evictAll()
                
                // Clear disk cache
                cacheDir.listFiles()?.forEach { it.delete() }
                
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    suspend fun clearExpired(): Int {
        return withContext(Dispatchers.IO) {
            var expiredCount = 0
            val currentTime = System.currentTimeMillis()
            val ttl = 3600000L // 1 hour
            
            try {
                cacheDir.listFiles()?.forEach { file ->
                    if (file.name.endsWith(".meta")) {
                        val timestamp = file.readText().toLongOrNull() ?: 0L
                        if (currentTime - timestamp > ttl) {
                            val cacheFile = File(cacheDir, file.nameWithoutExtension + ".cache")
                            if (file.delete() && cacheFile.delete()) {
                                expiredCount++
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Handle error
            }
            
            expiredCount
        }
    }

    suspend fun getCacheSize(): Long {
        return withContext(Dispatchers.IO) {
            try {
                cacheDir.listFiles()?.sumOf { it.length() } ?: 0L
            } catch (e: Exception) {
                0L
            }
        }
    }

    suspend fun getCacheStats(): CacheStats {
        return withContext(Dispatchers.IO) {
            val files = cacheDir.listFiles() ?: emptyArray()
            val cacheFiles = files.filter { it.name.endsWith(".cache") }
            val metadataFiles = files.filter { it.name.endsWith(".meta") }
            
            val totalSize = cacheFiles.sumOf { it.length() }
            val fileCount = cacheFiles.size
            
            CacheStats(
                fileCount = fileCount,
                totalSize = totalSize,
                memoryCacheSize = memoryCache.size(),
                memoryCacheMaxSize = memoryCache.maxSize()
            )
        }
    }

    suspend fun shouldClearCache(): Boolean {
        val stats = getCacheStats()
        val maxCacheSize = 100 * 1024 * 1024 // 100MB
        return stats.totalSize > maxCacheSize
    }
}

data class CacheStats(
    val fileCount: Int,
    val totalSize: Long,
    val memoryCacheSize: Int,
    val memoryCacheMaxSize: Int
)
