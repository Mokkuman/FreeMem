package com.example.memfree.domain

import com.example.memfree.domain.model.MediaItem
import com.example.memfree.domain.model.MemoryInfo
import com.example.memfree.domain.model.StorageInfo
import com.example.memfree.domain.repository.*

class FakeStats(var available: Long = 1_000) : DeviceStatsRepository {
    override fun storage() = StorageInfo(10, 100)
    override fun memory() = MemoryInfo(available, 4_000)
}

class FakeProcesses(private val stats: FakeStats, private val reclaim: Long) : ProcessRepository {
    var calls = 0
    override fun stopBackgroundApps(): Int { calls++; stats.available += reclaim; return 3 }
}

class FakeMedia(var items: List<MediaItem> = emptyList(), var request: DeleteRequest? = object : DeleteRequest {}) : MediaRepository {
    var lastDeleted: List<String>? = null
    override suspend fun largest(limit: Int) = items.take(limit)
    override fun createDeleteRequest(uris: List<String>): DeleteRequest? { lastDeleted = uris; return request }
}
