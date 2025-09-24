package com.rodzicplaner.data.export

import android.content.Context
import android.os.Environment
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileManager @Inject constructor(
    private val context: Context
) {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())

    fun saveExportToFile(json: String, filename: String? = null): String {
        val actualFilename = filename ?: "rodzic_planer_export_${dateFormat.format(Date())}.json"
        val exportDir = getExportDirectory()
        val file = File(exportDir, actualFilename)
        
        try {
            FileWriter(file).use { writer ->
                writer.write(json)
            }
            return file.absolutePath
        } catch (e: IOException) {
            throw RuntimeException("Failed to save export file: ${e.message}", e)
        }
    }

    fun loadImportFromFile(filePath: String): String {
        val file = File(filePath)
        if (!file.exists()) {
            throw IllegalArgumentException("File does not exist: $filePath")
        }
        
        return try {
            file.readText()
        } catch (e: IOException) {
            throw RuntimeException("Failed to read import file: ${e.message}", e)
        }
    }

    fun getExportDirectory(): File {
        val exportDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "exports")
        if (!exportDir.exists()) {
            exportDir.mkdirs()
        }
        return exportDir
    }

    fun getImportDirectory(): File {
        val importDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "imports")
        if (!importDir.exists()) {
            importDir.mkdirs()
        }
        return importDir
    }

    fun listExportFiles(): List<File> {
        val exportDir = getExportDirectory()
        return exportDir.listFiles { file ->
            file.isFile && file.name.endsWith(".json")
        }?.toList() ?: emptyList()
    }

    fun deleteExportFile(filename: String): Boolean {
        val file = File(getExportDirectory(), filename)
        return if (file.exists()) {
            file.delete()
        } else {
            false
        }
    }

    fun getFileSize(filePath: String): Long {
        val file = File(filePath)
        return if (file.exists()) {
            file.length()
        } else {
            0L
        }
    }

    fun validateJsonFile(filePath: String): Boolean {
        return try {
            val content = loadImportFromFile(filePath)
            // Basic JSON validation - check if it starts with { and ends with }
            content.trim().startsWith("{") && content.trim().endsWith("}")
        } catch (e: Exception) {
            false
        }
    }
}
