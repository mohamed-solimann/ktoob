package com.soliman.ktoob.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.soliman.ktoob.data.Episode
import com.soliman.ktoob.data.Podcast
import com.soliman.ktoob.ui.components.GlassCard
import com.soliman.ktoob.ui.components.KtoobBackButton
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.components.tapSurface
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette

/**
 * One podcast: its cover, what it is about, and its episodes.
 *
 * A podcast with a single episode shows that episode as the one row; a podcast with
 * many shows them in order. Either way the same play button starts an episode, so
 * nothing about the screen depends on how many there are.
 */
@Composable
fun PodcastScreen(
    podcast: Podcast,
    playingEpisodeId: String? = null,
    onPlay: (Episode) -> Unit,
    onBack: () -> Unit,
) {
    val c = KtoobPalette.colors
    KtoobBackdrop {
        LazyColumn(
            contentPadding = PaddingValues(top = 18.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KtoobBackButton(onBack)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "بودكاست",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = c.text,
                    )
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    Box(
                        Modifier
                            .size(112.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(podcast.colorStart), Color(podcast.colorEnd)))
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (podcast.coverUrl != null) {
                            AsyncImage(
                                model = podcast.coverUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf(18.dp, 34.dp, 24.dp).forEach { barHeight ->
                                    Box(
                                        Modifier
                                            .width(6.dp)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color.White.copy(alpha = 0.9f)),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            podcast.title,
                            fontFamily = Cairo,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            color = c.text,
                        )
                        Spacer(Modifier.height(4.dp))
                        if (podcast.description.isNotBlank()) {
                            Text(
                                podcast.description,
                                fontFamily = Cairo,
                                fontSize = 12.sp,
                                lineHeight = 19.sp,
                                color = c.muted,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (podcast.singleEpisode) "حلقة واحدة" else "${podcast.episodes.size} حلقات",
                            fontFamily = Cairo,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.muted,
                        )
                    }
                }
            }
            items(podcast.episodes) { episode ->
                EpisodeRow(
                    episode = episode,
                    playing = episode.id == playingEpisodeId,
                    onPlay = { onPlay(episode) },
                )
            }
        }
    }
}

@Composable
private fun EpisodeRow(episode: Episode, playing: Boolean, onPlay: () -> Unit) {
    val c = KtoobPalette.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        padding = 12.dp,
        onClick = onPlay,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(c.yellow)
                    .tapSurface(onPlay),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    episode.title,
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = c.text,
                )
                val minutes = (episode.durationMs / 60000L).toInt()
                Text(
                    when {
                        playing -> "بيتشغل دلوقتي"
                        minutes > 0 -> "$minutes دقيقة"
                        else -> "استماع"
                    },
                    fontFamily = Cairo,
                    fontSize = 11.sp,
                    color = c.muted,
                )
            }
        }
    }
}
