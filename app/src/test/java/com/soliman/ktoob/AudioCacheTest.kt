package com.soliman.ktoob

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soliman.ktoob.playback.AudioCache
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

/** The player must read through the disk cache, and must not blow up if it is missing. */
@UnstableApi
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AudioCacheTest {

    @Test
    fun thePlayerReadsThroughOneDiskCache() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val first = AudioCache.dataSourceFactory(context)
        val second = AudioCache.dataSourceFactory(context)
        assertSame("one cache per process", first, second)
        assertTrue("cache folder on the device", File(context.filesDir, "audio_cache").exists())

        val player = ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(first))
            .build()
        assertNotNull(player)
        player.release()
        AudioCache.release()
    }
}
