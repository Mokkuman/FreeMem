package com.example.memfree.domain.usecase

import com.example.memfree.domain.model.DeviceStats
import com.example.memfree.domain.model.MediaItem
import com.example.memfree.domain.model.RamResult
import com.example.memfree.domain.repository.CacheRepository
import com.example.memfree.domain.repository.DeleteRequest
import com.example.memfree.domain.repository.DeviceStatsRepository
import com.example.memfree.domain.repository.MediaRepository
import com.example.memfree.domain.repository.ProcessRepository
import kotlinx.coroutines.delay

class GetDeviceStatsUseCase(private val stats: DeviceStatsRepository) {
    operator fun invoke() = DeviceStats(stats.storage(), stats.memory())
}

class FreeRamUseCase(
    private val processes: ProcessRepository,
    private val stats: DeviceStatsRepository,
    private val settleMillis: Long = 1_500,
) {
    suspend operator fun invoke(): RamResult {
        val before = stats.memory().availableBytes
        processes.stopBackgroundApps()
        delay(settleMillis) // let the OS reclaim memory before measuring again
        return RamResult(before, stats.memory().availableBytes)
    }
}

class ClearCacheUseCase(private val cache: CacheRepository) {
    suspend operator fun invoke(): Long = cache.clearOwnCache()
}

class FindLargeMediaUseCase(private val media: MediaRepository) {
    suspend operator fun invoke(limit: Int = DEFAULT_LIMIT): List<MediaItem> = media.largest(limit)

    companion object { const val DEFAULT_LIMIT = 40 }
}

class CreateDeleteRequestUseCase(private val media: MediaRepository) {
    operator fun invoke(items: Collection<MediaItem>): DeleteRequest? =
        if (items.isEmpty()) null else media.createDeleteRequest(items.map { it.uri })
}
