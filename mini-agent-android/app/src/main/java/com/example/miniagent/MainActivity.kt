package com.example.miniagent

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MiniAgent"
        private const val ASSET_MODEL_NAME = "model.litertlm"
        private const val TEST_PROMPT = "Jam berapa sekarang dan berapa hasil 17 + 25?"
    }

    private lateinit var agentEngine: AgentEngine
    private lateinit var resultView: TextView
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // UI minimalis: hanya TextView, tanpa library UI berat.
        resultView = TextView(this)
        resultView.text = "Memuat agen AI..."
        resultView.textSize = 18f
        resultView.setPadding(24, 24, 24, 24)
        setContentView(resultView)

        // Salin model dari assets ke internal storage otomatis saat pertama kali dibuka,
        // sehingga aplikasi siap pakai secepat diinstall (tanpa perlu adb push model).
        val modelPath = copyModelFromAssets()

        agentEngine = AgentEngine(modelPath)

        // Inisialisasi agen dan uji prompt di Dispatchers.IO (bukan main thread).
        scope.launch {
            val initialized = agentEngine.initEngine()
            val result = if (initialized) {
                agentEngine.askAgent(TEST_PROMPT)
            } else {
                "Gagal inisialisasi AgentEngine. Periksa logcat MiniAgent."
            }

            // Tampilkan hasil di layar (kembali ke main thread).
            withContext(Dispatchers.Main) {
                resultView.text = result
            }
            Log.i(TAG, "Selesai. initialized=$initialized | hasil=$result")
        }
    }

    /**
     * Menyalin file model dari assets ke internal storage aplikasi.
     * Mengembalikan path absolut model di internal storage.
     */
    private fun copyModelFromAssets(): String {
        val destFile = File(filesDir, ASSET_MODEL_NAME)
        if (destFile.exists()) {
            Log.i(TAG, "Model sudah ada di internal storage: ${destFile.absolutePath}")
            return destFile.absolutePath
        }

        Log.i(TAG, "Menyalin model dari assets ke internal storage...")
        return try {
            assets.open(ASSET_MODEL_NAME).use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            Log.i(TAG, "Model berhasil disalin ke: ${destFile.absolutePath}")
            destFile.absolutePath
        } catch (e: IOException) {
            Log.e(TAG, "Gagal menyalin model dari assets", e)
            throw RuntimeException("Gagal menyalin model dari assets", e)
        }
    }

    override fun onDestroy() {
        job.cancel()
        agentEngine.release()
        super.onDestroy()
    }
}