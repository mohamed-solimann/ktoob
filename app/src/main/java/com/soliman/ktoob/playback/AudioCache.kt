package com.soliman.ktoob.playback

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/**
 * One disk cache for everything the player streams.
 *
 * Without it every open of a book downloaded the chapters from Cloudinary again, which
 * costs bandwidth and makes a re-listen wait on the network. With it the first listen is
 * stored on the device and the second one plays from disk, even with no connection.
 *
 * The cap is on the whole cache, not per book: the least recently played chapter is the
 * first to go when it fills up. A book the listener downloaded on purpose is kept in
 * `files/audio` and is never touched by this cache.
 */
@UnstableApi
object AudioCache {

    /** 300 MB is about 17 hours of the 96 kbps narration, or ~17 of these books. */
    private const val MAX_BYTES = 300L * 1024 * 1024

    private var cache: SimpleCache? = null
    private var sourceFactory: DataSource.Factory? = null

    /**
     * The factory the player reads through: cache first, Cloudinary second. Falls back to
     * plain HTTP if the cache cannot be opened (a corrupt index must not stop playback).
     */
    @Synchronized
    fun dataSourceFactory(context: Context): DataSource.Factory {
        sourceFactory?.let { return it }
        val app = context.applicationContext
        val http = DefaultHttpDataSource.Factory()
            .setUserAgent("ktoob")
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(60_000)
            .setAllowCrossProtocolRedirects(true)
        val factory = runCatching {
            val simple = SimpleCache(
                File(app.filesDir, "audio_cache"),
                LeastRecentlyUsedCacheEvictor(MAX_BYTES),
                StandaloneDatabaseProvider(app),
            )
            cache = simple
            CacheDataSource.Factory()
                .setCache(simple)
                .setUpstreamDataSourceFactory(http)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        }.getOrElse { http }
        sourceFactory = factory
        return factory
    }

    /** Called when the player goes away; the next start opens the cache again. */
    @Synchronized
    fun release() {
        runCatching { cache?.release() }
        cache = null
        sourceFactory = null
    }
}
