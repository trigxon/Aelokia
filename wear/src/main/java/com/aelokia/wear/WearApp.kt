package com.aelokia.wear

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.memory.MemoryCache
import com.aelokia.wear.data.WearRepository
import com.aelokia.wear.sync.WearSyncClient

class WearApp : Application(), ImageLoaderFactory {
    lateinit var repository: WearRepository
        private set
    lateinit var syncClient: WearSyncClient
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        repository = WearRepository(this)
        syncClient = WearSyncClient(this, repository)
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
