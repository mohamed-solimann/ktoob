package com.soliman.ktoob

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.down
import androidx.compose.ui.test.up
import androidx.compose.ui.test.center
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.compose.ui.geometry.Offset
import com.soliman.ktoob.data.Highlight
import com.soliman.ktoob.data.SampleLibrary
import com.soliman.ktoob.data.parseLibraryJson
import com.soliman.ktoob.data.Account
import com.soliman.ktoob.data.AccountStore
import com.soliman.ktoob.ui.components.FirstRunGuide
import com.soliman.ktoob.ui.components.LaunchSplash
import com.soliman.ktoob.ui.screens.AccountScreen
import com.soliman.ktoob.ui.screens.ProfileScreen
import com.soliman.ktoob.ui.screens.ActivitiesScreen
import com.soliman.ktoob.ui.screens.BookScreen
import com.soliman.ktoob.ui.screens.ExploreScreen
import com.soliman.ktoob.ui.screens.HomeScreen
import com.soliman.ktoob.ui.screens.PodcastScreen
import com.soliman.ktoob.ui.screens.LibraryScreen
import com.soliman.ktoob.ui.components.MiniPlayerBar
import com.soliman.ktoob.ui.screens.PlayerScreen
import com.soliman.ktoob.ui.screens.ReaderScreen
import com.soliman.ktoob.ui.screens.SettingsScreen
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.soliman.ktoob.ui.KtoobBottomBar
import com.soliman.ktoob.ui.components.GlassCard
import com.soliman.ktoob.ui.Route
import com.soliman.ktoob.ui.theme.KtoobTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val books = SampleLibrary.books

    private var dark by mutableStateOf(false)

    private fun shot(name: String, bar: Route? = null, after: (() -> Unit)? = null, content: @Composable () -> Unit) {
        dark = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = dark) {
                    Box(Modifier.fillMaxSize()) {
                        content()
                        if (bar != null) {
                            KtoobBottomBar(
                                current = bar,
                                onSelect = {},
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
        after?.invoke()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/${name}_light.png")
        dark = true
        after?.invoke()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/${name}_dark.png")
    }

    @Test
    fun home() = shot("01_home", Route.Home) {
        HomeScreen(
            books = books,
            continueBook = books.first(),
            continueProgress = 0.42f,
            selectedCategory = "الكل",
            onCategory = {},
            onOpenBook = {},
            onPlay = {},
            onSearch = {},
            carouselIntervalMs = 0,
        )
    }


    @Test
    fun homeRefreshing() = shot("01d_home_refreshing", Route.Home) {
        HomeScreen(
            books = books,
            continueBook = books.first(),
            continueProgress = 0.42f,
            selectedCategory = "الكل",
            onCategory = {},
            onOpenBook = {},
            onPlay = {},
            onSearch = {},
            refreshing = true,
        )
    }

    @Test
    fun homeRefreshFailed() = shot("01e_home_refresh_failed", Route.Home) {
        HomeScreen(
            books = books,
            continueBook = books.first(),
            continueProgress = 0.42f,
            selectedCategory = "الكل",
            onCategory = {},
            onOpenBook = {},
            onPlay = {},
            onSearch = {},
            refreshMessage = "مش قادر أجيب آخر تحديث دلوقتي. الكتب اللي تحت دي آخر نسخة محفوظة على الموبايل.",
        )
    }

    @Test
    fun homeEnd() {
        val content: @Composable () -> Unit = {
            HomeScreen(
                books = books,
                continueBook = books.first(),
                continueProgress = 0.42f,
                selectedCategory = "الكل",
                onCategory = {},
                onOpenBook = {},
                onPlay = {},
                onSearch = {},
            )
        }
        shot(
            "01b_home_sections",
            Route.Home,
            after = { composeRule.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(6) },
        ) { content() }
    }

    @Test
    fun homeEndShot() {
        shot(
            "01c_home_end",
            Route.Home,
            after = { composeRule.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(14) },
        ) {
            HomeScreen(
                books = books,
                continueBook = books.first(),
                continueProgress = 0.42f,
                selectedCategory = "الكل",
                onCategory = {},
                onOpenBook = {},
                onPlay = {},
                onSearch = {},
            )
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xxhdpi")
    fun homeNarrow320() {
        shot("07_home_320dp", Route.Home) {
            HomeScreen(
                books = books,
                continueBook = books.first(),
                continueProgress = 0.42f,
                selectedCategory = "الكل",
                onCategory = {},
                onOpenBook = {},
                onPlay = {},
                onSearch = {},
            )
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h720dp-xxhdpi")
    fun homeNarrow360() {
        shot("08_home_360dp", Route.Home) {
            HomeScreen(
                books = books,
                continueBook = books.first(),
                continueProgress = 0.42f,
                selectedCategory = "الكل",
                onCategory = {},
                onOpenBook = {},
                onPlay = {},
                onSearch = {},
            )
        }
    }

    @Test
    fun explore() = shot("02_explore", Route.Explore) {
        ExploreScreen(books = books, query = "", onQuery = {}, category = "الكل", onCategory = {}, onOpenBook = {}, onPlay = {})
    }

    @Test
    fun book() = shot("03_book") {
        BookScreen(
            book = books.first(), saved = false, fontScale = 1f, onBack = {}, onToggleSave = {},
            onPlay = {}, onProgress = {}, allBooks = books, onOpenBook = {}, downloaded = false,
        )
    }

    @Test
    fun bookSummaryIsShort() {
        dark = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = dark) {
                    BookScreen(
                        book = books.first(), saved = true, fontScale = 1f, onBack = {}, onToggleSave = {},
                        onPlay = {}, onProgress = {}, allBooks = books, onOpenBook = {}, downloaded = false,
                    )
                }
            }
        }
        composeRule.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(7)
        composeRule.waitForIdle()
        // The idea is a taste of four lines now; the whole summary is behind «قراءة».
        org.junit.Assert.assertTrue(
            "the old expand toggle is gone",
            composeRule.onAllNodesWithText("اقرأ المزيد").fetchSemanticsNodes().isEmpty(),
        )
        org.junit.Assert.assertTrue(
            "the section heading is still there",
            composeRule.onAllNodesWithText("الفكرة الأساسية").fetchSemanticsNodes().isNotEmpty(),
        )
        composeRule.onRoot().captureRoboImage("build/screenshots/03b_book_summary_light.png")
        dark = true
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/03b_book_summary_dark.png")
    }

    @Test
    fun booksExpanded() {
        books.forEach { b -> println("LIB ${b.id}: words=${b.words} minutes=${b.readingMinutes} sections=${b.sections.size}") }
        listOf("cant-hurt-me", "atomic-habits", "deep-work", "mindset", "rich-dad", "subtle-art", "power-of-now").forEach { id ->
            val b = books.first { it.id == id }
            println("EXPANDED ${b.id}: words=${b.words} minutes=${b.readingMinutes} sections=${b.sections.size}")
            org.junit.Assert.assertTrue("${b.id} under 1000 words: ${b.words}", b.words >= 1000)
            org.junit.Assert.assertTrue("${b.id} over 2000 words: ${b.words}", b.words <= 2000)
        }
        shot("03d_book_atomic") {
            BookScreen(
                book = books.first { it.id == "atomic-habits" }, saved = false, fontScale = 1f,
                onBack = {}, onToggleSave = {}, onPlay = {}, onProgress = {},
                allBooks = books, onOpenBook = {}, downloaded = false,
            )
        }
    }

    @Test
    fun readerHighlighted() = shot("07b_reader_highlight") {
        ReaderScreen(
            book = books.first(),
            fontScale = 1f,
            onBack = {},
            onListen = {},
            highlights = listOf(
                Highlight(section = 0, paragraph = 0, color = "yellow", note = "أهم فكرة في الكتاب كله"),
                Highlight(section = 0, paragraph = 1, color = "green"),
            ),
        )
    }

    /** The real «فاتتني صلاة» book as it stands in the library, all 15 chapters. */
    private fun salahBook(): com.soliman.ktoob.data.Book {
        val raw = javaClass.classLoader!!.getResource("salah.json")!!.readText()
        val o = org.json.JSONObject(raw)
        val secs = o.getJSONArray("sections").let { a ->
            (0 until a.length()).map { i ->
                val s = a.getJSONObject(i)
                com.soliman.ktoob.data.SummarySection(
                    s.getString("heading"),
                    s.getString("text").split("\n\n").map { it.trim() }.filter { it.isNotEmpty() },
                )
            }
        }
        return books.first { it.id == "cant-hurt-me" }.copy(
            id = "b0df2xli",
            title = o.getString("title"),
            originalTitle = "",
            author = o.getString("author"),
            tagline = o.getString("tagline"),
            sections = secs,
            audioUrls = secs.mapIndexed { i, _ -> "https://res.cloudinary.com/tlkr9ng3/video/upload/ktoob/audio/ch${i + 1}.mp3" },
            audioTitles = secs.map { it.heading },
            audioDurationsMs = o.getJSONArray("sections").let { a ->
                (0 until a.length()).map { i -> a.getJSONObject(i).optLong("audioMs") }
            },
        )
    }

    @Test
    fun salahBookPage() = shot("26_salah_book") {
        BookScreen(
            book = salahBook(), saved = false, fontScale = 1f, onBack = {}, onToggleSave = {},
            onPlay = {}, onProgress = {}, allBooks = books, onOpenBook = {}, downloaded = false,
        )
    }

    @Test
    fun salahReaderListsEveryChapter() {
        val book = salahBook()
        org.junit.Assert.assertEquals("15 chapters", 15, book.sections.size)
        org.junit.Assert.assertTrue(
            "first chapter heading",
            book.sections.first().heading.startsWith("الفصل الأول"),
        )
        org.junit.Assert.assertTrue(
            "last chapter heading",
            book.sections.last().heading.startsWith("الفصل الخامس عشر"),
        )
        shot("27_salah_reader") {
            ReaderScreen(book = book, fontScale = 1f, onBack = {}, onListen = {})
        }
    }

    @Test
    fun readerLargeText() = shot("07c_reader_large") {
        ReaderScreen(book = books.first(), fontScale = 1.3f, onBack = {}, onListen = {})
    }

    @Test
    fun readerSmallText() = shot("07d_reader_small") {
        ReaderScreen(book = books.first(), fontScale = 0.9f, onBack = {}, onListen = {})
    }

    @Test
    fun readerMarkedWord() = shot("07e_reader_word") {
        val para = books.first().sections[0].paragraphs[0]
        val at = para.indexOf("تحفيز").coerceAtLeast(0)
        ReaderScreen(
            book = books.first(),
            fontScale = 1f,
            onBack = {},
            onListen = {},
            highlights = listOf(
                Highlight(section = 0, paragraph = 0, color = "yellow", start = at, end = at + 5),
                Highlight(section = 0, paragraph = 1, color = "green"),
            ),
        )
    }

    @Test
    fun readerMarkedSentence() = shot("07f_reader_sentence") {
        val para = books.first().sections[0].paragraphs[0]
        val from = para.indexOf("الحكاية").coerceAtLeast(0)
        val to = para.indexOf("بتجميل").let { if (it > from) it else from + 40 }
        ReaderScreen(
            book = books.first(),
            fontScale = 1f,
            onBack = {},
            onListen = {},
            highlights = listOf(
                Highlight(section = 0, paragraph = 0, color = "blue", note = "الجملة اللي وقفت عندها", start = from, end = to),
            ),
        )
    }

    @Test
    fun readerSelecting() = shot("07g_reader_selecting") {
        ReaderScreen(
            book = books.first(),
            fontScale = 1f,
            onBack = {},
            onListen = {},
            previewSelection = 10..70,
        )
    }

    @Test
    fun readerGestureDragOpensSheet() {
        // Real pointer sequence: hold past the long-press timeout, drag across the
        // paragraph, lift. The state is captured AFTER the lift, which is the case
        // that failed on his phone.
        dark = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(book = books.first(), fontScale = 1f, onBack = {}, onListen = {})
                }
            }
        }
        composeRule.waitForIdle()
        val node = composeRule.onNodeWithTag("para-0-0")
        node.performTouchInput { down(centerLeft + Offset(60f, 0f)) }
        composeRule.mainClock.advanceTimeBy(900)
        node.performTouchInput { moveBy(Offset(180f, 0f)) }
        composeRule.mainClock.advanceTimeBy(80)
        node.performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07h_reader_after_lift.png")
        // The sheet must be open, and a colour choice must exist.
        composeRule.onNodeWithText("تظليل النص").assertExists()
    }

    @Test
    fun readerGesturePlainHold() {
        dark = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(book = books.first(), fontScale = 1f, onBack = {}, onListen = {})
                }
            }
        }
        composeRule.waitForIdle()
        val node2 = composeRule.onNodeWithTag("para-0-1")
        node2.performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(900)
        node2.performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07i_reader_hold_after_lift.png")
        composeRule.onNodeWithText("تظليل النص").assertExists()
    }

    @Test
    fun readerTapDoesNothing() {
        dark = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(book = books.first(), fontScale = 1f, onBack = {}, onListen = {})
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("para-0-0").performTouchInput {
            down(center)
            advanceEventTime(40)
            up()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("تظليل النص").assertDoesNotExist()
    }

    @Test
    fun readerSheetLight() {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(book = books.first(), fontScale = 1f, onBack = {}, onListen = {})
                }
            }
        }
        composeRule.waitForIdle()
        val node = composeRule.onNodeWithTag("para-0-0")
        node.performTouchInput { down(centerLeft + Offset(60f, 0f)) }
        composeRule.mainClock.advanceTimeBy(900)
        node.performTouchInput { moveBy(Offset(180f, 0f)) }
        composeRule.mainClock.advanceTimeBy(80)
        node.performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07j_sheet_light.png")
    }

    @Test
    fun readerSheetDark() {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = true) {
                    ReaderScreen(book = books.first(), fontScale = 1f, onBack = {}, onListen = {})
                }
            }
        }
        composeRule.waitForIdle()
        val node = composeRule.onNodeWithTag("para-0-1")
        node.performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(900)
        node.performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07k_sheet_dark.png")
    }

    @Test
    fun readerSavedAfterSheet() {
        val marks = androidx.compose.runtime.mutableStateListOf<Highlight>()
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(
                        book = books.first(),
                        fontScale = 1f,
                        onBack = {},
                        onListen = {},
                        highlights = marks,
                        onSaveHighlight = { section, paragraph, start, end, color, note ->
                            marks.add(Highlight(section, paragraph, color, note, start = start, end = end))
                        },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        val node = composeRule.onNodeWithTag("para-0-0")
        node.performTouchInput { down(centerLeft + Offset(60f, 0f)) }
        composeRule.mainClock.advanceTimeBy(900)
        node.performTouchInput { moveBy(Offset(180f, 0f)) }
        composeRule.mainClock.advanceTimeBy(80)
        node.performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNode(hasSetTextAction()).performTextInput("أهم فكرة في الفصل")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("حفظ").performClick()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07l_saved_after_sheet.png")
    }

    @Test
    fun readerEditExistingMark() {
        // A phrase in the middle of the paragraph, long enough to wrap onto the
        // next line, so the hit test is proven on a range, not a whole paragraph.
        val para = books.first().sections[0].paragraphs[1]
        val mid = para.length / 2
        val marks = androidx.compose.runtime.mutableStateListOf(
            Highlight(0, 1, "green", "فكرة أولى", start = mid - 25, end = mid + 25),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(
                        book = books.first(),
                        fontScale = 1f,
                        onBack = {},
                        onListen = {},
                        highlights = marks,
                        onRemoveHighlight = { section, paragraph, _, _ ->
                            marks.removeAll { it.section == section && it.paragraph == paragraph }
                        },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        val node = composeRule.onNodeWithTag("para-0-1")
        // A hold on the saved phrase itself, not the middle of the paragraph.
        node.performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(900)
        node.performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07m_edit_existing.png")
        composeRule.onNodeWithText("حذف التظليل").assertExists()
    }

    @Test
    fun readerEditExistingMarkDark() {
        // A phrase in the middle of the paragraph, long enough to wrap onto the
        // next line, so the hit test is proven on a range, not a whole paragraph.
        val para = books.first().sections[0].paragraphs[1]
        val mid = para.length / 2
        val marks = androidx.compose.runtime.mutableStateListOf(
            Highlight(0, 1, "green", "فكرة أولى", start = mid - 25, end = mid + 25),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = true) {
                    ReaderScreen(
                        book = books.first(),
                        fontScale = 1f,
                        onBack = {},
                        onListen = {},
                        highlights = marks,
                        onRemoveHighlight = { section, paragraph, _, _ ->
                            marks.removeAll { it.section == section && it.paragraph == paragraph }
                        },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        val node = composeRule.onNodeWithTag("para-0-1")
        // A hold on the saved phrase itself, not the middle of the paragraph.
        node.performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(900)
        node.performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07n_edit_existing_dark.png")
        composeRule.onNodeWithText("حذف التظليل").assertExists()
    }

    @Test
    fun readerDeleteExistingMarkClearsIt() {
        val para = books.first().sections[0].paragraphs[1]
        val mid = para.length / 2
        val marks = androidx.compose.runtime.mutableStateListOf(
            Highlight(0, 1, "green", "فكرة أولى", start = mid - 25, end = mid + 25),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = true) {
                    ReaderScreen(
                        book = books.first(),
                        fontScale = 1f,
                        onBack = {},
                        onListen = {},
                        highlights = marks,
                        onRemoveHighlight = { section, paragraph, _, _ ->
                            marks.removeAll { it.section == section && it.paragraph == paragraph }
                        },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        val node = composeRule.onNodeWithTag("para-0-1")
        node.performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(900)
        node.performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("حذف التظليل").performClick()
        composeRule.waitForIdle()
        assertEquals(0, marks.size)
        composeRule.onNodeWithText("حذف التظليل").assertDoesNotExist()
    }

    private val context: android.content.Context = ApplicationProvider.getApplicationContext()

    /** Three real marks saved in this book's own storage, in reading order. */
    private fun seedMarks(bookId: String): List<Highlight> {
        val store = AccountStore(context)
        listOf(
            Highlight(0, 0, "yellow", "الفكرة الأساسية", start = -1, end = -1),
            Highlight(0, 1, "green", null, start = -1, end = -1),
            Highlight(1, 0, "pink", "أهم نقطة عندي", start = -1, end = -1),
        ).forEach { store.saveHighlight(bookId, it) }
        return store.highlights(bookId)
    }

    /** Marks in two other books, in the same storage, which must never reach this list. */
    private fun otherBooksHaveMarks(): Int {
        val store = AccountStore(context)
        store.saveHighlight("other-a", Highlight(0, 0, "green", "فكرة من كتاب تاني", start = 10, end = 60))
        store.saveHighlight("other-b", Highlight(0, 0, "blue", "أهم فكرة", start = 0, end = 30))
        return store.highlights("other-a").size + store.highlights("other-b").size
    }

    @Test
    fun readerMarksList() {
        val book = books.first()
        val marks = seedMarks(book.id)
        assertEquals(3, marks.size)
        assertEquals(2, otherBooksHaveMarks())
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(
                        book = book, fontScale = 1f, onBack = {}, onListen = {},
                        highlights = marks,
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reader-root").performTouchInput {
            down(center)
            moveBy(Offset(80f, 0f))
            moveBy(Offset(80f, 0f))
            up()
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07o_marks_list.png")
        composeRule.onNodeWithTag("drawer-row-0").assertExists()
        composeRule.onNodeWithTag("drawer-row-2").assertExists()
        // Nothing from the other books, and no per-book headings any more.
        composeRule.onNodeWithTag("drawer-row-3").assertDoesNotExist()
        composeRule.onNodeWithText(books[1].title).assertDoesNotExist()
    }

    @Test
    fun readerMarksListDark() {
        val book = books.first()
        val marks = seedMarks(book.id)
        assertEquals(2, otherBooksHaveMarks())
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = true) {
                    ReaderScreen(
                        book = book, fontScale = 1f, onBack = {}, onListen = {},
                        highlights = marks,
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reader-root").performTouchInput {
            down(center)
            moveBy(Offset(80f, 0f))
            moveBy(Offset(80f, 0f))
            up()
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/07p_marks_list_dark.png")
    }

    @Test
    fun readerMarksEmpty() {
        // This book has no marks, while two other books do.
        assertEquals(2, otherBooksHaveMarks())
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(book = books.first(), fontScale = 1f, onBack = {}, onListen = {})
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reader-root").performTouchInput {
            down(center)
            moveBy(Offset(80f, 0f))
            moveBy(Offset(80f, 0f))
            up()
        }
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer").assertExists()
        composeRule.onRoot().captureRoboImage("build/screenshots/07q_marks_empty.png")
        composeRule.onNodeWithText("لا توجد تظليلات في هذا الكتاب بعد").assertExists()
        composeRule.onNodeWithText("اضغط مطولًا على أي فقرة لتظليلها.").assertExists()
    }


    /** One drag step with a frame behind it, so the panel really moves before the capture. */
    private fun dragStep(fromX: Float, step: Float, count: Int) {
        val root = composeRule.onNodeWithTag("reader-root")
        root.performTouchInput { down(Offset(fromX, centerY)) }
        composeRule.mainClock.advanceTimeByFrame()
        repeat(count) {
            root.performTouchInput { moveBy(Offset(step, 0f)) }
            composeRule.mainClock.advanceTimeByFrame()
        }
        composeRule.mainClock.advanceTimeBy(48)
    }

    @Test
    fun readerDrawerFollowsTheFinger() {
        val book = books.first()
        val marks = seedMarks(book.id)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(
                        book = book, fontScale = 1f, onBack = {}, onListen = {},
                        highlights = marks,
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(64)
        val root = composeRule.onNodeWithTag("reader-root")
        dragStep(fromX = 60f, step = 90f, count = 3)
        composeRule.onRoot().captureRoboImage("build/screenshots/09a_drawer_pull_early.png")
        repeat(3) {
            root.performTouchInput { moveBy(Offset(140f, 0f)) }
            composeRule.mainClock.advanceTimeByFrame()
        }
        composeRule.mainClock.advanceTimeBy(48)
        composeRule.onRoot().captureRoboImage("build/screenshots/09b_drawer_pull_far.png")
        // Let go past the threshold: it settles open on the same curve.
        root.performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(420)
        composeRule.onRoot().captureRoboImage("build/screenshots/09c_drawer_open.png")
        // Swiping the other way takes it back out.
        dragStep(fromX = 520f, step = -150f, count = 3)
        composeRule.onRoot().captureRoboImage("build/screenshots/09d_drawer_pulling_shut.png")
        root.performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(420)
        composeRule.onRoot().captureRoboImage("build/screenshots/09e_drawer_closed.png")
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun readerDrawerFollowsTheFingerDark() {
        val book = books.first()
        val marks = seedMarks(book.id)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = true) {
                    ReaderScreen(
                        book = book, fontScale = 1f, onBack = {}, onListen = {},
                        highlights = marks,
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(64)
        val root = composeRule.onNodeWithTag("reader-root")
        dragStep(fromX = 60f, step = 150f, count = 3)
        composeRule.onRoot().captureRoboImage("build/screenshots/09f_drawer_pull_dark.png")
        root.performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(420)
        dragStep(fromX = 520f, step = -160f, count = 3)
        composeRule.onRoot().captureRoboImage("build/screenshots/09g_drawer_pulling_shut_dark.png")
        root.performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(420)
        composeRule.onRoot().captureRoboImage("build/screenshots/09h_drawer_closed_dark.png")
        composeRule.mainClock.autoAdvance = true
    }

    /**
     * The drawer must be a continuous position, not a show/hide: one frame per 45px of
     * finger travel, then one frame every 40ms of the settle after letting go half-way.
     * The frames are measured column by column, so the panel edge can be plotted.
     */
    @Test
    fun readerDrawerPositionIsContinuous() {
        val book = books.first()
        val marks = seedMarks(book.id)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    ReaderScreen(
                        book = book, fontScale = 1f, onBack = {}, onListen = {},
                        highlights = marks,
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(64)
        val root = composeRule.onNodeWithTag("reader-root")
        composeRule.onRoot().captureRoboImage("build/screenshots/09i_track_base.png")
        root.performTouchInput { down(Offset(60f, centerY)) }
        composeRule.mainClock.advanceTimeByFrame()
        repeat(8) { i ->
            root.performTouchInput { moveBy(Offset(45f, 0f)) }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.onRoot().captureRoboImage("build/screenshots/09i_track_$i.png")
        }
        root.performTouchInput { up() }
        repeat(7) { i ->
            composeRule.onRoot().captureRoboImage("build/screenshots/09j_settle_$i.png")
            composeRule.mainClock.advanceTimeBy(40)
        }
        // Closing must be the same motion in reverse: the panel follows the finger back
        // and then animates shut, instead of vanishing on lift-off.
        root.performTouchInput { down(Offset(centerX + 300f, centerY)) }
        composeRule.mainClock.advanceTimeByFrame()
        repeat(8) { i ->
            root.performTouchInput { moveBy(Offset(-45f, 0f)) }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.onRoot().captureRoboImage("build/screenshots/09k_close_$i.png")
        }
        root.performTouchInput { up() }
        repeat(7) { i ->
            composeRule.onRoot().captureRoboImage("build/screenshots/09l_closesettle_$i.png")
            composeRule.mainClock.advanceTimeBy(40)
        }
        composeRule.mainClock.autoAdvance = true
    }

    private fun splashFrames(prefix: String, dark: Boolean) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = dark) {
                    Box(Modifier.fillMaxSize()) {
                        HomeScreen(
                            books = books,
                            continueBook = books.first(),
                            continueProgress = 0.42f,
                            selectedCategory = "الكل",
                            onCategory = {},
                            onOpenBook = {},
                            onPlay = {},
                            onSearch = {},
                        )
                        LaunchSplash(onDone = {}, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onRoot().captureRoboImage("build/screenshots/${prefix}_1.png")
        composeRule.mainClock.advanceTimeBy(280)
        composeRule.onRoot().captureRoboImage("build/screenshots/${prefix}_2.png")
        composeRule.mainClock.advanceTimeBy(280)
        composeRule.onRoot().captureRoboImage("build/screenshots/${prefix}_3.png")
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun launchSplashLight() = splashFrames("10a_splash_light", dark = false)

    @Test
    fun launchSplashDark() = splashFrames("10b_splash_dark", dark = true)

    private fun homePullFrames(prefix: String, dark: Boolean) {
        var refreshing by mutableStateOf(false)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = dark) {
                    HomeScreen(
                        books = books,
                        continueBook = books.first(),
                        continueProgress = 0.42f,
                        selectedCategory = "الكل",
                        onCategory = {},
                        onOpenBook = {},
                        onPlay = {},
                        onSearch = {},
                        refreshing = refreshing,
                        onRefresh = { refreshing = true },
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(64)
        composeRule.onRoot().performTouchInput {
            down(center)
            moveBy(Offset(0f, 55f))
            moveBy(Offset(0f, 55f))
            moveBy(Offset(0f, 55f))
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onRoot().captureRoboImage("build/screenshots/${prefix}_pull.png")
        composeRule.onRoot().performTouchInput {
            moveBy(Offset(0f, 110f))
            moveBy(Offset(0f, 110f))
            moveBy(Offset(0f, 110f))
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onRoot().captureRoboImage("build/screenshots/${prefix}_past.png")
        composeRule.onRoot().performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.onRoot().captureRoboImage("build/screenshots/${prefix}_spinner.png")
        refreshing = false
        composeRule.mainClock.advanceTimeBy(110)
        composeRule.onRoot().captureRoboImage("build/screenshots/${prefix}_springback.png")
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun homePullToRefreshLight() = homePullFrames("11a_pull_light", dark = false)

    @Test
    fun homePullToRefreshDark() = homePullFrames("11b_pull_dark", dark = true)

    @Test
    fun player() = shot("04_player") {
        PlayerScreen(
            book = books.first(), isPlaying = true, positionMs = 72_000, durationMs = 154_000, speed = 1.25f,
            onPlayPause = {}, onSeek = {}, onSpeed = {}, onSkip = {}, onClose = {}, onDownload = {},
        )
    }

    @Test
    fun miniPlayer() = shot("22_mini_player") {
        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomCenter) {
            MiniPlayerBar(
                title = "الفكرة الأساسية",
                subtitle = "ديفيد غوجينز",
                coverUrl = null,
                colorStart = 0xFF1D2B3A,
                colorEnd = 0xFF0E1620,
                isPlaying = true,
                progress = 0.42f,
                onPlayPause = {},
                onOpen = {},
            )
        }
    }

    @Test
    fun library() = shot("05_library", Route.Library) {
        LibraryScreen(
            books = books,
            savedIds = setOf("cant-hurt-me", "atomic-habits"),
            progress = mapOf("cant-hurt-me" to 0.42f, "deep-work" to 0.18f),
            onOpenBook = {},
        )
    }


    @Test
    fun accountSignedOut() = shot("08_account_out", Route.Account) {
        AccountScreen(
            account = null,
            syncing = false,
            message = null,
            lastSync = 0L,
            onSignIn = {},
            onSignOut = {},
            onProfile = {},
            onLibrary = {},
            onActivity = {},
            onSettings = {},
            onShare = {},
        )
    }

    @Test
    fun accountSignedIn() = shot("08b_account_in", Route.Account) {
        AccountScreen(
            account = Account(
                uid = "u1",
                email = "mohamed.solimann01@gmail.com",
                name = "محمد سليمان",
                picture = null,
            ),
            syncing = false,
            message = null,
            lastSync = System.currentTimeMillis() - 7 * 60_000L,
            onSignIn = {},
            onSignOut = {},
            onProfile = {},
            onLibrary = {},
            onActivity = {},
            onSettings = {},
            onShare = {},
        )
    }

    @Test
    fun profileSignedIn() = shot("08c_profile_in") {
        ProfileScreen(
            account = Account(
                uid = "u1",
                email = "mohamed.solimann01@gmail.com",
                name = "محمد سليمان",
                picture = null,
            ),
            inProgress = 2,
            saved = 3,
            finished = 1,
            syncing = false,
            message = null,
            lastSync = System.currentTimeMillis() - 7 * 60_000L,
            onSignIn = {},
            onSignOut = {},
            onBack = {},
        )
    }

    @Test
    fun profileSignedOut() = shot("08d_profile_out") {
        ProfileScreen(
            account = null,
            inProgress = 0,
            saved = 0,
            finished = 0,
            syncing = false,
            message = null,
            lastSync = 0L,
            onSignIn = {},
            onSignOut = {},
            onBack = {},
        )
    }

    @Test
    fun activities() = shot("08e_activity") {
        ActivitiesScreen(
            books = books,
            recent = listOf(
                "cant-hurt-me" to System.currentTimeMillis() - 3 * 60_000L,
                "atomic-habits" to System.currentTimeMillis() - 26 * 60 * 60_000L,
                "deep-work" to System.currentTimeMillis() - 4 * 24 * 60 * 60_000L,
            ),
            onOpenBook = {},
            onBack = {},
        )
    }

    @Test
    fun settingsWithAccount() = shot("06b_settings_account") {
        SettingsScreen(
            themeMode = "تلقائي",
            onThemeMode = {},
            fontScale = 1f,
            onFontScale = {},
            accountEmail = "mohamed.solimann01@gmail.com",
            accountName = "محمد سليمان",
            onOpenAccount = {},
            onBack = {},
        )
    }

    /** A podcast the dashboard would publish: one show with many episodes, one with a single episode. */
    private val demoPodcasts = listOf(
        com.soliman.ktoob.data.Podcast(
            id = "pod-1",
            title = "كلام في الكتب",
            description = "حلقة كل أسبوع عن كتاب، بصوت واحد وحكاية واحدة.",
            coverUrl = null,
            colorStart = 0xFF2C3E50,
            colorEnd = 0xFF8E9EAB,
            episodes = listOf(
                com.soliman.ktoob.data.Episode("ep-1", "الحلقة ١: العادات الذرية", "https://example.com/1.mp3", 1_800_000L),
                com.soliman.ktoob.data.Episode("ep-2", "الحلقة ٢: من صفر إلى واحد", "https://example.com/2.mp3", 2_400_000L),
                com.soliman.ktoob.data.Episode("ep-3", "الحلقة ٣: الأب الغني", "https://example.com/3.mp3", 1_500_000L),
            ),
        ),
        com.soliman.ktoob.data.Podcast(
            id = "pod-2",
            title = "حلقة واحدة عن التظليل",
            description = "حلقة قصيرة واحدة، تخلص في قعدة.",
            coverUrl = null,
            colorStart = 0xFF6D4C41,
            colorEnd = 0xFFD7A86E,
            episodes = listOf(
                com.soliman.ktoob.data.Episode("ep-9", "ازاي تقرا وتعلّم", "https://example.com/9.mp3", 900_000L),
            ),
        ),
    )

    @Test
    fun homeWithPodcastsAndCustomOrder() = shot("13_home_podcasts") {
        HomeScreen(
            books = books,
            continueBook = books.first(),
            continueProgress = 0.42f,
            selectedCategory = "الكل",
            onCategory = {},
            onOpenBook = {},
            onPlay = {},
            onSearch = {},
            podcasts = demoPodcasts,
            podcastSections = listOf(
                com.soliman.ktoob.data.PodcastSection(
                    id = "podcasts",
                    title = "بودكاست",
                    style = com.soliman.ktoob.data.PodcastCardStyle.POSTER,
                    podcasts = demoPodcasts,
                ),
            ),
            // The dashboard moved بودكاست up, just under the featured book.
            sections = listOf(
                com.soliman.ktoob.data.HomeSections.FEATURED,
                com.soliman.ktoob.data.HomeSections.PODCASTS,
                com.soliman.ktoob.data.HomeSections.CONTINUE,
                "category:تطوير ذات",
                com.soliman.ktoob.data.HomeSections.AUTHORS,
                com.soliman.ktoob.data.HomeSections.CATEGORIES,
            ),
        )
    }

    @Test
    fun podcastRowsInBothSizesOnOneScreen() = shot("13_podcast_rows") {
        HomeScreen(
            books = books,
            continueBook = null,
            continueProgress = 0f,
            selectedCategory = "الكل",
            onCategory = {},
            onOpenBook = {},
            onPlay = {},
            onSearch = {},
            podcasts = demoPodcasts,
            podcastSections = listOf(
                com.soliman.ktoob.data.PodcastSection(
                    id = "podcasts",
                    title = "بودكاست",
                    style = com.soliman.ktoob.data.PodcastCardStyle.POSTER,
                    podcasts = demoPodcasts,
                ),
                com.soliman.ktoob.data.PodcastSection(
                    id = "podcasts-2",
                    title = "حلقات قصيرة",
                    style = com.soliman.ktoob.data.PodcastCardStyle.COMPACT,
                    podcasts = demoPodcasts,
                ),
            ),
            sections = listOf(com.soliman.ktoob.data.HomeSections.PODCASTS),
        )
    }

    @Test
    fun homeWithTwoPodcastRowsInDifferentSizes() = shot("13_home_podcast_rows") {
        HomeScreen(
            books = books,
            continueBook = books.first(),
            continueProgress = 0.42f,
            selectedCategory = "الكل",
            onCategory = {},
            onOpenBook = {},
            onPlay = {},
            onSearch = {},
            podcasts = demoPodcasts,
            // One row of the big cards, then a row the dashboard set to the small size.
            podcastSections = listOf(
                com.soliman.ktoob.data.PodcastSection(
                    id = "podcasts",
                    title = "بودكاست",
                    style = com.soliman.ktoob.data.PodcastCardStyle.POSTER,
                    podcasts = listOf(demoPodcasts[0]),
                ),
                com.soliman.ktoob.data.PodcastSection(
                    id = "podcasts-2",
                    title = "حلقات قصيرة",
                    style = com.soliman.ktoob.data.PodcastCardStyle.COMPACT,
                    podcasts = listOf(demoPodcasts[1]),
                ),
            ),
            sections = listOf(
                com.soliman.ktoob.data.HomeSections.FEATURED,
                com.soliman.ktoob.data.HomeSections.PODCASTS,
                "category:تطوير ذات",
            ),
        )
    }

    @Test
    fun podcastWithManyEpisodes() = shot("13_podcast_episodes") {
        PodcastScreen(podcast = demoPodcasts[0], onPlay = {}, onBack = {})
    }

    @Test
    fun podcastWithOneEpisode() = shot("13_podcast_single") {
        PodcastScreen(podcast = demoPodcasts[1], onPlay = {}, onBack = {})
    }

    @Test
    fun homeOrderAndPodcastsAreParsedFromThePayload() {
        val raw = """
            {
              "books": [],
              "homeSections": ["podcasts", "category:عادات", "nonsense", "authors"],
              "podcasts": [
                {"id":"p1","title":"شو","description":"د","cover":null,
                 "episodes":[{"id":"e1","title":"حلقة","audio":"https://x/1.mp3","durationMs":60000}]},
                {"id":"p2","title":"بلا حلقات","episodes":[]}
              ]
            }
        """.trimIndent()
        val sections = com.soliman.ktoob.data.parseHomeSections(raw)
        org.junit.Assert.assertEquals(
            listOf("podcasts", "category:عادات", "authors"),
            sections,
        )
        val pods = com.soliman.ktoob.data.parsePodcasts(raw)
        org.junit.Assert.assertEquals("one show has a playable episode", 1, pods.size)
        org.junit.Assert.assertTrue("that show is a single-episode show", pods[0].singleEpisode)
        org.junit.Assert.assertEquals("p2 has no episode and is dropped", "p1", pods[0].id)
        org.junit.Assert.assertEquals(
            com.soliman.ktoob.data.HomeSections.DEFAULT_HOME_SECTIONS,
            com.soliman.ktoob.data.parseHomeSections("""{"books":[]}"""),
        )
    }

    @Test
    fun firstRunGuide() = shot("12_guide") {
        Box(Modifier.fillMaxSize()) {
            HomeScreen(
                books = books,
                continueBook = books.first(),
                continueProgress = 0.42f,
                selectedCategory = "الكل",
                onCategory = {},
                onOpenBook = {},
                onPlay = {},
                onSearch = {},
            )
            FirstRunGuide(onDismiss = {})
        }
    }

    @Test
    fun firstRunGuideButtonDismisses() {
        var dismissed = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    FirstRunGuide(onDismiss = { dismissed = true })
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guide-dismiss").performClick()
        org.junit.Assert.assertTrue("the button closes the guide", dismissed)
    }

    @Test
    fun guideSeenSurvivesARestart() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val first = com.soliman.ktoob.data.AccountStore(context)
        first.guideSeen = false
        org.junit.Assert.assertFalse("a fresh install has not seen it", first.guideSeen)
        first.guideSeen = true
        val second = com.soliman.ktoob.data.AccountStore(context)
        org.junit.Assert.assertTrue("a later launch still knows it was seen", second.guideSeen)
    }

    @Test
    fun settings() = shot("06_settings") {
        SettingsScreen(themeMode = "تلقائي", onThemeMode = {}, fontScale = 1f, onFontScale = {}, onBack = {})
    }

    @Test
    fun homeLive() {
        val raw = java.net.URL("https://ktoob.mohamed-solimann01.workers.dev/api/library")
            .openConnection().getInputStream().bufferedReader().use { it.readText() }
        val live = parseLibraryJson(raw)
        org.junit.Assert.assertTrue("live library parsed: ${live.size}", live.size >= 16)
        shot("09_home_live", Route.Home) {
            HomeScreen(
                books = live,
                continueBook = live.first(),
                continueProgress = 0.35f,
                selectedCategory = "الكل",
                onCategory = {},
                onOpenBook = {},
                onPlay = {},
                onSearch = {},
            )
        }
    }

    @Test
    fun portraitCoverOpensBook() {
        var opened: String? = null
        var played: String? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    HomeScreen(
                        books = books,
                        continueBook = books.first(),
                        continueProgress = 0.3f,
                        selectedCategory = "الكل",
                        onCategory = {},
                        onOpenBook = { opened = it },
                        onPlay = { played = it },
                        onSearch = {},
                    )
                }
            }
        }
        composeRule.onNodeWithTag("cover-cant-hurt-me", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals("cant-hurt-me", opened)
        org.junit.Assert.assertNull(played)
    }

    @Test
    fun pressedCardPaintsNothing() {
        var clicks = 0
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    Box(Modifier.fillMaxSize()) {
                        androidx.compose.foundation.layout.Column {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth().padding(40.dp).testTag("card"),
                                onClick = { clicks++ },
                            ) {
                                Text("بطاقة")
                            }
                        }
                    }
                }
            }
        }
        composeRule.onNodeWithTag("card").performTouchInput { down(center) }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/11_pressed_light.png")
        composeRule.onNodeWithTag("card").performTouchInput { up() }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(1, clicks)
    }

    @Test
    fun homePressed() {
        dark = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = false) {
                    Box(Modifier.fillMaxSize()) {
                        HomeScreen(
                            books = books,
                            continueBook = books.first(),
                            continueProgress = 0.35f,
                            selectedCategory = "الكل",
                            onCategory = {},
                            onOpenBook = {},
                            onPlay = {},
                            onSearch = {},
                        )
                        KtoobBottomBar(current = Route.Home, onSelect = {}, modifier = Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ملخص الأسبوع").performTouchInput { down(center) }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/12_home_pressed_featured_light.png")
        composeRule.onNodeWithText("ملخص الأسبوع").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onRoot().performTouchInput { down(androidx.compose.ui.geometry.Offset(359f, 1000f)) }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/12_home_pressed_continue_light.png")
        composeRule.onRoot().performTouchInput { up() }
    }

    @Test
    fun reader() = shot("07_reader") {
        ReaderScreen(book = books.first(), fontScale = 1f, onBack = {}, onListen = {})
    }

    @Test
    fun bookEnd() {
        dark = false
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KtoobTheme(darkTheme = dark) {
                    BookScreen(
                        book = books.first(), saved = true, fontScale = 1f, onBack = {}, onToggleSave = {},
                        onPlay = {}, onProgress = {}, allBooks = books, onOpenBook = {}, downloaded = false,
                        onRead = {},
                    )
                }
            }
        }
        composeRule.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(8)
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/03c_book_end_light.png")
        dark = true
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/03c_book_end_dark.png")
    }
}
