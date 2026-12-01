package com.mrvisiontech.banglacalendar

import java.io.InputStream
import java.io.ByteArrayOutputStream

/** Enforce limits while reading, rather than after allocating the entire document. */
object SafeInput {
    const val IMPORT_LIMIT = 2_000_000
    const val BACKUP_LIMIT = 16_000_000
    fun read(stream: InputStream, limit: Int): ByteArray {
        require(limit > 0)
        val out = ByteArrayOutputStream(minOf(limit, 8192))
        val buffer = ByteArray(8192)
        while (true) {
            val n = stream.read(buffer)
            if (n < 0) break
            if (n == 0) {
                val single = stream.read()
                if (single < 0) break
                require(out.size() < limit) { "Input too large" }
                out.write(single)
            } else {
                require(n <= limit - out.size()) { "Input too large" }
                out.write(buffer, 0, n)
            }
        }
        return out.toByteArray()
    }
}
