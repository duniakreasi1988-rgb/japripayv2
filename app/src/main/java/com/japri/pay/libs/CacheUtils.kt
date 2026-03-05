package com.japri.pay.libs

import android.content.Context
import java.io.File
import kotlin.math.ln
import kotlin.math.pow

object CacheUtils {

    data class CacheStat(
        val bytes: Long,
        val files: Int
    )

    // Hitung ukuran cache + jumlah file
    fun getCacheStat(context: Context): CacheStat {
        var totalBytes = 0L
        var totalFiles = 0

        fun File.sizeAndCount(): Pair<Long, Int> {
            var size = 0L
            var count = 0
            val children = listFiles() ?: return 0L to 0
            for (f in children) {
                if (f.isDirectory) {
                    val (s, c) = f.sizeAndCount()
                    size += s; count += c
                } else {
                    size += f.length()
                    count += 1
                }
            }
            return size to count
        }

        fun add(dir: File?) {
            if (dir == null || !dir.exists()) return
            val (s, c) = dir.sizeAndCount()
            totalBytes += s
            totalFiles += c
        }

        add(context.cacheDir)
        add(context.codeCacheDir)
        context.externalCacheDirs?.forEach { add(it) }

        return CacheStat(bytes = totalBytes, files = totalFiles)
    }

    // Hapus isi cache (internal + external + codeCache)
    fun clearCache(context: Context): Boolean {
        var ok = true

        fun File.clearChildren(): Boolean {
            var allOk = true
            val children = listFiles() ?: return true
            for (f in children) {
                val r = if (f.isDirectory) f.deleteRecursively() else f.delete()
                if (!r && f.exists()) allOk = false
            }
            return allOk
        }

        context.cacheDir?.let { ok = ok && it.clearChildren() }
        context.codeCacheDir?.let { ok = ok && it.clearChildren() }
        context.externalCacheDirs?.forEach { dir -> ok = ok && (dir?.clearChildren() ?: true) }

        return ok
    }

    // Format bytes ke string yang enak dibaca
    fun humanize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups = (ln(bytes.toDouble()) / ln(1024.0)).toInt()
        return String.format("%.2f %s", bytes / 1024.0.pow(digitGroups.toDouble()), units[digitGroups])
    }
}