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
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.soliman.ktoob.data.SampleLibrary
import com.soliman.ktoob.data.parseLibraryJson
import com.soliman.ktoob.data.Account
import com.soliman.ktoob.ui.screens.AccountScreen
import com.soliman.ktoob.ui.screens.BookScreen
import com.soliman.ktoob.ui.screens.ExploreScreen
import com.soliman.ktoob.ui.screens.HomeScreen
import com.soliman.ktoob.ui.screens.LibraryScreen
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
    fun bookExpanded() {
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
        composeRule.onNodeWithText("اقرأ المزيد").performClick()
        composeRule.waitForIdle()
        org.junit.Assert.assertTrue(
            "expanded state",
            composeRule.onAllNodesWithText("أقل").fetchSemanticsNodes().isNotEmpty(),
        )
        composeRule.onRoot().captureRoboImage("build/screenshots/03b_book_expanded_light.png")
        dark = true
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/03b_book_expanded_dark.png")
    }

    @Test
    fun player() = shot("04_player") {
        PlayerScreen(
            book = books.first(), isPlaying = true, positionMs = 72_000, durationMs = 154_000, speed = 1.25f,
            onPlayPause = {}, onSeek = {}, onSpeed = {}, onSkip = {}, onClose = {}, onDownload = {},
        )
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
    fun accountSignedOut() = shot("08_account_out") {
        AccountScreen(
            account = null,
            syncing = false,
            message = null,
            lastSync = 0L,
            onSignIn = {},
            onSignOut = {},
            onPrivacy = {},
            onBack = {},
        )
    }

    @Test
    fun accountSignedIn() = shot("08b_account_in") {
        AccountScreen(
            account = Account(
                uid = "u1",
                email = "mohamed.solimann01@gmail.com",
                name = "محمد سليمان",
                picture = null,
            ),
            syncing = false,
            message = "تم تسجيل الدخول، وتقدمك بقى محفوظ على حسابك.",
            lastSync = System.currentTimeMillis() - 7 * 60_000L,
            onSignIn = {},
            onSignOut = {},
            onPrivacy = {},
            onBack = {},
        )
    }

    @Test
    fun settingsWithAccount() = shot("06b_settings_account", Route.Settings) {
        SettingsScreen(
            themeMode = "تلقائي",
            onThemeMode = {},
            fontScale = 1f,
            onFontScale = {},
            accountEmail = "mohamed.solimann01@gmail.com",
            accountName = "محمد سليمان",
            onOpenAccount = {},
        )
    }

    @Test
    fun settings() = shot("06_settings", Route.Settings) {
        SettingsScreen(themeMode = "تلقائي", onThemeMode = {}, fontScale = 1f, onFontScale = {})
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
