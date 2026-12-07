package com.example.miniagent

import android.util.Log
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.ThinkingConfig
import com.google.ai.edge.litertlm.tool

private const val TAG = "MiniAgent"

/**
 * Mengelola siklus hidup [Engine] dan [Conversation] LiteRT-LM.
 * Dioptimalkan untuk perangkat RAM 2 GB: backend CPU, thinking dimatikan,
 * dan selalu membebaskan memori melalui [release].
 */
class AgentEngine(private val modelPath: String) {

    private var engine: Engine? = null
    private var conversation: Conversation? = null

    /** Inisialisasi Engine dan Conversasi. Kembalikan `true` jika berhasil. */
    fun initEngine(): Boolean {
        return try {
            Log.i(TAG, "Inisialisasi Engine dengan model: $modelPath")

            val engineConfig = EngineConfig(
                modelPath = modelPath,
                backend = Backend.CPU() // Stabil di perangkat RAM 2 GB
            )
            engine = Engine(engineConfig)
            engine!!.initialize()

            val conversationConfig = ConversationConfig(
                systemInstruction = Contents.of(
                    "Anda adalah asisten AI yang sangat ringan dan berjalan sepenuhnya di perangkat. " +
                            "Jawablah dalam Bahasa Indonesia secara singkat, padat, dan ramah."
                ),
                tools = listOf(tool(AgentTools())), // Daftarkan native tool calling
                thinkingConfig = ThinkingConfig(enableThinking = false), // Hemat RAM
                automaticToolCalling = true
            )
            conversation = engine!!.createConversation(conversationConfig)

            Log.i(TAG, "Engine dan Conversation berhasil diinisialisasi")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Gagal inisialisasi Engine", e)
            release()
            false
        }
    }

    /** Kirim prompt ke agen dan kembalikan balasan sebagai String. */
    fun askAgent(prompt: String): String {
        return try {
            Log.i(TAG, "Prompt: $prompt")
            // sendMessage(String) sinkron dan menangani pemanggilan tool native secara otomatis
            // (automaticToolCalling = true), lalu mengembalikan pesan akhir berupa [Message].
            val text = conversation!!.sendMessage(prompt).toString()
            Log.i(TAG, "Balasan: $text")
            text
        } catch (e: Exception) {
            Log.e(TAG, "Gagal memproses prompt", e)
            "Error: ${e.message ?: e.toString()}"
        }
    }

    /** Bebaskan memori (conversation dan engine) untuk menghindari memory leak. */
    fun release() {
        conversation?.close()
        conversation = null
        engine?.close()
        engine = null
        Log.i(TAG, "Memori agen dibebaskan")
    }
}