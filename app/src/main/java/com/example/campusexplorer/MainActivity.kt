package com.example.campusexplorer

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.campusexplorer.data.AccountRepository
import com.example.campusexplorer.data.ChatRepository
import com.example.campusexplorer.data.ChatSummary
import com.example.campusexplorer.data.FeedPost
import com.example.campusexplorer.data.MySocial
import com.example.campusexplorer.data.NaturePhoto
import com.example.campusexplorer.data.SocialRepository
import com.example.campusexplorer.ui.Destination
import com.example.campusexplorer.ui.Feature
import com.example.campusexplorer.ui.LocalAppSettings
import com.example.campusexplorer.ui.LocalChats
import com.example.campusexplorer.ui.LocalNavigator
import com.example.campusexplorer.ui.LocalSession
import com.example.campusexplorer.ui.LocalSocial
import com.example.campusexplorer.ui.NatureQuestScreen
import com.example.campusexplorer.ui.account.AccountScreen
import com.example.campusexplorer.ui.account.ProfileScreen
import com.example.campusexplorer.ui.camera.CameraScreen
import com.example.campusexplorer.ui.events.EventsScreen
import com.example.campusexplorer.ui.feed.FeedScreen
import com.example.campusexplorer.ui.friends.FriendScreen
import com.example.campusexplorer.ui.gallery.GalleryScreen
import com.example.campusexplorer.ui.trivia.TriviaScreen
import com.example.campusexplorer.ui.learn.LearnScreen
import com.example.campusexplorer.ui.map.MapScreen
import com.example.campusexplorer.ui.messages.ChatScreen
import com.example.campusexplorer.ui.messages.MessagesScreen
import com.example.campusexplorer.ui.settings.SettingsScreen
import com.example.campusexplorer.ui.settings.SettingsStore
import com.example.campusexplorer.ui.theme.CampusExplorerTheme
import com.example.campusexplorer.ui.theme.DarkNaturePalette
import com.example.campusexplorer.ui.theme.LightNaturePalette
import com.example.campusexplorer.ui.withAccount
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import android.graphics.Color as AndroidColor

private const val USE_NATURE_QUEST_UI = true

private enum class Tab(
    val label: String,
    @param:DrawableRes val icon: Int,
) {
    Map(
        label = "Map",
        icon = R.drawable.ic_map,
    ),

    Camera(
        label = "Camera",
        icon = R.drawable.ic_camera,
    ),
}

// The scrims Android draws behind three-button navigation.
// These are the same scrims enableEdgeToEdge uses.
private val LightNavigationScrim = AndroidColor.argb(
    0xe6,
    0xFF,
    0xFF,
    0xFF,
)

private val DarkNavigationScrim = AndroidColor.argb(
    0x80,
    0x1b,
    0x1b,
    0x1b,
)

class MainActivity : ComponentActivity() {

    // The text-size setting this screen was built with.
    private var appliedTextScale = 1f

    /*
     * Runs before anything is drawn.
     *
     * Loads the Settings screen's choices so the first screen
     * already has the correct theme. It also applies the text-size
     * setting to the entire window.
     */
    override fun attachBaseContext(
        newBase: Context,
    ) {
        SettingsStore.init(newBase)

        super.attachBaseContext(newBase)

        // Counted as applied even if it fails so a failure
        // cannot rebuild the screen forever.
        val scale = SettingsStore
            .settings
            .value
            .textSize
            .scale

        appliedTextScale = scale

        if (scale != 1f) {
            try {
                applyOverrideConfiguration(
                    Configuration().apply {
                        fontScale =
                            newBase.resources.configuration.fontScale *
                                    scale
                    },
                )
            } catch (exception: IllegalStateException) {
                Log.w(
                    "MainActivity",
                    "Couldn't apply the text size setting",
                    exception,
                )
            }
        }
    }

    override fun onCreate(
        savedInstanceState: Bundle?,
    ) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val settings by SettingsStore
                .settings
                .collectAsStateWithLifecycle()

            val darkTheme = settings.useDarkTheme(
                phoneIsDark = isSystemInDarkTheme(),
            )

            /*
             * A new text size takes effect by rebuilding the screen,
             * similar to changing the phone's own font size.
             *
             * The current screen and entered text are retained.
             */
            LaunchedEffect(settings.textSize) {
                if (
                    settings.textSize.scale !=
                    appliedTextScale
                ) {
                    recreate()
                }
            }

            /*
             * The app's theme can differ from the phone's theme.
             * Set the status bar, navigation bar, and window
             * background to match the selected app theme.
             */
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = AndroidColor.TRANSPARENT,
                        darkScrim = AndroidColor.TRANSPARENT,
                    ) {
                        darkTheme
                    },
                    navigationBarStyle = SystemBarStyle.auto(
                        lightScrim = LightNavigationScrim,
                        darkScrim = DarkNavigationScrim,
                    ) {
                        darkTheme
                    },
                )

                val background = if (darkTheme) {
                    DarkNaturePalette.cream
                } else {
                    LightNaturePalette.cream
                }

                window.setBackgroundDrawable(
                    background
                        .toArgb()
                        .toDrawable(),
                )

                onDispose {
                    // No cleanup is required.
                }
            }

            CampusExplorerTheme(
                darkTheme = darkTheme,
                dynamicColor = settings.wallpaperColors,
            ) {
                CompositionLocalProvider(
                    LocalAppSettings provides settings,
                ) {
                    CampusExplorerApp()
                }
            }
        }
    }
}

@Composable
fun CampusExplorerApp() {
    var tab by rememberSaveable {
        mutableStateOf(Tab.Map)
    }

    val snackbar = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbar.showSnackbar(message)
        }
    }

    /*
     * AccountRepository can send messages such as login,
     * signup, or profile errors. Display them in the app's
     * shared snackbar.
     */
    LaunchedEffect(Unit) {
        AccountRepository.notices.collect { notice ->
            snackbar.showSnackbar(notice)
        }
    }

    /*
     * The map's "All users' pins" switch and whether its pin
     * list is open are saved in Settings.
     */
    val settings = LocalAppSettings.current

    val showAllPins = settings.mapShowAllPins

    val setShowAllPins: (Boolean) -> Unit = { show ->
        SettingsStore.update { currentSettings ->
            currentSettings.copy(
                mapShowAllPins = show,
            )
        }
    }

    val mapPinListOpen = settings.mapPinListOpen

    val setMapPinListOpen: (Boolean) -> Unit = { open ->
        SettingsStore.update { currentSettings ->
            currentSettings.copy(
                mapPinListOpen = open,
            )
        }
    }

    /*
     * These values allow one feature to open another feature
     * with a specific post or photo selected.
     */
    var feedFocusPostId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var feedComposePhotoId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var mapFocusPhotoId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val session by AccountRepository
        .session
        .collectAsStateWithLifecycle()

    /*
     * Guests have a Firebase anonymous UID, but social
     * functionality is only loaded for users who have
     * completed account creation.
     */
    val accountUid = session.uid?.takeIf {
        session.hasAccount
    }

    val social by remember(accountUid) {
        if (accountUid == null) {
            flowOf(MySocial())
        } else {
            SocialRepository.observeMySocial(accountUid)
        }
    }.collectAsStateWithLifecycle(
        initialValue = MySocial(),
    )

    val chats by remember(accountUid) {
        if (accountUid == null) {
            flowOf(
                emptyList<ChatSummary>(),
            )
        } else {
            ChatRepository
                .observeChats(accountUid)
                .catch {
                    emit(
                        emptyList(),
                    )
                }
        }
    }.collectAsStateWithLifecycle(
        initialValue = emptyList<ChatSummary>(),
    )

    CompositionLocalProvider(
        LocalSession provides session,
        LocalSocial provides social,
        LocalChats provides chats,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbar,
                )
            },
            bottomBar = {
                /*
                 * This is the older two-tab interface.
                 * The Nature Quest interface supplies its own
                 * customizable navigation bar.
                 */
                if (!USE_NATURE_QUEST_UI) {
                    NavigationBar {
                        Tab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = {
                                    tab = item
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(
                                            id = item.icon,
                                        ),
                                        contentDescription = null,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                    )
                                },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            if (USE_NATURE_QUEST_UI) {
                NatureQuestScreen(
                    startFeature = settings.startScreen,
                ) { destination ->
                    val navigator = LocalNavigator.current

                    /*
                     * Open the feed and focus one particular post.
                     */
                    val viewPost: (String) -> Unit = { postId ->
                        feedFocusPostId = postId
                        navigator.open(Feature.Feed)
                    }

                    /*
                     * Open the feed editor with a photo selected.
                     * Posting requires a completed account.
                     */
                    val createPost: (NaturePhoto) -> Unit = { photo ->
                        navigator.withAccount(
                            session = session,
                            reason = "post to the feed",
                        ) {
                            feedComposePhotoId = photo.id
                            navigator.open(Feature.Feed)
                        }
                    }

                    /*
                     * Open the map and focus the photo connected
                     * to a feed post.
                     */
                    val viewOnMap: (FeedPost) -> Unit = { post ->
                        if (post.uid != session.uid) {
                            setShowAllPins(true)
                        }

                        mapFocusPhotoId = post.photoId
                        navigator.open(Feature.Map)
                    }

                    /*
                     * Profiles and chats are special destinations.
                     * All other destinations correspond to a Feature.
                     */
                    val feature = when (destination) {
                        is Destination.Profile -> {
                            ProfileScreen(
                                uid = destination.uid,
                                onMessage = showMessage,
                                onOpenPost = { post ->
                                    viewPost(post.id)
                                },
                                modifier = Modifier.fillMaxSize(),
                            )

                            return@NatureQuestScreen
                        }

                        is Destination.Chat -> {
                            ChatScreen(
                                otherUid = destination.uid,
                                onMessage = showMessage,
                                modifier = Modifier.fillMaxSize(),
                            )

                            return@NatureQuestScreen
                        }

                        is Destination.Screen -> {
                            destination.feature
                        }

                        Destination.Home -> {
                            return@NatureQuestScreen
                        }
                    }

                    /*
                     * Display the screen associated with the
                     * selected home-screen feature.
                     */
                    when (feature) {
                        Feature.Account -> {
                            AccountScreen(
                                onMessage = showMessage,
                                onOpenPost = { post ->
                                    viewPost(post.id)
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Feature.Friends -> {
                            FriendScreen(
                                onMessage = showMessage,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Feature.Messages -> {
                            MessagesScreen(
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Feature.Map -> {
                            MapScreen(
                                showAllPins = showAllPins,
                                onShowAllPinsChange =
                                    setShowAllPins,
                                pinListOpen = mapPinListOpen,
                                onPinListOpenChange =
                                    setMapPinListOpen,
                                onMessage = showMessage,
                                modifier = Modifier.fillMaxSize(),
                                onViewPost = viewPost,
                                onCreatePost = createPost,
                                focusPhotoId = mapFocusPhotoId,
                                onFocusHandled = {
                                    mapFocusPhotoId = null
                                },
                            )
                        }

                        Feature.Camera -> {
                            CameraScreen(
                                onMessage = showMessage,
                                modifier = Modifier.fillMaxSize(),
                                onPostToFeed =
                                    if (session.hasAccount) {
                                        { photoId ->
                                            feedComposePhotoId =
                                                photoId

                                            navigator.open(
                                                Feature.Feed,
                                            )
                                        }
                                    } else {
                                        null
                                    },
                            )
                        }

                        Feature.Gallery -> {
                            GalleryScreen(
                                onMessage = showMessage,
                                modifier = Modifier.fillMaxSize(),
                                onViewPost = viewPost,
                                onCreatePost = createPost,
                            )
                        }

                        Feature.Feed -> {
                            FeedScreen(
                                onMessage = showMessage,
                                modifier = Modifier.fillMaxSize(),
                                focusPostId = feedFocusPostId,
                                onFocusHandled = {
                                    feedFocusPostId = null
                                },
                                composePhotoId =
                                    feedComposePhotoId,
                                onComposeHandled = {
                                    feedComposePhotoId = null
                                },
                                onViewOnMap = viewOnMap,
                            )
                        }

                        Feature.Trivia -> {
                            TriviaScreen(modifier = Modifier.fillMaxSize())
                        }

                        Feature.Learn -> {
                            LearnScreen(
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Feature.Events -> {
                            EventsScreen(
                                onMessage = showMessage,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Feature.Settings -> {
                            SettingsScreen(
                                onMessage = showMessage,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Feature.Weather -> Unit
                    }
                }
            } else {
                /*
                 * Older interface retained for development.
                 * It is not displayed while
                 * USE_NATURE_QUEST_UI is true.
                 */
                val contentModifier = Modifier.padding(
                    innerPadding,
                )

                when (tab) {
                    Tab.Map -> {
                        MapScreen(
                            showAllPins = showAllPins,
                            onShowAllPinsChange =
                                setShowAllPins,
                            pinListOpen = mapPinListOpen,
                            onPinListOpenChange =
                                setMapPinListOpen,
                            onMessage = showMessage,
                            modifier = contentModifier,
                        )
                    }

                    Tab.Camera -> {
                        CameraScreen(
                            onMessage = showMessage,
                            modifier = contentModifier,
                        )
                    }
                }
            }
        }
    }
}