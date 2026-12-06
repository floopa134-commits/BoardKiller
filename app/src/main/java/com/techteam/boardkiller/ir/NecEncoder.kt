package com.techteam.boardkiller.ir

object NecEncoder {
    private const val HDR_MARK = 9000
    private const val HDR_SPACE = 4500
    private const val BIT_MARK = 560
    private const val ONE_SPACE = 1690
    private const val ZERO_SPACE = 560

    fun encode(address: Int, command: Int): IntArray {
        val pattern = mutableListOf<Int>()
        pattern.add(HDR_MARK)
        pattern.add(HDR_SPACE)

        val bytes = intArrayOf(
            address and 0xFF, (address shr 8) and 0xFF,
            command and 0xFF, (command shr 8) and 0xFF
        )

        for (byte in bytes) {
            for (i in 0 until 8) {
                val bit = (byte shr i) and 1
                pattern.add(BIT_MARK)
                pattern.add(if (bit == 1) ONE_SPACE else ZERO_SPACE)
            }
        }
        pattern.add(BIT_MARK)
        return pattern.toIntArray()
    }

    fun fromParsedCommand(parsed: String): IntArray? {
        val parts = parsed.split("|")
        if (parts.size != 3) return null
        val proto = parts[0]
        val addrStr = parts[1]
        val cmdStr = parts[2]

        if (!proto.contains("NEC", ignoreCase = true)) return null // Пока поддерживаем только NEC

        val addr = parseLittleEndian16(addrStr) ?: return null
        val cmd = parseLittleEndian16(cmdStr) ?: return null
        return encode(addr, cmd)
    }

    private fun parseLittleEndian16(hex: String): Int? {
        return try {
            val parts = hex.trim().split("\\s+".toRegex())
            val b0 = parts.getOrNull(0)?.toInt(16) ?: 0
            val b1 = parts.getOrNull(1)?.toInt(16) ?: 0
            (b1 shl 8) or b0
        } catch (e: Exception) { null }
    }
}