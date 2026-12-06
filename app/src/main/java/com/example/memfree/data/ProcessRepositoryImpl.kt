package com.example.memfree.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import com.example.memfree.domain.repository.ProcessRepository

class ProcessRepositoryImpl(private val context: Context) : ProcessRepository {

    override fun stopBackgroundApps(): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        // Package visibility (Android 11+): only launchable apps are visible, as declared in <queries>.
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val targets = context.packageManager.queryIntentActivities(launcher, 0)
            .map { it.activityInfo.applicationInfo }
            .filter { it.packageName != context.packageName && it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .distinctBy { it.packageName }
        targets.forEach { am.killBackgroundProcesses(it.packageName) }
        return targets.size
    }
}
