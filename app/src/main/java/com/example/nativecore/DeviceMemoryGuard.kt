package com.example.nativecore

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Process
import java.io.File

object DeviceMemoryGuard {

    // Recommended thresholds for 4GB RAM budget Android devices
    const val MAX_SAFE_FILE_SIZE_BYTES = 60L * 1024 * 1024 // 60 MB
    const val MAX_SAFE_TOTAL_MERGE_BYTES = 120L * 1024 * 1024 // 120 MB
    const val MAX_RECOMMENDED_PAGES = 300

    data class MemoryStatus(
        val totalRamMb: Long,
        val availableRamMb: Long,
        val isLowMemory: Boolean,
        val appHeapUsedMb: Long,
        val maxHeapMb: Long
    )

    fun getMemoryStatus(context: Context): MemoryStatus {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val rt = Runtime.getRuntime()
        val appUsed = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024)
        val maxHeap = rt.maxMemory() / (1024 * 1024)

        val totalMb = memInfo.totalMem / (1024 * 1024)
        val availMb = memInfo.availMem / (1024 * 1024)

        return MemoryStatus(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            isLowMemory = memInfo.lowMemory,
            appHeapUsedMb = appUsed,
            maxHeapMb = maxHeap
        )
    }

    sealed class FileSafetyResult {
        object Safe : FileSafetyResult()
        data class Warning(val message: String, val fileSizeBytes: Long) : FileSafetyResult()
        data class Exceeded(val message: String, val fileSizeBytes: Long) : FileSafetyResult()
    }

    fun checkFileSizeSafety(file: File): FileSafetyResult {
        val size = file.length()
        return when {
            size > MAX_SAFE_FILE_SIZE_BYTES * 2 -> {
                FileSafetyResult.Exceeded(
                    message = "File is ${(size / (1024 * 1024))}MB. Exceeds critical 120MB memory limit for 4GB RAM phones to prevent system freezing.",
                    fileSizeBytes = size
                )
            }
            size > MAX_SAFE_FILE_SIZE_BYTES -> {
                FileSafetyResult.Warning(
                    message = "File is ${(size / (1024 * 1024))}MB (safe limit: 60MB). Processing will use streaming chunking to prevent memory lag.",
                    fileSizeBytes = size
                )
            }
            else -> FileSafetyResult.Safe
        }
    }

    fun optimizeMemory() {
        System.gc()
    }
}
