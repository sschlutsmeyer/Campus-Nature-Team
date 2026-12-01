package com.example.campusexplorer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusexplorer.ui.feed.PlusIcon
import com.example.campusexplorer.ui.settings.SettingsStore

// The app's colors (Turquoise, CampusRed, and so on) are in NatureColors.kt.

// Navigation icons require no additional icon dependencies.
private val BackIcon: ImageVector = ImageVector.Builder(
    name = "Back",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.2f
    ) {
        moveTo(15f, 5f)
        lineTo(8f, 12f)
        lineTo(15f, 19f)
    }
}.build()

private val ForwardIcon: ImageVector = ImageVector.Builder(
    name = "Forward",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.2f
    ) {
        moveTo(9f, 5f)
        lineTo(16f, 12f)
        lineTo(9f, 19f)
    }
}.build()

private val HomeIcon: ImageVector = ImageVector.Builder(
    name = "Home",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f
    ) {
        moveTo(3f, 11f)
        lineTo(12f, 3f)
        lineTo(21f, 11f)

        moveTo(5f, 9.5f)
        lineTo(5f, 21f)
        lineTo(19f, 21f)
        lineTo(19f, 9.5f)

        moveTo(10f, 21f)
        lineTo(10f, 15f)
        lineTo(14f, 15f)
        lineTo(14f, 21f)
    }
}.build()

private val HOME = Destination.Home.key()

// content draws every screen except Home. Screens open each other with LocalNavigator (for example,
// a map pin's "View post" button opens the Feed, and a post's author opens their profile).
@Composable
fun NatureQuestScreen(

    // The screen to open first (from Settings), with Home one step back. Null starts on Home.
    startFeature: Feature? = null,

    content: @Composable (destination: Destination) -> Unit = { destination ->
        if (destination is Destination.Screen) FeaturePlaceholder(destination.feature)
    }
) {
    // Replace the whole list when navigating so Compose observes changes.
    var history by rememberSaveable {
        mutableStateOf(listOfNotNull(HOME, startFeature?.name))
    }

    var position by rememberSaveable {
        mutableIntStateOf(history.lastIndex)
    }

    val current = history[position]
    val canGoBack = position > 0
    val canGoForward = position < history.lastIndex

    fun open(screen: String) {
        if (screen == history[position]) return

        // Remove forward history before opening a new screen.
        history = history.take(position + 1) + screen
        position = history.lastIndex
    }

    BackHandler(enabled = canGoBack) {
        position--
    }

    // What a guest was trying to do when asked to log in, while that question is showing.
    var accountPrompt by rememberSaveable { mutableStateOf<String?>(null) }

    val session = LocalSession.current
    val myUid by rememberUpdatedState(session.uid)
    val navigator = remember {
        AppNavigator(
            open = { open(it.name) },
            openUser = { uid ->
                if (uid == myUid) open(Feature.Account.name) else open(Destination.Profile(uid).key())
            },
            openChat = { uid -> open(Destination.Chat(uid).key()) },
            back = { if (position > 0) position-- },
            requireAccount = { reason -> accountPrompt = reason },
        )
    }

    // The app draws behind the keyboard (edge-to-edge), so text boxes near the bottom, like the
    // feed's comment box, would end up hidden. While the keyboard is up, hide the bottom bar and
    // keep the screen above the keyboard.
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    // The screen showing now, so its bottom bar button can be highlighted.
    val currentFeature = (destinationOf(current) as? Destination.Screen)?.feature

    // Everything inside, including the bottom bar's long-press menu, can open screens.
    CompositionLocalProvider(LocalNavigator provides navigator) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                if (!keyboardOpen) {
                    NavigationBar(
                        canGoBack = canGoBack,
                        canGoForward = canGoForward,
                        onBack = { position-- },
                        onForward = { position++ },
                        onHome = { open(HOME) },
                        currentFeature = currentFeature,
                        onOpen = { open(it.name) }
                    )
                }
            }
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()

            when (val destination = destinationOf(current)) {
                Destination.Home -> HomeScreen(
                    onFeatureSelected = { feature ->
                        open(feature.name)
                    },
                    modifier = contentModifier
                )

                else -> Column(
                    modifier = contentModifier
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Branding appears on Home; feature screens use their own titles.
                    NatureFrame(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {

                        // A new screen for each destination, so nothing carries over between
                        // two users' profiles or two chats.
                        key(current) {
                            content(destination)
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                }
            }
        }
    }

    accountPrompt?.let { reason ->
        AlertDialog(
            onDismissRequest = { accountPrompt = null },
            title = { Text(if (session.needsUsername) "Finish signing up" else "Log in to $reason") },
            text = {
                Text(
                    if (session.needsUsername) {
                        "Choose a username to finish setting up your account, then you can $reason."
                    } else {
                        "You're exploring as a guest. Log in or sign up to $reason. As a guest, you can " +
                            "still take photos, save pins, and see everyone's posts."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    accountPrompt = null
                    open(Feature.Account.name)
                }) { Text(if (session.needsUsername) "Choose a username" else "Log In / Sign Up") }
            },
            dismissButton = {
                TextButton(onClick = { accountPrompt = null }) { Text("Not now") }
            },
        )
    }
}

// The bottom bar, in two balanced halves split by a thin line: Back, Home, and Forward on the
// left for getting around, and your quick access features (picked in Settings, or by
// long-pressing a home square) on the right. Every button is the same size and each half spaces
// its buttons evenly.
@Composable
private fun NavigationBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,

    // The screen showing now. Its quick access button is highlighted.
    currentFeature: Feature?,
    onOpen: (Feature) -> Unit
) {
    val settings = LocalAppSettings.current
    val showLabels = settings.quickAccessLabels

    Surface(
        color = PageBackground,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = 8.dp,
                    vertical = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Getting around.
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BarButton(
                    label = "Back",
                    showLabel = showLabels,
                    enabled = canGoBack,
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = BackIcon,
                        contentDescription = null,
                        tint = Turquoise
                    )
                }

                // Home stands out with a filled turquoise pill.
                BarButton(
                    label = "Home",
                    showLabel = showLabels,
                    onClick = onHome,
                    pillColor = Turquoise,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = HomeIcon,
                        contentDescription = null,
                        tint = OnTurquoise,
                        modifier = Modifier.size(24.dp)
                    )
                }

                BarButton(
                    label = "Forward",
                    showLabel = showLabels,
                    enabled = canGoForward,
                    onClick = onForward,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = ForwardIcon,
                        contentDescription = null,
                        tint = Turquoise
                    )
                }
            }

            VerticalDivider(
                modifier = Modifier
                    .height(if (showLabels) 44.dp else 32.dp)
                    .padding(horizontal = 4.dp),
                thickness = 1.5.dp,
                color = OutlineGray
            )

            // Quick access.
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (settings.quickAccess.isEmpty()) {
                    val nav = LocalNavigator.current

                    // With nothing pinned yet, offer to pick some.
                    BarButton(
                        label = "Add",
                        showLabel = showLabels,
                        onClick = { nav.open(Feature.Settings) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = PlusIcon,
                            contentDescription = null,
                            tint = Turquoise
                        )
                    }
                } else {
                    settings.quickAccess.forEach { feature ->
                        key(feature) {
                            QuickAccessButton(
                                feature = feature,
                                selected = feature == currentFeature,
                                showLabel = showLabels,
                                onClick = { onOpen(feature) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// One button in the bottom bar: an icon in a pill, with a short name under it (unless names are
// turned off in Settings). All bar buttons share this, so both halves of the bar match.
@Composable
private fun BarButton(
    label: String,
    showLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,

    // Behind the icon: Home's is turquoise, and the open screen's quick access button is green.
    pillColor: Color = Color.Transparent,
    selected: Boolean = false,

    // A red number on the pill, like unread chats.
    badge: Int = 0,
    onLongClick: (() -> Unit)? = null,
    icon: @Composable () -> Unit
) {
    // The bar has little room, so its names stay the same size when the text size setting (or
    // the phone's font size) changes, instead of getting cut off.
    val density = LocalDensity.current
    val labelSize = with(density) { 11.dp.toSp() }
    val labelLineHeight = with(density) { 13.dp.toSp() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                enabled = enabled,
                onClickLabel = null,
                onLongClickLabel = if (onLongClick != null) "Bottom bar options" else null,
                onLongClick = onLongClick,
                onClick = onClick
            )
            .semantics {
                contentDescription = label
                this.selected = selected
            }
            .padding(vertical = 4.dp)
            .alpha(if (enabled) 1f else 0.3f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 32.dp)
                .background(pillColor, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.clearAndSetSemantics { }) {
                icon()
            }

            if (badge > 0) {
                CountBadge(
                    count = badge,
                    small = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp)
                )
            }
        }

        if (showLabel) {
            Text(
                text = label,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clearAndSetSemantics { },
                color = if (selected) Turquoise else NatureMuted,
                fontSize = labelSize,
                lineHeight = labelLineHeight,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// A feature's button in the bottom bar: its emoji and a short name, plus a badge for unread chats
// or friend requests. Long-press it to remove it or change the bar.
@Composable
private fun QuickAccessButton(
    feature: Feature,
    selected: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val session = LocalSession.current
    val nav = LocalNavigator.current
    var menuOpen by remember { mutableStateOf(false) }

    // Emoji are icons here, so they stay the same size when the text size changes.
    val emojiSize = with(LocalDensity.current) { 22.dp.toSp() }

    Box(modifier) {
        BarButton(
            label = feature.shortTitleFor(session),
            showLabel = showLabel,
            onClick = onClick,
            onLongClick = { menuOpen = true },
            pillColor = if (selected) LightGreen else Color.Transparent,
            selected = selected,
            badge = feature.badgeCount(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = feature.emojiFor(session),
                fontSize = emojiSize
            )
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            DropdownMenuItem(
                text = { Text("Remove from bottom bar") },
                leadingIcon = { Text("✖️") },
                onClick = {
                    menuOpen = false
                    SettingsStore.update { it.toggleQuickAccess(feature) }
                }
            )

            DropdownMenuItem(
                text = { Text("Customize bottom bar") },
                leadingIcon = { Text(Feature.Settings.emoji) },
                onClick = {
                    menuOpen = false
                    nav.open(Feature.Settings)
                }
            )
        }
    }
}

// Shown for features without an implemented screen.
@Composable
fun FeaturePlaceholder(feature: Feature) {
    ViewPlaceholder(
        title = "${feature.emoji} ${feature.title}",
        subtitle = "${feature.subtitle}\n\nComing soon!",
        background = LightGreen,
        foreground = NatureText
    )
}

@Composable
internal fun QuestHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(LightGreen)
            .border(
                width = 3.dp,
                color = Turquoise,
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .border(
                    width = 1.5.dp,
                    color = CampusRed,
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(
                    horizontal = 24.dp,
                    vertical = 18.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NATURE QUEST",
                fontFamily = FontFamily.Serif,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = Turquoise,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(2.dp)
                        .background(CampusRed)
                )

                Text(
                    text = "✦",
                    color = LeafGreen,
                    fontSize = 18.sp
                )

                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(2.dp)
                        .background(CampusRed)
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "CSU Channel Islands",
                fontFamily = FontFamily.Serif,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                color = CampusRed,
                textAlign = TextAlign.Center
            )
        }

        VineDecoration(
            modifier = Modifier.matchParentSize()
        )
    }
}

// Decorative frame around feature content.
@Composable
private fun NatureFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Cream)
            .border(
                width = 5.dp,
                color = Turquoise,
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(PageBackground)
        ) {
            content()

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(
                        width = 3.dp,
                        color = CampusRed,
                        shape = RoundedCornerShape(18.dp)
                    )
            )
        }

        VineDecoration(
            modifier = Modifier.matchParentSize()
        )
    }
}

@Composable
private fun VineDecoration(
    modifier: Modifier = Modifier
) {
    // Read the theme's color here: the drawing code below can't.
    val vineColor = LeafGreen

    Canvas(modifier = modifier) {
        val inset = 10.dp.toPx()
        val wave = 3.dp.toPx()
        val leafWidth = 7.dp.toPx()
        val leafHeight = 4.dp.toPx()
        val step = 36.dp.toPx()
        val top = 24.dp.toPx()
        val bottom = size.height - top

        if (bottom > top) {
            for (rightSide in listOf(false, true)) {
                val edgeX = if (rightSide) {
                    size.width - inset
                } else {
                    inset
                }

                val direction = if (rightSide) -1f else 1f

                val stem = Path().apply {
                    moveTo(edgeX, top)

                    var currentY = top

                    while (currentY < bottom) {
                        val nextY = (currentY + step)
                            .coerceAtMost(bottom)

                        quadraticTo(
                            edgeX + direction * wave,
                            (currentY + nextY) / 2f,
                            edgeX,
                            nextY
                        )

                        currentY = nextY
                    }
                }

                drawPath(
                    path = stem,
                    color = vineColor,
                    style = Stroke(
                        width = 2.dp.toPx()
                    )
                )

                var leafY = top + step / 2f
                var leafIndex = 0

                while (leafY < bottom) {
                    val leafX = if (leafIndex % 2 == 0) {
                        edgeX
                    } else {
                        edgeX - leafWidth
                    }

                    drawOval(
                        color = vineColor,
                        topLeft = Offset(leafX, leafY),
                        size = Size(
                            leafWidth,
                            leafHeight
                        )
                    )

                    leafY += step / 2f
                    leafIndex++
                }
            }
        }
    }
}

@Composable
private fun ViewPlaceholder(
    title: String,
    subtitle: String,
    background: Color,
    foreground: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            fontFamily = FontFamily.Serif,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = foreground,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = subtitle,
            fontSize = 14.sp,
            color = foreground,
            textAlign = TextAlign.Center
        )
    }
}