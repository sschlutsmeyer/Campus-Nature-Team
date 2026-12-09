package com.example.campusexplorer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.campusexplorer.data.CampusWeather
import com.example.campusexplorer.data.WeatherRepository
import com.example.campusexplorer.data.Session
import com.example.campusexplorer.ui.settings.HomeLayout
import com.example.campusexplorer.ui.settings.QUICK_ACCESS_MAX
import com.example.campusexplorer.ui.settings.SettingsStore

enum class Feature(
    val title: String,
    val emoji: String,
    val subtitle: String,
    val keywords: List<String> = emptyList(),

    // The name under its button in the bottom bar, where there is less room.
    val shortTitle: String = title,
) {
    Account(
        title = "Log In / Sign Up",
        emoji = "🔑",
        subtitle = "Your profile, friends, and followers",
        keywords = listOf(
            "login",
            "log in",
            "sign in",
            "sign up",
            "account",
            "profile",
            "view profile",
            "friends",
            "followers",
            "following",
            "username",
            "password",
            "log out",
            "sign out",
        ),
        shortTitle = "Log In",
    ),

    Map(
        title = "Map",
        emoji = "🗺️",
        subtitle = "Explore nature",
        keywords = listOf(
            "pins",
            "location",
            "campus",
        ),
    ),

    Camera(
        title = "Camera",
        emoji = "📷",
        subtitle = "Discover your next nature find",
        keywords = listOf(
            "photo",
            "picture",
            "cam",
        ),
    ),

    Feed(
        title = "Feed",
        emoji = "📰",
        subtitle = "See what others have found",
        keywords = listOf(
            "posts",
            "social",
        ),
    ),

    Friends(
        title = "Friends",
        emoji = "🌳",
        subtitle = "Find people and keep in touch",
        keywords = listOf(
            "friends",
            "people",
            "requests",
            "notes",
            "block",
        ),
    ),

    Messages(
        title = "Messages",
        emoji = "💬",
        subtitle = "Chat with your friends",
        keywords = listOf(
            "chat",
            "dm",
            "direct messages",
            "inbox",
            "friends",
            "text",
        ),
        shortTitle = "Chats",
    ),

    Gallery(
        title = "Gallery",
        emoji = "🖼️",
        subtitle = "Browse your nature photos",
        keywords = listOf(
            "photos",
            "pictures",
        ),
    ),

    Trivia(
        title = "Trivia",
        emoji = "🧠",
        subtitle = "Test your nature knowledge",
        keywords = listOf("quiz", "questions", "animals", "plants", "game"),
    ),

    Learn(
        title = "Learn",
        emoji = "📚",
        subtitle = "Discover plants and wildlife",
        keywords = listOf(
            "species",
            "plants",
            "animals",
            "wildlife",
            "learn",
        ),
    ),

    Events(
        title = "Events",
        emoji = "📅",
        subtitle = "Nature walks, cleanups, and workshops",
        keywords = listOf(
            "events",
            "calendar",
            "rsvp",
            "signup",
            "volunteer",
            "workshop",
            "nature walk",
            "cleanup",
            "campus",
        ),
    ),

    Settings(
        title = "Settings",
        emoji = "⚙️",
        subtitle = "Dark mode, home screen layout, and quick access",
        keywords = listOf(
            "settings",
            "preferences",
            "options",
            "dark mode",
            "light mode",
            "night",
            "theme",
            "layout",
            "home screen",
            "quick access",
            "bottom bar",
            "shortcuts",
            "text size",
            "font",
            "permissions",
            "storage",
            "about",
        ),
    ),

    Weather(
        title = "Weather",
        emoji = "\uD83C\uDF24\uFE0F",
        subtitle = "Live CSUCI conditions and wildlife spotting forecast",
        keywords = listOf(
            "weather",
            "forecast",
            "temperature",
            "wind",
            "rain",
            "sun",
            "spotting",
            "conditions",
            "trails",
        ),
    ),
}

// The name on a feature's square.
// The Log In square becomes your profile once you are logged in.
//
// twoLines puts "Log In /" and "Sign Up" on separate lines
// for the grid's squares.
internal fun Feature.titleFor(
    session: Session,
    twoLines: Boolean = false,
): String = when {
    this != Feature.Account -> title

    session.needsUsername -> "Finish Sign Up"

    session.isLoggedIn -> "View Profile"

    twoLines -> title.replace(
        oldValue = "/ ",
        newValue = "/\n",
    )

    else -> title
}

// The name under a feature's button in the bottom bar.
internal fun Feature.shortTitleFor(
    session: Session,
): String = when {
    this != Feature.Account -> shortTitle

    session.needsUsername -> "Sign Up"

    session.isLoggedIn -> "Profile"

    else -> shortTitle
}

internal fun Feature.emojiFor(
    session: Session,
): String {
    return if (
        this == Feature.Account &&
        session.isLoggedIn
    ) {
        "👤"
    } else {
        emoji
    }
}

// The number on a feature's square:
// unread chats on Messages and friend requests on Friends.
//
// Always returns 0 when badges are turned off in Settings.
@Composable
internal fun Feature.badgeCount(): Int {
    if (!LocalAppSettings.current.showBadges) {
        return 0
    }

    val social = LocalSocial.current
    val chats = LocalChats.current

    return when (this) {
        Feature.Messages -> {
            chats.count { chat ->
                chat.unread &&
                        chat.otherUid !in social.hidden
            }
        }

        Feature.Friends -> {
            social.incomingRequests.count { request ->
                request.from !in social.hidden
            }
        }

        else -> 0
    }
}

@Composable
fun HomeScreen(
    onFeatureSelected: (Feature) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable {
        mutableStateOf("")
    }

    var showWeatherDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val settings = LocalAppSettings.current
    val session = LocalSession.current

    // Turning the search bar off in Settings also clears the search.
    val search = if (settings.showSearch) {
        query.trim()
    } else {
        ""
    }

    // A search looks through every feature,
    // even ones hidden from the home screen.
    val features = (if (search.isEmpty()) {
        settings.homeFeatures
    } else {
        settings.homeOrder.filter { feature ->
            feature.titleFor(session).contains(
                other = search,
                ignoreCase = true,
            ) || feature.keywords.any { keyword ->
                keyword.contains(
                    other = search,
                    ignoreCase = true,
                )
            }
        }
    }).sortedBy { feature ->
        // New features may be appended after Settings in a previously saved order.
        // Keep Settings last while preserving every other feature's relative order.
        if (feature == Feature.Settings) 1 else 0
    }

    val open: (Feature) -> Unit = { feature ->
        focusManager.clearFocus()
        if (feature == Feature.Weather) {
            showWeatherDialog = true
        } else {
            onFeatureSelected(feature)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(
            modifier = Modifier.height(16.dp),
        )

        if (settings.showBanner) {
            NatureNetworkHeader()

            Spacer(
                modifier = Modifier.height(12.dp),
            )
        }

        if (settings.showWelcome) {
            Text(
                text = session.profile?.username?.let { username ->
                    "Welcome, $username!"
                } ?: "Welcome, Guest!",
                modifier = Modifier.fillMaxWidth(),
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = LeafGreen,
                textAlign = TextAlign.Center,
            )

            Spacer(
                modifier = Modifier.height(12.dp),
            )
        }

        if (settings.showSearch) {
            OutlinedTextField(
                value = query,
                onValueChange = { newQuery ->
                    query = newQuery
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Search features",
                    )
                },
                leadingIcon = {
                    Text(
                        text = "🔍",
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                query = ""
                            },
                        ) {
                            Text(
                                text = "Clear",
                                color = Turquoise,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search,
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                    },
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Turquoise,
                    unfocusedBorderColor = Turquoise.copy(
                        alpha = 0.5f,
                    ),
                    cursorColor = Turquoise,
                    focusedContainerColor = PageBackground,
                    unfocusedContainerColor = PageBackground,
                ),
            )

            Spacer(
                modifier = Modifier.height(16.dp),
            )
        }

        if (features.isEmpty()) {
            Text(
                text = "No features match \"$search\"",
                modifier = Modifier.padding(
                    top = 24.dp,
                ),
                color = CampusRed,
                textAlign = TextAlign.Center,
            )
        } else {
            val listModifier = Modifier
                .fillMaxWidth()
                .weight(1f)

            when (settings.homeLayout) {
                HomeLayout.Grid -> {
                    FeatureGrid(
                        features = features,
                        columns = 2,
                        compact = false,
                        onOpen = open,
                        modifier = listModifier,
                    )
                }

                HomeLayout.Compact -> {
                    FeatureGrid(
                        features = features,
                        columns = 3,
                        compact = true,
                        onOpen = open,
                        modifier = listModifier,
                    )
                }

                HomeLayout.List -> {
                    FeatureList(
                        features = features,
                        onOpen = open,
                        modifier = listModifier,
                    )
                }
            }
        }
    }

    if (showWeatherDialog) {
        CampusWeatherDialog(onDismiss = { showWeatherDialog = false })
    }
}

@Composable
private fun CampusWeatherDialog(onDismiss: () -> Unit) {
    var weather by remember { mutableStateOf<CampusWeather?>(null) }
    var failed by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableStateOf(0) }

    LaunchedEffect(refreshTrigger) {
        weather = null
        failed = false
        runCatching { WeatherRepository.fetchCampusWeather() }
            .onSuccess { weather = it }
            .onFailure { failed = true }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFFF3FAF7),
        title = {
            Text(
                text = "🌤️ CSUCI Campus Weather",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0E7C6B)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                when {
                    weather != null -> {
                        val data = weather!!
                        Text(
                            text = "${data.tempF}°F • ${data.condition}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2937)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Wind: ${data.windMph} mph",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4B5563)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Spotting Forecast",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0E7C6B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = data.spottingTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF374151)
                        )
                    }
                    failed -> {
                        Text(
                            text = "Couldn't load campus weather right now. Check your connection and try again.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B7280)
                        )
                    }
                    else -> {
                        Text(
                            text = "Loading live CSUCI weather...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { refreshTrigger++ }) {
                Text("Refresh", color = Color(0xFF0E7C6B))
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color(0xFF0E7C6B))
            }
        }
    )
}

// Squares, two per row or three per row in compact mode.
@Composable
private fun FeatureGrid(
    features: List<Feature>,
    columns: Int,
    compact: Boolean,
    onOpen: (Feature) -> Unit,
    modifier: Modifier = Modifier,
) {
    val session = LocalSession.current

    val spacing = if (compact) {
        10.dp
    } else {
        16.dp
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            spacing,
        ),
        verticalArrangement = Arrangement.spacedBy(
            spacing,
        ),
        contentPadding = PaddingValues(
            bottom = 16.dp,
        ),
    ) {
        items(
            items = features,
            key = { feature ->
                feature.name
            },
        ) { feature ->
            FeatureTile(
                feature = feature,
                title = feature.titleFor(
                    session = session,
                    twoLines = true,
                ),
                emoji = feature.emojiFor(session),
                badge = feature.badgeCount(),
                compact = compact,
                onClick = {
                    onOpen(feature)
                },
            )
        }
    }
}

// One row per feature, with its description.
@Composable
private fun FeatureList(
    features: List<Feature>,
    onOpen: (Feature) -> Unit,
    modifier: Modifier = Modifier,
) {
    val session = LocalSession.current

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(
            10.dp,
        ),
        contentPadding = PaddingValues(
            bottom = 16.dp,
        ),
    ) {
        items(
            items = features,
            key = { feature ->
                feature.name
            },
        ) { feature ->
            FeatureRow(
                feature = feature,
                title = feature.titleFor(session),
                emoji = feature.emojiFor(session),
                badge = feature.badgeCount(),
                onClick = {
                    onOpen(feature)
                },
            )
        }
    }
}

@Composable
private fun NatureNetworkHeader() {
    val outerShape = RoundedCornerShape(24.dp)
    val innerShape = RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(PageBackground)
            .border(
                width = 3.dp,
                color = Turquoise,
                shape = outerShape,
            )
            .padding(7.dp)
            .border(
                width = 2.dp,
                color = CampusRed,
                shape = innerShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        HeaderVines(
            modifier = Modifier.matchParentSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 38.dp,
                    vertical = 24.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Nature Network",
                modifier = Modifier.fillMaxWidth(),
                fontFamily = FontFamily.Serif,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Turquoise,
                textAlign = TextAlign.Center,
            )

            Spacer(
                modifier = Modifier.height(6.dp),
            )

            Text(
                text = "CSU Channel Islands",
                modifier = Modifier.fillMaxWidth(),
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = CampusRed,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun HeaderVines(
    modifier: Modifier = Modifier,
) {
    // Read the theme's colors here because the drawing code
    // inside Canvas is not composable.
    val stemColor = Turquoise
    val leafColor = LeafGreen
    val berryColor = CampusRed

    Canvas(
        modifier = modifier,
    ) {
        val inset = 19.dp.toPx()
        val top = 12.dp.toPx()
        val bottom = size.height - top
        val leafLength = 12.dp.toPx()
        val leafWidth = 5.dp.toPx()

        for (side in 0..1) {
            val direction = if (side == 0) {
                1f
            } else {
                -1f
            }

            val baseX = if (side == 0) {
                inset
            } else {
                size.width - inset
            }

            val stem = Path().apply {
                moveTo(
                    x = baseX,
                    y = bottom,
                )

                cubicTo(
                    x1 = baseX - direction * 8.dp.toPx(),
                    y1 = size.height * 0.65f,
                    x2 = baseX + direction * 8.dp.toPx(),
                    y2 = size.height * 0.35f,
                    x3 = baseX,
                    y3 = top,
                )
            }

            drawPath(
                path = stem,
                color = stemColor,
                style = Stroke(
                    width = 2.dp.toPx(),
                ),
            )

            for (index in 1..5) {
                val y = top +
                        (bottom - top) *
                        index /
                        6f

                val leafDirection = if (
                    index % 2 == 0
                ) {
                    direction
                } else {
                    -direction
                }

                val start = Offset(
                    x = baseX,
                    y = y,
                )

                val tip = Offset(
                    x = baseX +
                            leafDirection *
                            leafLength,
                    y = y - leafLength,
                )

                val leaf = Path().apply {
                    moveTo(
                        x = start.x,
                        y = start.y,
                    )

                    quadraticTo(
                        x1 = start.x +
                                leafDirection *
                                leafWidth,
                        y1 = tip.y,
                        x2 = tip.x,
                        y2 = tip.y,
                    )

                    quadraticTo(
                        x1 = tip.x,
                        y1 = start.y,
                        x2 = start.x,
                        y2 = start.y,
                    )

                    close()
                }

                drawPath(
                    path = leaf,
                    color = leafColor,
                )

                if (index % 2 == 0) {
                    drawCircle(
                        color = berryColor,
                        radius = 2.5.dp.toPx(),
                        center = Offset(
                            x = baseX -
                                    leafDirection *
                                    5.dp.toPx(),
                            y = y + 3.dp.toPx(),
                        ),
                    )
                }
            }
        }
    }
}

// A home square.
// Long-press it for more options.
@Composable
private fun FeatureTile(
    feature: Feature,
    title: String,
    emoji: String,
    badge: Int,
    compact: Boolean,
    onClick: () -> Unit,
) {
    var menuOpen by remember {
        mutableStateOf(false)
    }

    val tileShape = RoundedCornerShape(
        if (compact) {
            20.dp
        } else {
            24.dp
        },
    )

    Box {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(tileShape)
                .background(LightGreen)
                .border(
                    width = if (compact) {
                        2.dp
                    } else {
                        3.dp
                    },
                    color = Turquoise,
                    shape = tileShape,
                )
                .combinedClickable(
                    onLongClickLabel = "More options",
                    onLongClick = {
                        menuOpen = true
                    },
                    onClick = onClick,
                )
                .padding(
                    if (compact) {
                        8.dp
                    } else {
                        12.dp
                    },
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = emoji,
                fontSize = if (compact) {
                    32.sp
                } else {
                    44.sp
                },
            )

            Spacer(
                modifier = Modifier.height(
                    if (compact) {
                        4.dp
                    } else {
                        8.dp
                    },
                ),
            )

            Text(
                text = title,
                fontFamily = FontFamily.Serif,
                fontSize = if (compact) {
                    15.sp
                } else {
                    20.sp
                },
                lineHeight = if (compact) {
                    18.sp
                } else {
                    24.sp
                },
                fontWeight = FontWeight.Bold,
                color = Turquoise,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (badge > 0) {
            CountBadge(
                count = badge,
                small = compact,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(
                        if (compact) {
                            6.dp
                        } else {
                            10.dp
                        },
                    ),
            )
        }

        FeatureMenu(
            feature = feature,
            expanded = menuOpen,
            onDismiss = {
                menuOpen = false
            },
        )
    }
}

// A home screen row used by the List layout.
// Long-press it for more options.
@Composable
private fun FeatureRow(
    feature: Feature,
    title: String,
    emoji: String,
    badge: Int,
    onClick: () -> Unit,
) {
    var menuOpen by remember {
        mutableStateOf(false)
    }

    val rowShape = RoundedCornerShape(18.dp)

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(rowShape)
                .background(LightGreen)
                .border(
                    width = 2.dp,
                    color = Turquoise,
                    shape = rowShape,
                )
                .combinedClickable(
                    onLongClickLabel = "More options",
                    onLongClick = {
                        menuOpen = true
                    },
                    onClick = onClick,
                )
                .padding(
                    horizontal = 12.dp,
                    vertical = 10.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(
                        RoundedCornerShape(14.dp),
                    )
                    .background(PageBackground),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = emoji,
                    fontSize = 26.sp,
                )
            }

            Spacer(
                modifier = Modifier.width(14.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = title,
                    fontFamily = FontFamily.Serif,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Turquoise,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = feature.subtitle,
                    color = NatureMuted,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                )
            }

            if (badge > 0) {
                Spacer(
                    modifier = Modifier.width(8.dp),
                )

                CountBadge(
                    count = badge,
                    small = true,
                )
            }

            Text(
                text = "›",
                modifier = Modifier.padding(
                    start = 8.dp,
                ),
                color = Turquoise,
                fontSize = 28.sp,
            )
        }

        FeatureMenu(
            feature = feature,
            expanded = menuOpen,
            onDismiss = {
                menuOpen = false
            },
        )
    }
}

// What a long-press on a home square offers:
// pin it to the bottom bar, hide it, or open Settings.
@Composable
private fun FeatureMenu(
    feature: Feature,
    expanded: Boolean,
    onDismiss: () -> Unit,
) {
    val settings = LocalAppSettings.current
    val navigator = LocalNavigator.current

    val inBar = settings.inQuickAccess(feature)
    val hidden = feature in settings.hiddenFeatures

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        DropdownMenuItem(
            text = {
                Text(
                    text = when {
                        inBar -> {
                            "Remove from bottom bar"
                        }

                        settings.quickAccessFull -> {
                            "Bottom bar is full " +
                                    "($QUICK_ACCESS_MAX of " +
                                    "$QUICK_ACCESS_MAX)"
                        }

                        else -> {
                            "Add to bottom bar"
                        }
                    },
                )
            },
            leadingIcon = {
                Text(
                    text = if (inBar) {
                        "✖️"
                    } else {
                        "📌"
                    },
                )
            },
            enabled = inBar ||
                    !settings.quickAccessFull,
            onClick = {
                SettingsStore.update { currentSettings ->
                    currentSettings.toggleQuickAccess(
                        feature,
                    )
                }

                onDismiss()
            },
        )

        // Settings stays on the home screen
        // so it cannot get lost.
        if (feature != Feature.Settings) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = if (hidden) {
                            "Show on home screen"
                        } else {
                            "Hide from home screen"
                        },
                    )
                },
                leadingIcon = {
                    Text(
                        text = if (hidden) {
                            "👁️"
                        } else {
                            "🙈"
                        },
                    )
                },
                onClick = {
                    SettingsStore.update { currentSettings ->
                        currentSettings.setHidden(
                            feature = feature,
                            hidden = !hidden,
                        )
                    }

                    onDismiss()
                },
            )
        }

        DropdownMenuItem(
            text = {
                Text(
                    text = "Customize home screen",
                )
            },
            leadingIcon = {
                Text(
                    text = Feature.Settings.emoji,
                )
            },
            onClick = {
                onDismiss()
                navigator.open(Feature.Settings)
            },
        )
    }
}

// A red bubble with a number,
// such as the number of unread messages.
@Composable
internal fun CountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    small: Boolean = false,
) {
    Box(
        modifier = modifier
            .defaultMinSize(
                minWidth = if (small) {
                    20.dp
                } else {
                    28.dp
                },
                minHeight = if (small) {
                    20.dp
                } else {
                    28.dp
                },
            )
            .clip(CircleShape)
            .background(CampusRed)
            .padding(
                horizontal = if (small) {
                    5.dp
                } else {
                    7.dp
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (count > 99) {
                "99+"
            } else {
                count.toString()
            },
            color = OnCampusRed,
            fontSize = if (small) {
                11.sp
            } else {
                14.sp
            },
            fontWeight = FontWeight.Bold,
        )
    }
}