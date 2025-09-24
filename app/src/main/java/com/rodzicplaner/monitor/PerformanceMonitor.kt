package com.rodzicplaner.monitor

import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.system.measureTimeMillis

@Singleton
class PerformanceMonitor @Inject constructor(
    @ApplicationContext private val context: android.content.Context
) {
    
    private val performanceLogs = mutableListOf<PerformanceLog>()
    private val maxLogs = 1000 // Keep only last 1000 logs

    fun measureOperation(
        operationName: String,
        operation: () -> Unit
    ): Long {
        val executionTime = measureTimeMillis {
            operation()
        }
        
        logPerformance(operationName, executionTime)
        return executionTime
    }

    suspend fun measureSuspendOperation(
        operationName: String,
        operation: suspend () -> Unit
    ): Long {
        val executionTime = measureTimeMillis {
            operation()
        }
        
        logPerformance(operationName, executionTime)
        return executionTime
    }

    fun measureDatabaseOperation(
        operationName: String,
        operation: () -> Unit
    ): Long {
        val executionTime = measureTimeMillis {
            operation()
        }
        
        logPerformance("DB_$operationName", executionTime)
        return executionTime
    }

    suspend fun measureDatabaseSuspendOperation(
        operationName: String,
        operation: suspend () -> Unit
    ): Long {
        val executionTime = measureTimeMillis {
            operation()
        }
        
        logPerformance("DB_$operationName", executionTime)
        return executionTime
    }

    fun measureUIOperation(
        operationName: String,
        operation: () -> Unit
    ): Long {
        val executionTime = measureTimeMillis {
            operation()
        }
        
        logPerformance("UI_$operationName", executionTime)
        return executionTime
    }

    fun measureNetworkOperation(
        operationName: String,
        operation: () -> Unit
    ): Long {
        val executionTime = measureTimeMillis {
            operation()
        }
        
        logPerformance("NET_$operationName", executionTime)
        return executionTime
    }

    fun measureEncryptionOperation(
        operationName: String,
        operation: () -> Unit
    ): Long {
        val executionTime = measureTimeMillis {
            operation()
        }
        
        logPerformance("ENC_$operationName", executionTime)
        return executionTime
    }

    private fun logPerformance(operationName: String, executionTime: Long) {
        val log = PerformanceLog(
            operationName = operationName,
            executionTime = executionTime,
            timestamp = System.currentTimeMillis()
        )
        
        performanceLogs.add(log)
        
        // Keep only last maxLogs entries
        if (performanceLogs.size > maxLogs) {
            performanceLogs.removeAt(0)
        }
        
        // Log slow operations
        if (executionTime > 1000) { // More than 1 second
            Log.w("PerformanceMonitor", "Slow operation: $operationName took ${executionTime}ms")
        }
        
        // Log very slow operations
        if (executionTime > 5000) { // More than 5 seconds
            Log.e("PerformanceMonitor", "Very slow operation: $operationName took ${executionTime}ms")
        }
    }

    fun getPerformanceStats(): PerformanceStats {
        val totalOperations = performanceLogs.size
        val averageTime = if (totalOperations > 0) {
            performanceLogs.map { it.executionTime }.average()
        } else 0.0
        
        val slowOperations = performanceLogs.count { it.executionTime > 1000 }
        val verySlowOperations = performanceLogs.count { it.executionTime > 5000 }
        
        val operationCounts = performanceLogs.groupBy { it.operationName }
            .mapValues { it.value.size }
        
        return PerformanceStats(
            totalOperations = totalOperations,
            averageExecutionTime = averageTime,
            slowOperations = slowOperations,
            verySlowOperations = verySlowOperations,
            operationCounts = operationCounts,
            recentLogs = performanceLogs.takeLast(10)
        )
    }

    fun clearLogs() {
        performanceLogs.clear()
    }

    fun exportPerformanceLogs(): String {
        return performanceLogs.joinToString("\n") { log ->
            "${log.timestamp},${log.operationName},${log.executionTime}"
        }
    }
}

data class PerformanceLog(
    val operationName: String,
    val executionTime: Long,
    val timestamp: Long
)

data class PerformanceStats(
    val totalOperations: Int,
    val averageExecutionTime: Double,
    val slowOperations: Int,
    val verySlowOperations: Int,
    val operationCounts: Map<String, Int>,
    val recentLogs: List<PerformanceLog>
)
