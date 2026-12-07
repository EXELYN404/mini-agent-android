package com.example.miniagent

import com.google.ai.edge.litertlm.Tool
import com.google.ai.edge.litertlm.ToolParam
import com.google.ai.edge.litertlm.ToolSet

/**
 * Kumpulan tool native yang diekspos ke model LiteRT-LM.
 * Implementasi [ToolSet] agar dapat terdaftar melalui `tool(AgentTools())`
 * dalam [ConversationConfig] (lihat [AgentEngine]).
 */
class AgentTools : ToolSet {

    @Tool(description = "Mengembalikan tanggal dan waktu saat ini pada perangkat.")
    fun getCurrentTime(): String {
        return java.time.LocalDateTime.now().toString()
    }

    @Tool(description = "Menjumlahkan dua angka bulat.")
    fun addNumbers(
        @ToolParam(description = "Angka pertama") a: Int,
        @ToolParam(description = "Angka kedua") b: Int
    ): Int {
        return a + b
    }
}