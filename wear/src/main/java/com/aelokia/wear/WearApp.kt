package com.aelokia.wear

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.aelokia.wear.data.WatchLibraryStore
import com.aelokia.wear.data.WearPreferences
import com.aelokia.wear.data.WearRepository
import com.aelokia.wear.network.WatchInnerTubeClient
import com.aelokia.wear.network.WatchLyricsClient
import com.aelokia.wear.playback.WatchPlaybackController
import com.aelokia.wear.playback.WearCacheManager
import com.aelokia.wear.sync.WearSyncClient
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class WearApp : Application(), ImageLoaderFactory {

    lateinit var okHttpClient: OkHttpClient
        private set

    lateinit var preferences: WearPreferences
        private set

    lateinit var libraryStore: WatchLibraryStore
        private set

    lateinit var cacheManager: WearCacheManager
        private set

    lateinit var repository: WearRepository
        private set

    lateinit var syncClient: WearSyncClient
        private set

    lateinit var innerTubeClient: WatchInnerTubeClient
        private set

    lateinit var lyricsClient: WatchLyricsClient
        private set

    lateinit var watchPlayback: WatchPlaybackController
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        okHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
        preferences = WearPreferences(this)
        libraryStore = WatchLibraryStore(this)
        cacheManager = WearCacheManager(this, preferences)
        repository = WearRepository(this, preferences, libraryStore)
        syncClient = WearSyncClient(this, repository)
        innerTubeClient = WatchInnerTubeClient(okHttpClient, preferences, repository)
        lyricsClient = WatchLyricsClient(okHttpClient)
        watchPlayback = WatchPlaybackController(this, repository, syncClient)
    }

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .memoryCache {
            MemoryCache.Builder(this)
                .maxSizePercent(0.15)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(cacheDir.resolve("coil_artwork_cache"))
                .maxSizeBytes(25L * 1024 * 1024)
                .build()
        }
        .crossfade(true)
        .build()

    companion object {
        lateinit var instance: WearApp
            private set
    }
}
