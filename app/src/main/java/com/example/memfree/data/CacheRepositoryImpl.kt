package com.example.memfree.data

import android.content.Context
import com.example.memfree.domain.repository.CacheRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File

class CacheRepositoryImpl(
    private val context: Context,
    private val io: CoroutineDispatcher,
) : CacheRepository {

    override suspend fun clearOwnCache(): Long = withContext(io) {
        listOfNotNull(context.cacheDir, context.externalCacheDir).sumOf(::deleteContents)
    }

    private fun deleteContents(dir: File): Long {
        var freed = 0L
        dir.listFiles()?.forEach { file ->
            if (file.isDirectory) freed += deleteContents(file)
            val size = file.length()
            if (file.delete()) freed += size
        }
        return freed
    }
}
