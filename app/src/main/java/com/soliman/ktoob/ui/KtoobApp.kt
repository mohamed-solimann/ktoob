package com.soliman.ktoob.ui

import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.data.Episode
import com.soliman.ktoob.data.HomeSections
import com.soliman.ktoob.data.Podcast
import com.soliman.ktoob.data.PodcastSection
import com.soliman.ktoob.data.RemoteBookRepository
import com.soliman.ktoob.data.fitCardImage
import com.soliman.ktoob.data.SampleLibrary
import com.soliman.ktoob.playback.KtoobPlaybackService
import com.soliman.ktoob.auth.GoogleSignIn
import com.soliman.ktoob.data.Account
import com.soliman.ktoob.data.AccountClient
import com.soliman.ktoob.data.AccountStore
import com.soliman.ktoob.data.Highlight
import com.soliman.ktoob.data.Unauthorized
import com.soliman.ktoob.ui.components.FirstRunGuide
import com.soliman.ktoob.ui.components.LaunchSplash
import com.soliman.ktoob.ui.screens.AccountScreen
import com.soliman.ktoob.ui.screens.ActivitiesScreen
import com.soliman.ktoob.ui.screens.BookScreen
import com.soliman.ktoob.ui.screens.ExploreScreen
import com.soliman.ktoob.ui.screens.HomeScreen
import com.soliman.ktoob.ui.screens.LibraryScreen
import com.soliman.ktoob.ui.components.MiniPlayerBar
import com.soliman.ktoob.ui.screens.PlayerScreen
import com.soliman.ktoob.ui.screens.PodcastScreen
import com.soliman.ktoob.ui.screens.ProfileScreen
import com.soliman.ktoob.ui.screens.ReaderScreen
import com.soliman.ktoob.ui.screens.SettingsScreen
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette
import com.soliman.ktoob.ui.theme.KtoobTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

sealed interface Route {
    data object Home : Route
    data object Explore : Route
    data object Library : Route
    data object Settings : Route
    data object Account : Route
    data object Profile : Route
    data object Activity : Route
    data class Book(val id: String) : Route
    data class Player(val id: String) : Route
    data class Reader(val id: String) : Route
    data class Podcast(val id: String) : Route
}

/** Small holder for the media session connection and its latest state. */
class PlayerHub {
    var controller: MediaController? = null
    var isPlaying by mutableStateOf(false)
    var positionMs by mutableStateOf(0L)
    var durationMs by mutableStateOf(0L)
    var speed by mutableStateOf(1f)
    var currentBookId by mutableStateOf<String?>(null)
    /** The title and the line under it of whatever is playing right now. */
    var itemIndex by mutableStateOf(0)
    var title by mutableStateOf("")
    var subtitle by mutableStateOf("")
}

@Composable
fun rememberPlayerHub(): PlayerHub {
    val context = LocalContext.current
    val hub = remember { PlayerHub() }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, KtoobPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                hub.controller = try {
                    future.get()
                } catch (t: Throwable) {
                    null
                }
            },
            MoreExecutors.directExecutor(),
        )
        onDispose {
            hub.controller = null
            MediaController.releaseFuture(future)
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            hub.controller?.let { c ->
                hub.isPlaying = c.isPlaying
                hub.positionMs = c.currentPosition.coerceAtLeast(0L)
                hub.durationMs = c.duration.coerceAtLeast(0L)
                hub.itemIndex = c.currentMediaItemIndex.coerceAtLeast(0)
                val meta = c.currentMediaItem?.mediaMetadata
                hub.title = meta?.title?.toString().orEmpty()
                hub.subtitle = meta?.artist?.toString().orEmpty()
            }
            delay(500)
        }
    }
    return hub
}


private fun audioDir(context: Context): File = File(context.filesDir, "audio").apply { mkdirs() }

fun localAudioFiles(context: Context, book: Book): List<File> =
    book.audioUrls.indices.map { File(audioDir(context), "${book.id}-$it.audio") }

fun isBookDownloaded(context: Context, book: Book): Boolean {
    val files = localAudioFiles(context, book)
    return files.isNotEmpty() && files.all { it.exists() && it.length() > 0 }
}

suspend fun downloadBook(context: Context, book: Book): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val files = localAudioFiles(context, book)
        book.audioUrls.forEachIndexed { index, url ->
            val target = files[index]
            if (!(target.exists() && target.length() > 0)) {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 120_000
                }
                conn.inputStream.use { input -> target.outputStream().use { output -> input.copyTo(output) } }
                conn.disconnect()
            }
        }
        true
    }.getOrDefault(false)
}

/**
 * Plays one podcast episode. A podcast with a single episode never needs a list, so
 * the home card calls this straight away; a show with many opens the episode list and
 * each row calls it with its own episode.
 */
fun playEpisode(hub: PlayerHub, podcast: Podcast, episode: Episode) {
    val controller = hub.controller ?: return
    hub.currentBookId = "ep:${episode.id}"
    val item = MediaItem.Builder()
        .setUri(episode.audioUrl)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(episode.title)
                .setArtist(podcast.title)
                .setAlbumTitle(podcast.title)
                .build()
        )
        .build()
    controller.setMediaItems(listOf(item))
    controller.prepare()
    controller.play()
}

fun playBook(context: Context, hub: PlayerHub, book: Book) {
    hub.currentBookId = book.id
    val controller = hub.controller ?: return
    val items = ArrayList<MediaItem>()
    val localFiles = localAudioFiles(context, book)
    book.audioUrls.forEachIndexed { index, url ->
        val title = book.audioTitles.getOrNull(index) ?: book.title
        val source = localFiles.getOrNull(index)?.takeIf { it.exists() && it.length() > 0 }?.toURI()?.toString() ?: url
        items.add(
            MediaItem.Builder()
                .setUri(source)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(title)
                        .setArtist(book.author)
                        .setAlbumTitle(book.title)
                        .build()
                )
                .build()
        )
    }
    if (items.isEmpty()) {
        val asset = book.audioAsset ?: return
        val resId = context.resources.getIdentifier(asset, "raw", context.packageName)
        if (resId == 0) return
        items.add(MediaItem.fromUri("android.resource://${context.packageName}/$resId"))
    }
    controller.setMediaItems(items)
    controller.prepare()
    controller.play()
}

@Composable
fun KtoobApp() {
    val context = LocalContext.current
    val repository = remember { RemoteBookRepository(context) }
    var books by remember { mutableStateOf(SampleLibrary.books) }
    // The dashboard also publishes the podcasts and the home section order; both come
    // from the same document as the books, so they load and refresh together.
    var podcasts by remember { mutableStateOf<List<Podcast>>(emptyList()) }
    var podcastSections by remember { mutableStateOf<List<PodcastSection>>(emptyList()) }
    var homeSections by remember { mutableStateOf(HomeSections.DEFAULT_HOME_SECTIONS) }
    var refreshing by remember { mutableStateOf(false) }
    var refreshMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        repository.cachedFeed()?.let { feed ->
            books = feed.books
            podcasts = feed.podcasts
            podcastSections = feed.podcastSections
            homeSections = feed.homeSections
        }
        repository.fetchFeed()?.let { feed ->
            books = feed.books
            podcasts = feed.podcasts
            podcastSections = feed.podcastSections
            homeSections = feed.homeSections
        }
    }
    val stack = remember { mutableStateListOf<Route>(Route.Home) }
    val current = stack.last()
    val open: (Route) -> Unit = { next -> if (stack.last() != next) stack.add(next) }
    val switchTab: (Route) -> Unit = { next ->
        stack.clear()
        stack.add(next)
    }
    val goBack: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    val homeListState = remember { androidx.compose.foundation.lazy.LazyListState() }
    val exploreListState = remember { androidx.compose.foundation.lazy.LazyListState() }
    val libraryListState = remember { androidx.compose.foundation.lazy.LazyListState() }
    androidx.activity.compose.BackHandler(enabled = stack.size > 1) { goBack() }
    var themeMode by remember { mutableStateOf("تلقائي") }
    var fontScale by remember { mutableStateOf(AccountStore(context).readerScale) }
    val scope = rememberCoroutineScope()
    val store = remember { AccountStore(context) }
    val client = remember { AccountClient() }
    val savedIds = remember { mutableStateListOf<String>().apply { addAll(store.saved()) } }
    val progress = remember { mutableStateMapOf<String, Float>().apply { putAll(store.progress()) } }
    var account by remember { mutableStateOf(store.account()) }
    var recent by remember { mutableStateOf(store.recent()) }
    var syncing by remember { mutableStateOf(false) }
    var accountMessage by remember { mutableStateOf<String?>(null) }
    var lastSync by remember { mutableStateOf(store.lastSync) }
    var pushJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    // Everything the person does is written to the phone first; the account copy follows.
    fun persist() {
        store.saveProgress(progress.toMap(), savedIds.toSet())
        val token = store.token() ?: return
        pushJob?.cancel()
        pushJob = scope.launch {
            delay(1200)
            runCatching { client.push(token, progress.toMap(), savedIds.toSet()) }
                .onSuccess { lastSync = System.currentTimeMillis(); store.lastSync = lastSync }
                .onFailure { if (it is Unauthorized) { store.saveToken(null) } }
        }
    }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("الكل") }
    val hub = rememberPlayerHub()
    val shareApp: () -> Unit = {
        runCatching {
            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    android.content.Intent.EXTRA_TEXT,
                    "ktoob — ملخصات كتب تقراها وتسمعها\nhttps://github.com/mohamed-solimann/ktoob",
                )
            }
            context.startActivity(android.content.Intent.createChooser(send, "شارك ktoob"))
        }
    }

    val dark = when (themeMode) {
        "فاتح" -> false
        "غامق" -> true
        else -> isSystemInDarkTheme()
    }

    // The opening moment plays over the app, never in front of it: nothing waits on it.
    var splash by remember { mutableStateOf(true) }

    // The two gestures are explained once, after the opening moment, and only if this
    // phone has never seen them. Pressing the button writes the flag, so it is shown
    // once per install; the settings row opens the same panel on purpose.
    var guide by remember { mutableStateOf(!store.guideSeen) }

    KtoobTheme(darkTheme = dark) {
        Box(Modifier.fillMaxSize().background(KtoobPalette.colors.bg).statusBarsPadding()) {
            when (val r = current) {
                is Route.Home -> HomeScreen(
                    books = books,
                    continueBook = books.firstOrNull { progress.containsKey(it.id) } ?: books.firstOrNull(),
                    continueProgress = progress[books.firstOrNull()?.id] ?: 0.35f,
                    selectedCategory = category,
                    onCategory = { category = it; switchTab(Route.Explore) },
                    onOpenBook = { open(Route.Book(it)) },
                    onPlay = { id ->
                        books.firstOrNull { it.id == id }?.let { playBook(context, hub, it) }
                        open(Route.Player(id))
                    },
                    onSearch = { switchTab(Route.Explore) },
                    podcasts = podcasts,
                    podcastSections = podcastSections,
                    sections = homeSections,
                    onOpenPodcast = { id ->
                        val pod = podcasts.firstOrNull { it.id == id }
                        if (pod != null && pod.singleEpisode) playEpisode(hub, pod, pod.episodes.first())
                        else open(Route.Podcast(id))
                    },
                    onPlayEpisode = { pod, ep -> playEpisode(hub, pod, ep) },
                    listState = homeListState,
                    refreshing = refreshing,
                    onRefresh = {
                        if (!refreshing) {
                            refreshing = true
                            refreshMessage = null
                            scope.launch {
                                val fresh = repository.fetchFeed()
                                refreshing = false
                                if (fresh != null) {
                                    books = fresh.books
                                    podcasts = fresh.podcasts
                                    homeSections = fresh.homeSections
                                } else {
                                    refreshMessage = "مش قادر أجيب آخر تحديث دلوقتي. الكتب اللي تحت دي آخر نسخة محفوظة على الموبايل."
                                }
                            }
                        }
                    },
                    refreshMessage = refreshMessage,
                )

                is Route.Explore -> ExploreScreen(
                    books = books,
                    query = query,
                    onQuery = { query = it },
                    category = category,
                    onCategory = { category = it },
                    onOpenBook = { open(Route.Book(it)) },
                    onPlay = { id ->
                        books.firstOrNull { it.id == id }?.let { playBook(context, hub, it) }
                        open(Route.Player(id))
                    },
                    listState = exploreListState,
                )

                is Route.Library -> LibraryScreen(
                    books = books,
                    savedIds = savedIds.toSet(),
                    progress = progress,
                    onOpenBook = { open(Route.Book(it)) },
                    listState = libraryListState,
                )

                is Route.Settings -> SettingsScreen(
                    themeMode = themeMode,
                    onThemeMode = { themeMode = it },
                    fontScale = fontScale,
                    onFontScale = { fontScale = it },
                    accountEmail = account?.email,
                    accountName = account?.name,
                    onOpenAccount = { open(Route.Account) },
                    onBack = { goBack() },
                    onShowGuide = { guide = true },
                    onPrivacy = {
                        runCatching {
                            context.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(AccountClient.BASE + "/privacy"),
                                )
                            )
                        }
                    },
                )

                is Route.Account -> AccountScreen(
                    account = account,
                    syncing = syncing,
                    message = accountMessage,
                    lastSync = lastSync,
                    onProfile = { open(Route.Profile) },
                    onLibrary = { switchTab(Route.Library) },
                    onActivity = { open(Route.Activity) },
                    onSettings = { open(Route.Settings) },
                    onShare = shareApp,
                    onSignIn = {
                        val activity = context as? android.app.Activity
                        if (activity == null) {
                            accountMessage = "تسجيل الدخول محتاج يشتغل من التطبيق نفسه."
                        } else {
                            syncing = true
                            accountMessage = null
                            scope.launch {
                                try {
                                    val token = GoogleSignIn.idToken(activity)
                                    val result = client.signIn(token)
                                    // Keep the phone's own progress, add what the account already had.
                                    result.progress.books.forEach { (id, value) ->
                                        val local = progress[id] ?: 0f
                                        if (value > local) progress[id] = value
                                    }
                                    savedIds.addAll(result.progress.saved.filter { !savedIds.contains(it) })
                                    account = result.account
                                    store.saveAccount(result.account)
                                    store.saveToken(token)
                                    store.saveProgress(progress.toMap(), savedIds.toSet())
                                    runCatching { client.push(token, progress.toMap(), savedIds.toSet()) }
                                    lastSync = System.currentTimeMillis()
                                    store.lastSync = lastSync
                                    accountMessage = "تم تسجيل الدخول، وتقدمك بقى محفوظ على حسابك."
                                } catch (t: Throwable) {
                                    accountMessage = if (!GoogleSignIn.configured) {
                                        "تسجيل الدخول لسه مش متظبط على السيرفر."
                                    } else {
                                        "تسجيل الدخول ما كملش. جرّب تاني."
                                    }
                                } finally {
                                    syncing = false
                                }
                            }
                        }
                    },
                    onSignOut = {
                        account = null
                        store.saveAccount(null)
                        accountMessage = "تم تسجيل الخروج. تقدمك على الموبايل زي ما هو."
                    },
                )

                is Route.Profile -> ProfileScreen(
                    account = account,
                    inProgress = progress.count { it.value > 0.02f && it.value < 0.98f },
                    saved = savedIds.size,
                    finished = progress.count { it.value >= 0.98f },
                    syncing = syncing,
                    message = accountMessage,
                    lastSync = lastSync,
                    onSignIn = { open(Route.Account) },
                    onSignOut = {
                        account = null
                        store.saveAccount(null)
                        accountMessage = "تم تسجيل الخروج. تقدمك على الموبايل زي ما هو."
                        goBack()
                    },
                    onBack = { goBack() },
                )

                is Route.Activity -> ActivitiesScreen(
                    books = books,
                    recent = recent,
                    onOpenBook = { open(Route.Book(it)) },
                    onBack = { goBack() },
                )

                is Route.Book -> {
                    val book = books.firstOrNull { it.id == r.id } ?: books.first()
                    LaunchedEffect(book.id) {
                        store.markOpened(book.id)
                        recent = store.recent()
                    }
                    var downloadTick by remember { mutableStateOf(0) }
                    val downloaded = remember(book.id, downloadTick) { isBookDownloaded(context, book) }
                    BookScreen(
                        book = book,
                        saved = savedIds.contains(book.id),
                        fontScale = fontScale,
                        onBack = { goBack() },
                        onToggleSave = {
                            if (savedIds.contains(book.id)) savedIds.remove(book.id) else savedIds.add(book.id)
                            persist()
                        },
                        onPlay = {
                            playBook(context, hub, book)
                            open(Route.Player(book.id))
                        },
                        onProgress = { progress[book.id] = it; persist() },
                        allBooks = books,
                        onOpenBook = { open(Route.Book(it)) },
                        onDownload = {
                            scope.launch {
                                downloadBook(context, book)
                                downloadTick++
                            }
                        },
                        downloaded = downloaded,
                        onRead = { open(Route.Reader(book.id)) },
                    )
                }

                is Route.Podcast -> {
                    val pod = podcasts.firstOrNull { it.id == r.id }
                    if (pod == null) {
                        goBack()
                    } else {
                        PodcastScreen(
                            podcast = pod,
                            playingEpisodeId = hub.currentBookId
                                ?.takeIf { it.startsWith("ep:") }
                                ?.removePrefix("ep:"),
                            onPlay = { ep -> playEpisode(hub, pod, ep) },
                            onBack = { goBack() },
                        )
                    }
                }

                is Route.Reader -> {
                    val book = books.firstOrNull { it.id == r.id } ?: books.first()
                    // Re-read the marks whenever one is added or removed.
                    var marksTick by remember { mutableStateOf(0) }
                    val marks = remember(book.id, marksTick) { store.highlights(book.id) }
                    ReaderScreen(
                        book = book,
                        fontScale = fontScale,
                        onBack = { goBack() },
                        onListen = {
                            playBook(context, hub, book)
                            open(Route.Player(book.id))
                        },
                        spokenSection = if (hub.currentBookId == book.id) hub.itemIndex else null,
                        spokenPositionMs = if (hub.currentBookId == book.id) hub.positionMs else 0L,
                        onFontScale = { next ->
                            fontScale = next
                            store.readerScale = next
                        },
                        highlights = marks,
                        onSaveHighlight = { section, paragraph, start, end, color, note ->
                            store.saveHighlight(
                                book.id,
                                Highlight(section, paragraph, color, note, start = start, end = end),
                            )
                            marksTick++
                        },
                        onRemoveHighlight = { section, paragraph, start, end ->
                            store.removeHighlight(book.id, section, paragraph, start, end)
                            marksTick++
                        },
                    )
                }

                is Route.Player -> {
                    val book = books.firstOrNull { it.id == r.id } ?: books.first()
                    PlayerScreen(
                        book = book,
                        isPlaying = hub.isPlaying,
                        positionMs = hub.positionMs,
                        durationMs = hub.durationMs,
                        speed = hub.speed,
                        onPlayPause = {
                            hub.controller?.let { c ->
                                if (c.isPlaying) c.pause() else c.play()
                            }
                        },
                        onSeek = { frac ->
                            val d = hub.durationMs
                            if (d > 0) hub.controller?.seekTo((d * frac).toLong())
                        },
                        onSpeed = {
                            val next = when (hub.speed) {
                                1f -> 1.25f
                                1.25f -> 1.5f
                                1.5f -> 2f
                                else -> 1f
                            }
                            hub.speed = next
                            hub.controller?.setPlaybackSpeed(next)
                        },
                        onSkip = { delta ->
                            hub.controller?.let { c -> c.seekTo((c.currentPosition + delta).coerceAtLeast(0L)) }
                        },
                        onClose = { goBack() },
                        onDownload = {},
                        onOpenText = { open(Route.Reader(book.id)) },
                    )
                }
            }

            val showBar = current is Route.Home || current is Route.Explore ||
                current is Route.Library || current is Route.Account
            // The sound keeps going when he leaves the player, so a small bar stays over the
            // navigation with the way back into it.
            val playingBook = books.firstOrNull { it.id == hub.currentBookId }
            val showMini = current !is Route.Player && (hub.title.isNotBlank() || playingBook != null)
            if (showMini) {
                MiniPlayerBar(
                    title = hub.title.ifBlank { playingBook?.title.orEmpty() },
                    subtitle = hub.subtitle.ifBlank { playingBook?.author.orEmpty() },
                    coverUrl = playingBook?.let { fitCardImage(it.cardImageUrl) ?: it.coverUrl },
                    colorStart = playingBook?.colorStart ?: 0xFF1D2B3A,
                    colorEnd = playingBook?.colorEnd ?: 0xFF0E1620,
                    isPlaying = hub.isPlaying,
                    progress = if (hub.durationMs > 0) hub.positionMs.toFloat() / hub.durationMs else 0f,
                    onPlayPause = {
                        hub.controller?.let { c -> if (c.isPlaying) c.pause() else c.play() }
                    },
                    onOpen = { playingBook?.let { open(Route.Player(it.id)) } },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (showBar) 104.dp else 22.dp),
                )
            }
            if (showBar) {
                KtoobBottomBar(
                    current = current,
                    onSelect = { switchTab(it) },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            if (splash) {
                LaunchSplash(
                    onDone = { splash = false },
                    modifier = Modifier.fillMaxSize().zIndex(20f),
                )
            }
            if (guide && !splash) {
                FirstRunGuide(
                    onDismiss = {
                        store.guideSeen = true
                        guide = false
                    },
                    modifier = Modifier.fillMaxSize().zIndex(30f),
                )
            }
        }
    }
}

@Composable
fun KtoobBottomBar(current: Route, onSelect: (Route) -> Unit, modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    val items = listOf(
        Triple("الرئيسية", Icons.Rounded.Home, Route.Home),
        Triple("استكشف", Icons.Rounded.Search, Route.Explore),
        Triple("مكتبتي", Icons.Rounded.MenuBook, Route.Library),
        Triple("الحساب", Icons.Rounded.Person, Route.Account),
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, c.bg.copy(alpha = 0.88f), c.bg)
                )
            )
            .padding(top = 26.dp),
    ) {
    Row(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(if (c.isDark) Color(0xFA16161A) else Color(0xFAFFFFFF))
            .border(1.dp, if (c.isDark) Color(0x1FFFFFFF) else Color(0x66FFFFFF), RoundedCornerShape(26.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { (label, icon, target) ->
            val selected = current::class == target::class
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelect(target) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (selected) c.yellow else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = if (selected) c.onYellow else c.muted,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    label,
                    fontFamily = Cairo,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) c.text else c.muted,
                )
            }
        }
    }
    }
}
