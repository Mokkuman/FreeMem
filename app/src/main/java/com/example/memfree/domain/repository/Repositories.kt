package com.example.memfree.domain.repository

import com.example.memfree.domain.model.MediaItem
import com.example.memfree.domain.model.MemoryInfo
import com.example.memfree.domain.model.StorageInfo

interface DeviceStatsRepository {
    fun storage(): StorageInfo
    fun memory(): MemoryInfo
}

interface ProcessRepository {
    /** Asks the OS to stop cached background processes of user apps. Returns how many apps were signalled. */
    fun stopBackgroundApps(): Int
}

interface CacheRepository {
    /** Deletes this app's cache and returns the bytes freed. */
    suspend fun clearOwnCache(): Long
}

interface MediaRepository {
    suspend fun largest(limit: Int): List<MediaItem>

    /**
     * Builds a system-confirmed delete request for [uris]; null when unsupported on this OS version.
     * The returned token is opaque to the domain and handed back to the UI to launch.
     */
    fun createDeleteRequest(uris: List<String>): DeleteRequest?
}

/** Opaque handle to a platform delete confirmation. */
interface DeleteRequest
