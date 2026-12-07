package com.example.miniagent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test untuk memverifikasi logika di [AgentTools] berjalan akurat
 tanpa perlu model atau perangkat nyata.
 */
class AgentLogicTest {

    private val tools = AgentTools()

    @Test
    fun addNumbers_menghasilkanJumlahYangBenar() {
        assertEquals(42, tools.addNumbers(17, 25))
        assertEquals(0, tools.addNumbers(0, 0))
        assertEquals(-3, tools.addNumbers(-1, -2))
        assertEquals(100, tools.addNumbers(50, 50))
    }

    @Test
    fun getCurrentTime_mengembalikanStringTidakKosong() {
        val waktu = tools.getCurrentTime()
        assertNotNull(waktu)
        assertTrue(waktu.isNotEmpty())
    }
}