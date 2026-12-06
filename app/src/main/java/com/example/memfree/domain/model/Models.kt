package com.example.memfree.domain.model

data class StorageInfo(val freeBytes: Long, val totalBytes: Long)

data class MemoryInfo(val availableBytes: Long, val totalBytes: Long)

data class DeviceStats(val storage: StorageInfo, val memory: MemoryInfo)

enum class MediaType { IMAGE, VIDEO }

/** A media file on shared storage. [uri] is a content:// URI string, kept as String to keep the domain framework-free. */
data class MediaItem(
    val uri: String,
    val name: String,
    val sizeBytes: Long,
    val type: MediaType,
)

data class RamResult(val availableBefore: Long, val availableAfter: Long) {
    val gainedBytes: Long get() = (availableAfter - availableBefore).coerceAtLeast(0)
}
