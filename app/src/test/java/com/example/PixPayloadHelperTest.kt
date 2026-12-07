package com.example

import com.example.util.PixPayloadHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PixPayloadHelperTest {

    @Test
    fun crc16Ccitt_matchesStandardEmvVector() {
        // Standard CCITT-FALSE check value for "123456789" is 0x29B1
        assertEquals("29B1", PixPayloadHelper.crc16Ccitt("123456789"))
    }

    @Test
    fun buildStaticPixPayload_containsEmailKeyAndValidCrc() {
        val payload = PixPayloadHelper.buildStaticPixPayload(
            pixKey = "prjeanps89@gmail.com",
            amountBrl = null
        )
        assertTrue(payload.startsWith("000201"))
        assertTrue(payload.contains("br.gov.bcb.pix"))
        assertTrue(payload.contains("prjeanps89@gmail.com"))
        assertTrue(payload.contains("5303986"))
        assertTrue(payload.contains("5802BR"))
        assertTrue(payload.contains("6304"))
        // Last 4 characters must match CRC over everything preceding them
        val bodyWithoutCrc = payload.dropLast(4)
        val crc = payload.takeLast(4)
        assertEquals(PixPayloadHelper.crc16Ccitt(bodyWithoutCrc), crc)
    }

    @Test
    fun buildStaticPixPayload_withAmountIncludesTag54() {
        val payload = PixPayloadHelper.buildStaticPixPayload(
            pixKey = "prjeanps89@gmail.com",
            amountBrl = 25.0
        )
        assertTrue(payload.contains("540525.00"))
        val bodyWithoutCrc = payload.dropLast(4)
        val crc = payload.takeLast(4)
        assertEquals(PixPayloadHelper.crc16Ccitt(bodyWithoutCrc), crc)
    }
}
