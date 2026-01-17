package com.example.worker2

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File

class FileSumWorker(context: Context, params: WorkerParameters)
    : Worker(context, params) {
    override fun doWork(): Result {
        val fileName = inputData.getString("FILE_NAME") ?: return Result.failure()
        val file = File(applicationContext.filesDir, fileName)

        return try {
            if (!file.exists()) return Result.failure()

            val sum = file.readLines().mapNotNull { it.toIntOrNull() }.sum()
            
            // Simuler un calcul long
            Thread.sleep(2000)

            val outputData = workDataOf("SUM_RESULT" to sum)
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
