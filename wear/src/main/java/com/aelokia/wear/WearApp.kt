package com.aelokia.wear

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.memory.MemoryCache
import com.aelokia.wear.data.WearRepository
import com.aelokia.wear.sync.WearSyncClient
import com.aelokia.wear.playback.WearCacheManager
import com.aelokia.wear.playback.WatchPlaybackController
import com.aelokia.wear.playback.WatchStreamResolver
import okhttp3.OkHttpClient

class WearApp : Application(), ImageLoaderFactory {
    lateinit var repository: WearRepository
        private set
    lateinit var syncClient: WearSyncClient
        private set
    internal lateinit var cacheManager: WearCacheManager
        private set
    internal lateinit var streamResolver: WatchStreamResolver
        private set
    internal lateinit var playbackController: WatchPlaybackController
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        repository = WearRepository(this)
        syncClient = WearSyncClient(this, repository)
        cacheManager = WearCacheManager(this)
        streamResolver = WatchStreamResolver(OkHttpClient())
        playbackController = WatchPlaybackController(this, repository, syncClient)
    }

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .memoryCache { MemoryCache.Builder(this).maxSizeBytes(4 * 1024 * 1024).build() }
        .crossfade(false)
        .build()

    companion object {
        lateinit var instance: WearApp
            private set
    }
}
