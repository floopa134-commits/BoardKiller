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
        val bytes = intArrayOf(address and 0xFF, (address shr 8) and 0xFF, command and 0xFF, (command shr 8) and 0xFF)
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

    fun fromParsedCommand(addressHex: String, commandHex: String): IntArray? {
        return try {
            val addr = parseLittleEndian16(addressHex)
            val cmd = parseLittleEndian16(commandHex)
            encode(addr, cmd)
        } catch (e: Exception) { null }
    }

    private fun parseLittleEndian16(hex: String): Int {
        val parts = hex.trim().split("\\s+".toRegex())
        val b0 = parts.getOrNull(0)?.toInt(16) ?: 0
        val b1 = parts.getOrNull(1)?.toInt(16) ?: 0
        return (b1 shl 8) or b0
    }
}