package com.example.memfree.di

import android.content.Context
import com.example.memfree.data.CacheRepositoryImpl
import com.example.memfree.data.DeviceStatsRepositoryImpl
import com.example.memfree.data.MediaRepositoryImpl
import com.example.memfree.data.ProcessRepositoryImpl
import com.example.memfree.domain.usecase.ClearCacheUseCase
import com.example.memfree.domain.usecase.CreateDeleteRequestUseCase
import com.example.memfree.domain.usecase.FindLargeMediaUseCase
import com.example.memfree.domain.usecase.FreeRamUseCase
import com.example.memfree.domain.usecase.GetDeviceStatsUseCase
import com.example.memfree.ui.main.MainViewModel
import kotlinx.coroutines.Dispatchers

/** Manual dependency graph: the single place where concrete classes are wired together. */
class AppContainer(context: Context) {
    private val app = context.applicationContext

    private val stats by lazy { DeviceStatsRepositoryImpl(app) }
    private val processes by lazy { ProcessRepositoryImpl(app) }
    private val cache by lazy { CacheRepositoryImpl(app, Dispatchers.IO) }
    private val media by lazy { MediaRepositoryImpl(app.contentResolver, Dispatchers.IO) }

    fun mainViewModelFactory() = MainViewModel.Factory(
        getDeviceStats = GetDeviceStatsUseCase(stats),
        freeRam = FreeRamUseCase(processes, stats),
        clearCache = ClearCacheUseCase(cache),
        findLargeMedia = FindLargeMediaUseCase(media),
        createDeleteRequest = CreateDeleteRequestUseCase(media),
    )
}
