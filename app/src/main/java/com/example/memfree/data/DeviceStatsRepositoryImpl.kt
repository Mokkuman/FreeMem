package com.example.memfree.data

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import com.example.memfree.domain.model.MemoryInfo
import com.example.memfree.domain.model.StorageInfo
import com.example.memfree.domain.repository.DeviceStatsRepository

class DeviceStatsRepositoryImpl(private val context: Context) : DeviceStatsRepository {

    override fun storage(): StorageInfo {
        val stat = StatFs(Environment.getDataDirectory().path)
        return StorageInfo(stat.availableBytes, stat.totalBytes)
    }

    override fun memory(): MemoryInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo().also(am::getMemoryInfo)
        return MemoryInfo(info.availMem, info.totalMem)
    }
}
