package com.vitalflow.app.utils


import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

@UnstableApi
object CacheSingleton {
    private var simpleCache: SimpleCache? = null

    fun getInstance(context: Context): SimpleCache {
        return simpleCache ?: synchronized(this) {
            simpleCache ?: SimpleCache(
                File(context.cacheDir, "VitalFlowai_cache"),
                LeastRecentlyUsedCacheEvictor(200 * 1024 * 1024) // 200 MB cache size
            ).also { simpleCache = it }
        }
    }
}

