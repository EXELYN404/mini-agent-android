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
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MiniAgent"
        private const val ASSET_MODEL_NAME = "model.litertlm"
        private const val TEST_PROMPT = "Jam berapa sekarang dan berapa hasil 17 + 25?"
        // Model di-host di HuggingFace (didownload otomatis saat pertama kali dibuka)
        private const val MODEL_DOWNLOAD_URL =
            "https://huggingface.co/litert-community/functiongemma-mobile-actions_q8_ekv1024.litertlm/resolve/main/mobile-actions_q8_ekv1024.litertlm"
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

        // Siapkan model di internal storage (download dari HuggingFace jika belum ada).
        val modelPath = ensureModelReady()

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
     * Memastikan model tersedia di internal storage.
     * Jika belum ada, unduh dari HuggingFace. Mengembalikan path absolut model.
     */
    private fun ensureModelReady(): String {
        val destFile = File(filesDir, ASSET_MODEL_NAME)
        if (destFile.exists() && destFile.length() > 0) {
            Log.i(TAG, "Model sudah ada di internal storage: ${destFile.absolutePath}")
            return destFile.absolutePath
        }

        Log.i(TAG, "Model belum ditemukan. Mengunduh dari HuggingFace...")
        return try {
            downloadFile(MODEL_DOWNLOAD_URL, destFile)
            Log.i(TAG, "Model berhasil diunduh ke: ${destFile.absolutePath}")
            destFile.absolutePath
        } catch (e: IOException) {
            Log.e(TAG, "Gagal mengunduh model", e)
            // Fallback: coba ambil dari assets (jika dikemas dalam APK)
            copyFromAssetsFallback(destFile)
        }
    }

    /**
     * Unduh file dari URL ke destinasi.
     */
    private fun downloadFile(urlString: String, dest: File): File {
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 30000
        connection.readTimeout = 60000

        try {
            connection.inputStream.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
        } finally {
            connection.disconnect()
        }
        return dest
    }

    /**
     * Fallback: salin model dari assets ke internal storage.
     * Digunakan jika download dari HuggingFace gagal.
     */
    private fun copyFromAssetsFallback(dest: File): String {
        Log.i(TAG, "Mencoba fallback: salin dari assets...")
        return try {
            assets.open(ASSET_MODEL_NAME).use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            Log.i(TAG, "Fallback berhasil: model disalin dari assets.")
            dest.absolutePath
        } catch (e: IOException) {
            Log.e(TAG, "Gagal fallback dari assets", e)
            throw RuntimeException("Tidak dapat menyediakan model AI", e)
        }
    }

    override fun onDestroy() {
        job.cancel()
        agentEngine.release()
        super.onDestroy()
    }
}