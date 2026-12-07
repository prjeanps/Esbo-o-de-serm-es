package com.example.util

import java.util.Locale

object PixPayloadHelper {
    const val DEFAULT_PIX_KEY = "prjeanps89@gmail.com"
    const val DEFAULT_RECIPIENT_NAME = "PR JEAN PAULO DA SILVA"
    const val DEFAULT_CITY = "BRASIL"
    const val DEFAULT_TX_ID = "PREGUEAPP"

    private fun tlv(id: String, value: String): String {
        val len = String.format(Locale.US, "%02d", value.length)
        return "$id$len$value"
    }

    /**
     * Computes CRC-16 CCITT-FALSE (poly 0x1021, init 0xFFFF) per EMV QRCPS-MPM / Banco Central do Brasil PIX spec.
     */
    fun crc16Ccitt(payload: String): String {
        var crc = 0xFFFF
        val bytes = payload.toByteArray(Charsets.UTF_8)
        for (b in bytes) {
            crc = crc xor ((b.toInt() and 0xFF) shl 8)
            for (bit in 0 until 8) {
                crc = if ((crc and 0x8000) != 0) {
                    ((crc shl 1) xor 0x1021) and 0xFFFF
                } else {
                    (crc shl 1) and 0xFFFF
                }
            }
        }
        return String.format(Locale.US, "%04X", crc and 0xFFFF)
    }

    /**
     * Builds a static PIX BR Code ("Copia e Cola") payload compatible with Brazilian banking apps.
     */
    fun buildStaticPixPayload(
        pixKey: String = DEFAULT_PIX_KEY,
        recipientName: String = DEFAULT_RECIPIENT_NAME,
        city: String = DEFAULT_CITY,
        amountBrl: Double? = null,
        txId: String = DEFAULT_TX_ID
    ): String {
        val cleanName = recipientName.trim().take(25).ifBlank { DEFAULT_RECIPIENT_NAME }
        val cleanCity = city.trim().take(15).ifBlank { DEFAULT_CITY }
        val cleanTxId = txId.trim().replace(Regex("[^a-zA-Z0-9]"), "").take(25).ifBlank { "***" }

        val merchantAccountInfo = tlv("00", "br.gov.bcb.pix") + tlv("01", pixKey.trim())
        val additionalData = tlv("05", cleanTxId)

        val sb = StringBuilder()
        sb.append(tlv("00", "01")) // Payload Format Indicator
        sb.append(tlv("26", merchantAccountInfo)) // Merchant Account Info (PIX GUI + Key)
        sb.append(tlv("52", "0000")) // Merchant Category Code
        sb.append(tlv("53", "986")) // Currency Code (986 = BRL)
        if (amountBrl != null && amountBrl > 0.0) {
            sb.append(tlv("54", String.format(Locale.US, "%.2f", amountBrl)))
        }
        sb.append(tlv("58", "BR")) // Country Code
        sb.append(tlv("59", cleanName)) // Merchant Name
        sb.append(tlv("60", cleanCity)) // Merchant City
        sb.append(tlv("62", additionalData)) // Additional Data Field (txId)
        sb.append("6304") // CRC16 header

        val checksum = crc16Ccitt(sb.toString())
        sb.append(checksum)
        return sb.toString()
    }
}
