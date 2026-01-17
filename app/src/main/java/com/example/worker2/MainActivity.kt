package com.example.worker2

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.io.File
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private val fileName = "numbers_test.txt"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val startButton = findViewById<Button>(R.id.startProcessButton)
        val resultTextView = findViewById<TextView>(R.id.resultTextView)

        startButton.setOnClickListener {
            resultTextView.text = "Génération du fichier..."
            generateTestFile()
            startSumWorker(resultTextView)
        }
    }

    private fun generateTestFile() {
        val file = File(filesDir, fileName)
        val numbers = List(20) { Random.nextInt(1, 100) }
        file.writeText(numbers.joinToString("\n"))
    }

    private fun startSumWorker(resultTextView: TextView) {
        // 1. Préparer les données d'entrée (nom du fichier)
        val inputData = workDataOf("FILE_NAME" to fileName)

        // 2. Créer la requête de travail
        val sumWorkRequest = OneTimeWorkRequestBuilder<FileSumWorker>()
            .setInputData(inputData)
            .build()

        // 3. Lancer le travail
        val workManager = WorkManager.getInstance(applicationContext)
        workManager.enqueue(sumWorkRequest)

        // 4. Observer le résultat
        workManager.getWorkInfoByIdLiveData(sumWorkRequest.id)
            .observe(this) { workInfo ->
                if (workInfo != null) {
                    when (workInfo.state) {
                        WorkInfo.State.RUNNING -> resultTextView.text = "Calcul en cours..."
                        WorkInfo.State.SUCCEEDED -> {
                            val sum = workInfo.outputData.getInt("SUM_RESULT", 0)
                            resultTextView.text = "Somme calculée : $sum"
                        }
                        WorkInfo.State.FAILED -> resultTextView.text = "Erreur lors du calcul."
                        else -> {}
                    }
                }
            }
    }
}
