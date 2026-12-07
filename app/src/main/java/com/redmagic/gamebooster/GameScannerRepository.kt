package com.redmagic.gamebooster

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GameScannerRepository(private val context: Context) {
    suspend fun scanGames(): List<GameInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .asSequence()
            .filter { info ->
                (info.flags and ApplicationInfo.FLAG_SYSTEM) == 0 &&
                    (info.category == ApplicationInfo.CATEGORY_GAME ||
                     info.packageName.contains("game", ignoreCase = true))
            }
            .map { info ->
                val label = pm.getApplicationLabel(info).toString()
                val version = runCatching {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(info.packageName, 0).versionName ?: "—"
                }.getOrDefault("—")
                GameInfo(label, info.packageName, version)
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }
}
