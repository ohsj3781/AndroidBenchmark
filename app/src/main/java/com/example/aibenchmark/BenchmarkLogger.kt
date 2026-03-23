package com.example.aibenchmark

import android.os.Environment
import android.util.Log
import java.io.BufferedWriter
import java.io.Closeable
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CSV logger for per-image inference time logging.
 *
 * Writes a CSV file to Downloads/AIBenchmark/ with model name, backend, and timestamp in the filename.
 * Each row records one image's inference time.
 */
class BenchmarkLogger(
    private val modelName: String,
    private val backendName: String
) : Closeable {

    companion object {
        private const val TAG = "BenchmarkLogger"
        private const val DIR_NAME = "AIBenchmark"
    }

    private var writer: BufferedWriter? = null
    private var logFile: File? = null

    fun open() {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val logDir = File(downloadsDir, DIR_NAME)
        if (!logDir.exists()) {
            logDir.mkdirs()
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val safeBackend = backendName.replace(Regex("[^a-zA-Z0-9]"), "_")
        val fileName = "${modelName}_${safeBackend}_${timestamp}.csv"
        logFile = File(logDir, fileName)

        writer = BufferedWriter(FileWriter(logFile!!))
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        writer?.apply {
            write("# Model: ${modelName}.pte")
            newLine()
            write("# Backend: $backendName")
            newLine()
            write("# Date: $dateStr")
            newLine()
            write("image_index,image_name,inference_time_ms")
            newLine()
            flush()
        }

        Log.i(TAG, "Log file created: ${logFile?.absolutePath}")
    }

    fun logInference(index: Int, imageName: String, inferenceTimeMs: Long) {
        writer?.apply {
            write("$index,$imageName,$inferenceTimeMs")
            newLine()
        }
        // Flush every 100 entries to balance performance and data safety
        if (index % 100 == 0) {
            writer?.flush()
        }
    }

    fun writeSummary(
        totalImages: Int,
        totalTimeMs: Long,
        avgTimeMs: Long,
        minTimeMs: Long,
        maxTimeMs: Long,
        fps: Double
    ) {
        writer?.apply {
            newLine()
            write("# Summary")
            newLine()
            write("# Total Images: $totalImages")
            newLine()
            write("# Total Time: ${String.format("%.2f", totalTimeMs / 1000.0)} sec")
            newLine()
            write("# Avg Inference: $avgTimeMs ms")
            newLine()
            write("# Min Inference: $minTimeMs ms")
            newLine()
            write("# Max Inference: $maxTimeMs ms")
            newLine()
            write("# FPS: ${String.format("%.2f", fps)}")
            newLine()
            flush()
        }

        Log.i(TAG, "Summary written. Log saved to: ${logFile?.absolutePath}")
    }

    fun getLogFilePath(): String {
        return logFile?.absolutePath ?: "N/A"
    }

    override fun close() {
        try {
            writer?.flush()
            writer?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error closing log file: ${e.message}")
        }
        writer = null
    }
}
