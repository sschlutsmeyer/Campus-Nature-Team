package com.example.campusexplorer.ui.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.text.format.Formatter
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.campusexplorer.data.AccountRepository
import com.example.campusexplorer.data.CameraRoll
import com.example.campusexplorer.data.LocalPhotoStore
import com.example.campusexplorer.ui.CampusRed
import com.example.campusexplorer.ui.Feature
import com.example.campusexplorer.ui.LeafGreen
import com.example.campusexplorer.ui.LightGreen
import com.example.campusexplorer.ui.LocalAppSettings
import com.example.campusexplorer.ui.LocalNavigator
import com.example.campusexplorer.ui.LocalSession
import com.example.campusexplorer.ui.NatureMuted
import com.example.campusexplorer.ui.NatureText
import com.example.campusexplorer.ui.OutlineGray
import com.example.campusexplorer.ui.PageBackground
import com.example.campusexplorer.ui.Turquoise
import com.example.campusexplorer.ui.account.UserAvatar
import com.example.campusexplorer.ui.emojiFor
import com.example.campusexplorer.ui.feed.BackArrowIcon
import com.example.campusexplorer.ui.feed.CloseIcon
import com.example.campusexplorer.ui.feed.PlusIcon
import com.example.campusexplorer.ui.isDarkTheme
import com.example.campusexplorer.ui.map.MapTileCache
import com.example.campusexplorer.ui.shortTitleFor
import com.example.campusexplorer.ui.theme.DarkNaturePalette
import com.example.campusexplorer.ui.theme.LightNaturePalette
import com.example.campusexplorer.ui.theme.NaturePalette
import com.example.campusexplorer.ui.titleFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import android.provider.Settings as AndroidSettings

// Label for this file's messages in Logcat.
private const val TAG = "SettingsScreen"

// The Settings square's screen. Every change is saved right away and shows up across the app at
// once (the bottom bar, for example, changes while you're still on this screen).
@Composable
fun SettingsScreen(
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = LocalAppSettings.current
    val change: ((AppSettings) -> AppSettings) -> Unit = SettingsStore::update
    var confirmingReset by remember { mutableStateOf(false) }

    Column(
        modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Text("Settings", color = NatureText, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Make Nature Network yours", color = Turquoise, fontSize = 14.sp)

        AccountCard()

        SettingsSection("🎨", "Appearance") {
            SettingLabel("Theme")
            ChoiceRow {
                ThemeMode.entries.forEach { mode ->
                    ChoiceCard(
                        selected = settings.theme == mode,
                        label = mode.label,
                        onClick = { change { it.copy(theme = mode) } },
                    ) { ThemePreview(mode) }
                }
            }
            SettingNote(
                when (settings.theme) {
                    ThemeMode.System -> "Follows your phone's dark mode setting."
                    ThemeMode.Light -> "Always light, even when your phone is in dark mode."
                    ThemeMode.Dark -> "Always dark. Easier on the eyes at night."
                }
            )
            SettingDivider()

            SettingLabel("Text size")
            ChoiceRow {
                TextSize.entries.forEach { size ->
                    ChoiceCard(
                        selected = settings.textSize == size,
                        label = size.label,
                        onClick = { change { it.copy(textSize = size) } },
                    ) {
                        // Shown at each option's real size, whatever the current setting is.
                        Text(
                            "Aa",
                            color = NatureText,
                            fontSize = (18f * size.scale / settings.textSize.scale).sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.height(32.dp),
                        )
                    }
                }
            }
            SettingNote("Applies on top of your phone's own font size.")

            // Material You colors need Android 12.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SettingDivider()
                SwitchSetting(
                    title = "Wallpaper colors",
                    description = "Color buttons, switches, and pop-ups to match your phone's wallpaper. " +
                        "Squares, frames, and headings keep the Nature Network colors.",
                    checked = settings.wallpaperColors,
                    onCheckedChange = { on -> change { it.copy(wallpaperColors = on) } },
                )
            }
        }

        SettingsSection("🏠", "Home screen") {
            SettingLabel("Layout")
            ChoiceRow {
                HomeLayout.entries.forEach { layout ->
                    ChoiceCard(
                        selected = settings.homeLayout == layout,
                        label = layout.label,
                        onClick = { change { it.copy(homeLayout = layout) } },
                    ) { LayoutPreview(layout, selected = settings.homeLayout == layout) }
                }
            }
            SettingNote(settings.homeLayout.description + ".")
            SettingDivider()

            SwitchSetting(
                title = "Nature Network banner",
                description = "The title at the top of the home screen",
                checked = settings.showBanner,
                onCheckedChange = { on -> change { it.copy(showBanner = on) } },
            )
            SwitchSetting(
                title = "Welcome message",
                description = "\"Welcome, …!\" under the banner",
                checked = settings.showWelcome,
                onCheckedChange = { on -> change { it.copy(showWelcome = on) } },
            )
            SwitchSetting(
                title = "Search bar",
                description = "Search for a feature by name, like \"photos\" or \"chat\"",
                checked = settings.showSearch,
                onCheckedChange = { on -> change { it.copy(showSearch = on) } },
            )
            SwitchSetting(
                title = "Notification badges",
                description = "Red numbers for unread chats and friend requests",
                checked = settings.showBadges,
                onCheckedChange = { on -> change { it.copy(showBadges = on) } },
            )
            SettingDivider()

            StartScreenSetting(
                current = settings.startScreen,
                options = settings.homeOrder.filter { it != Feature.Settings },
                onChange = { feature -> change { it.copy(startScreen = feature) } },
            )
            SettingDivider()

            SettingLabel("Squares")
            SettingNote("Change the order, or hide ones you don't use. Hidden features still show up when you search.")
            ArrangeHome(settings, change)
        }

        SettingsSection("📌", "Quick access") {
            SettingNote(
                "Pin up to $QUICK_ACCESS_MAX features to the bottom bar, next to the Home button, to open " +
                    "them from any screen. Tip: you can also long-press a square on the home screen."
            )
            QuickAccessEditor(settings, change)
            SettingDivider()
            SwitchSetting(
                title = "Show names",
                description = "Small labels under the bottom bar buttons",
                checked = settings.quickAccessLabels,
                onCheckedChange = { on -> change { it.copy(quickAccessLabels = on) } },
            )
        }

        SettingsSection("🗺️", "Map") {
            SwitchSetting(
                title = "Show everyone's pins",
                description = "Pins other people have posted to the feed. Same as the switch on the map.",
                checked = settings.mapShowAllPins,
                onCheckedChange = { on -> change { it.copy(mapShowAllPins = on) } },
            )
            SwitchSetting(
                title = "Show the list of pins",
                description = "The list under the map. You can also drag it up or down on the map.",
                checked = settings.mapPinListOpen,
                onCheckedChange = { on -> change { it.copy(mapPinListOpen = on) } },
            )
            SwitchSetting(
                title = "Dark map in dark mode",
                description = if (isDarkTheme) {
                    "Dims the map so it isn't so bright at night"
                } else {
                    "Dims the map so it isn't so bright at night (when dark mode is on)"
                },
                checked = settings.darkMap,
                onCheckedChange = { on -> change { it.copy(darkMap = on) } },
            )
        }

        SettingsSection("📷", "Camera and photos") {
            CameraRollSetting(settings.saveToCameraRoll) { on -> change { it.copy(saveToCameraRoll = on) } }
            SwitchSetting(
                title = "Keep a copy on this phone",
                description = "Your photos open faster and without internet. You can still change this for each photo.",
                checked = settings.keepLocalCopy,
                onCheckedChange = { on -> change { it.copy(keepLocalCopy = on) } },
            )
            SwitchSetting(
                title = "Keep the screen on",
                description = "While the map or camera is open, so your phone doesn't fall asleep mid-hike",
                checked = settings.keepScreenOn,
                onCheckedChange = { on -> change { it.copy(keepScreenOn = on) } },
            )
        }

        SettingsSection("📰", "Feed") {
            SwitchSetting(
                title = "People you follow first",
                description = "Their posts from the last day go at the top when the feed is sorted by Newest",
                checked = settings.followingFirst,
                onCheckedChange = { on -> change { it.copy(followingFirst = on) } },
            )
        }

        SettingsSection("📚", "Learn") {
            SwitchSetting(
                title = "Species of the Day",
                description = "A featured plant or animal at the top of Learn, new every day",
                checked = settings.showDailySpecies,
                onCheckedChange = { on -> change { it.copy(showDailySpecies = on) } },
            )
        }

        SettingsSection("🔒", "Permissions") {
            PermissionsSection(onMessage)
        }

        SettingsSection("💾", "Storage") {
            StorageSection(onMessage)
        }

        SettingsSection("ℹ️", "About") {
            AboutSection()
            SettingDivider()
            TextButton(
                onClick = { confirmingReset = true },
                colors = ButtonDefaults.textButtonColors(contentColor = CampusRed),
                modifier = Modifier.padding(horizontal = 4.dp),
            ) { Text("Reset all settings") }
        }

        Spacer(Modifier.height(16.dp))
    }

    if (confirmingReset) {
        AlertDialog(
            onDismissRequest = { confirmingReset = false },
            title = { Text("Reset all settings?") },
            text = {
                Text(
                    "The theme, home screen, bottom bar, and every other setting go back to how they " +
                        "came. Your photos, posts, and account aren't affected."
                )
            },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        confirmingReset = false
                        SettingsStore.resetAll()
                        onMessage("Settings reset")
                    },
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmingReset = false }) { Text("Cancel") }
            },
        )
    }
}

// Keeps the phone awake while the calling screen is showing, if "Keep the screen on" is turned on.
// Used by the map and the camera.
@Composable
fun KeepScreenOnIfEnabled() {
    val enabled = LocalAppSettings.current.keepScreenOn
    val view = LocalView.current
    DisposableEffect(view, enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

// Who you are, with a shortcut to your profile (or to logging in).
@Composable
private fun AccountCard() {
    val session = LocalSession.current
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    var confirmingLogOut by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)

    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .clip(shape)
            .background(LightGreen)
            .clickable(onClickLabel = if (session.hasAccount) "View your profile" else "Log in or sign up") {
                nav.open(Feature.Account)
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // A ring in the page color sets the picture apart from the green card.
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(PageBackground),
            contentAlignment = Alignment.Center,
        ) {
            if (session.hasAccount) {
                UserAvatar(session.uid, 46.dp, profile = session.profile)
            } else {
                Text("🔑", fontSize = 22.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                when {
                    session.profile != null -> session.profile.username
                    session.needsUsername -> "Finish signing up"
                    else -> "Exploring as a guest"
                },
                color = NatureText,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                when {
                    session.hasAccount -> "View your profile, friends, and followers"
                    session.needsUsername -> "Choose a username to finish your account"
                    else -> "Log in or sign up to post, comment, and chat"
                },
                color = NatureMuted,
                fontSize = 13.sp,
                lineHeight = 17.sp,
            )
        }
        Text("›", color = Turquoise, fontSize = 28.sp, modifier = Modifier.padding(start = 8.dp))
    }

    if (session.isLoggedIn) {
        TextButton(
            onClick = { confirmingLogOut = true },
            colors = ButtonDefaults.textButtonColors(contentColor = CampusRed),
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        ) { Text("Log out") }
    }

    if (confirmingLogOut) {
        AlertDialog(
            onDismissRequest = { confirmingLogOut = false },
            title = { Text("Log out?") },
            text = { Text("You'll be a guest until you log in again with your username and password.") },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        confirmingLogOut = false
                        scope.launch {
                            try {
                                AccountRepository.signOut()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.w(TAG, "Couldn't log out", e)
                            }
                        }
                    },
                ) { Text("Log out") }
            },
            dismissButton = {
                TextButton(onClick = { confirmingLogOut = false }) { Text("Cancel") }
            },
        )
    }
}

// A heading and a rounded green card holding a group of settings.
@Composable
private fun SettingsSection(emoji: String, title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(
        "$emoji  $title",
        color = LeafGreen,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .padding(start = 4.dp, top = 22.dp, bottom = 8.dp)
            .semantics { heading() },
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(LightGreen)
            .padding(vertical = 6.dp),
        content = content,
    )
}

@Composable
private fun SettingLabel(text: String) {
    Text(
        text,
        color = NatureText,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 2.dp),
    )
}

@Composable
private fun SettingNote(text: String) {
    Text(
        text,
        color = NatureMuted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
    )
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(
        color = PageBackground,
        thickness = 2.dp,
        modifier = Modifier.padding(vertical = 6.dp),
    )
}

// A setting that's on or off. Tapping anywhere on the row flips it.
@Composable
private fun SwitchSetting(
    title: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .alpha(if (enabled) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = NatureText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            if (description != null) {
                Text(description, color = NatureMuted, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.width(12.dp))

        // onCheckedChange is null because the whole row handles taps.
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

// Side-by-side cards to pick one option from, each with a little picture.
@Composable
private fun ChoiceRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectableGroup()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun RowScope.ChoiceCard(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    picture: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier
            .weight(1f)
            .clip(shape)
            .background(if (selected) PageBackground else Color.Transparent)
            .border(if (selected) 2.dp else 1.dp, if (selected) Turquoise else OutlineGray, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.height(56.dp), contentAlignment = Alignment.Center) { picture() }
        Text(
            label,
            color = if (selected) Turquoise else NatureText,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// A tiny home screen in light colors, dark colors, or (for System) half of each.
@Composable
private fun ThemePreview(mode: ThemeMode) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        Modifier
            .size(width = 40.dp, height = 54.dp)
            .clip(shape)
            .border(1.dp, OutlineGray, shape),
    ) {
        when (mode) {
            ThemeMode.Light -> MiniHomeScreen(LightNaturePalette)
            ThemeMode.Dark -> MiniHomeScreen(DarkNaturePalette)
            ThemeMode.System -> {
                MiniHomeScreen(LightNaturePalette)
                MiniHomeScreen(DarkNaturePalette, Modifier.clip(LowerRightHalf))
            }
        }
    }
}

// The bottom-right triangle of a box.
private val LowerRightHalf = GenericShape { size, _ ->
    moveTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
private fun MiniHomeScreen(palette: NaturePalette, modifier: Modifier = Modifier) {
    val small = RoundedCornerShape(2.dp)
    Column(
        modifier
            .fillMaxSize()
            .background(palette.cream)
            .padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(9.dp)
                .background(palette.page, small)
                .border(1.dp, palette.turquoise, small),
        )
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(2) {
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(palette.lightGreen, small)
                            .border(1.dp, palette.turquoise, small),
                    )
                }
            }
        }
    }
}

// A tiny drawing of each home screen layout.
@Composable
private fun LayoutPreview(layout: HomeLayout, selected: Boolean) {
    val line = if (selected) Turquoise else NatureMuted
    val fill = if (selected) LightGreen else Color.Transparent
    val small = RoundedCornerShape(3.dp)

    when (layout) {
        HomeLayout.Grid, HomeLayout.Compact -> {
            val columns = if (layout == HomeLayout.Grid) 2 else 3
            val gap = if (layout == HomeLayout.Grid) 4.dp else 3.dp
            Column(Modifier.size(44.dp), verticalArrangement = Arrangement.spacedBy(gap)) {
                repeat(columns) {
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        repeat(columns) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(fill, small)
                                    .border(1.5.dp, line, small),
                            )
                        }
                    }
                }
            }
        }

        HomeLayout.List -> Column(
            Modifier.size(44.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            repeat(3) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(11.dp)
                        .background(fill, small)
                        .border(1.5.dp, line, small)
                        .padding(2.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(6.dp).background(line, RoundedCornerShape(1.dp)))
                    Spacer(Modifier.width(3.dp))
                    Box(Modifier.weight(1f).height(2.dp).background(line.copy(alpha = 0.6f)))
                }
            }
        }
    }
}

// Which screen the app opens on.
@Composable
private fun StartScreenSetting(current: Feature?, options: List<Feature>, onChange: (Feature?) -> Unit) {
    val session = LocalSession.current
    var open by remember { mutableStateOf(false) }

    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = "Choose a start screen") { open = true }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Open the app on", color = NatureText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(
                    "Back still takes you to the home screen",
                    color = NatureMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                current?.let { "${it.emojiFor(session)} ${it.shortTitleFor(session)}" } ?: "🏠 Home",
                color = Turquoise,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(" ▾", color = Turquoise)
        }

        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text("Home screen", fontWeight = if (current == null) FontWeight.Bold else FontWeight.Normal) },
                leadingIcon = { Text("🏠") },
                onClick = {
                    onChange(null)
                    open = false
                },
            )
            options.forEach { feature ->
                DropdownMenuItem(
                    text = {
                        Text(
                            feature.titleFor(session),
                            fontWeight = if (current == feature) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    leadingIcon = { Text(feature.emojiFor(session)) },
                    onClick = {
                        onChange(feature)
                        open = false
                    },
                )
            }
        }
    }
}

// Every home square in order, with buttons to move it and to hide or show it.
@Composable
private fun ArrangeHome(settings: AppSettings, change: ((AppSettings) -> AppSettings) -> Unit) {
    val session = LocalSession.current

    settings.homeOrder.forEachIndexed { index, feature ->
        val hidden = feature in settings.hiddenFeatures
        val title = feature.titleFor(session)

        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(feature.emojiFor(session), fontSize = 20.sp, modifier = Modifier.alpha(if (hidden) 0.4f else 1f))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = if (hidden) NatureMuted else NatureText,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (hidden) Text("Hidden", color = NatureMuted, fontSize = 12.sp)
            }
            SmallIconButton(
                icon = ArrowUpIcon,
                description = "Move $title up",
                enabled = index > 0,
                onClick = { change { it.moveOnHome(feature, -1) } },
            )
            SmallIconButton(
                icon = ArrowDownIcon,
                description = "Move $title down",
                enabled = index < settings.homeOrder.lastIndex,
                onClick = { change { it.moveOnHome(feature, 1) } },
            )

            // Settings can't be hidden, so it can always be found again.
            if (feature == Feature.Settings) {
                Spacer(Modifier.width(48.dp))
            } else {
                SmallIconButton(
                    icon = if (hidden) HiddenIcon else ShownIcon,
                    description = if (hidden) "Show $title on the home screen" else "Hide $title from the home screen",
                    tint = if (hidden) NatureMuted else Turquoise,
                    onClick = { change { it.setHidden(feature, !hidden) } },
                )
            }
        }
    }

    val changed = settings.homeOrder != Feature.entries || settings.hiddenFeatures.isNotEmpty()
    TextButton(
        onClick = { change { it.resetHome() } },
        enabled = changed,
        modifier = Modifier.padding(horizontal = 4.dp),
    ) { Text("Reset order and show everything", color = if (changed) Turquoise else NatureMuted) }
}

// The features in the bottom bar (with buttons to move or remove them), then everything else.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickAccessEditor(settings: AppSettings, change: ((AppSettings) -> AppSettings) -> Unit) {
    val session = LocalSession.current

    SettingLabel("In your bottom bar (${settings.quickAccess.size} of $QUICK_ACCESS_MAX)")
    if (settings.quickAccess.isEmpty()) {
        SettingNote("Nothing yet. Add a feature below.")
    }
    settings.quickAccess.forEachIndexed { index, feature ->
        val title = feature.titleFor(session)
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(feature.emojiFor(session), fontSize = 20.sp)
            Spacer(Modifier.width(10.dp))
            Text(
                title,
                color = NatureText,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            // The bar runs left to right, so these move a button left or right in it.
            SmallIconButton(
                icon = BackArrowIcon,
                description = "Move $title left",
                enabled = index > 0,
                onClick = { change { it.moveQuickAccess(feature, -1) } },
            )
            SmallIconButton(
                icon = ForwardArrowIcon,
                description = "Move $title right",
                enabled = index < settings.quickAccess.lastIndex,
                onClick = { change { it.moveQuickAccess(feature, 1) } },
            )
            SmallIconButton(
                icon = CloseIcon,
                description = "Remove $title from the bottom bar",
                tint = CampusRed,
                onClick = { change { it.toggleQuickAccess(feature) } },
            )
        }
    }

    val others = settings.homeOrder.filter { it !in settings.quickAccess }
    if (others.isNotEmpty()) {
        SettingLabel("Add to the bottom bar")
        if (settings.quickAccessFull) {
            SettingNote("The bar is full. Remove one above to add another.")
        }
        FlowRow(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            others.forEach { feature ->
                val enabled = !settings.quickAccessFull
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(PageBackground)
                        .border(1.dp, if (enabled) Turquoise else OutlineGray, CircleShape)
                        .clickable(
                            enabled = enabled,
                            onClickLabel = "Add ${feature.titleFor(session)} to the bottom bar",
                        ) { change { it.toggleQuickAccess(feature) } }
                        .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp)
                        .alpha(if (enabled) 1f else 0.5f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(PlusIcon, contentDescription = null, tint = Turquoise, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(feature.emojiFor(session), fontSize = 15.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(feature.shortTitleFor(session), color = NatureText, fontSize = 14.sp)
                }
            }
        }
    }
}

// "Save new photos to the camera roll". Android 9 and older need permission to do that.
@Composable
private fun CameraRollSetting(checked: Boolean, onChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> onChange(granted) }

    SwitchSetting(
        title = "Save new photos to the camera roll",
        description = "Also puts them in your phone's Pictures/Nature Quest album. You can still change this for each photo.",
        checked = checked,
        onCheckedChange = { on ->
            if (on && CameraRoll.needsWritePermission(context)) {
                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                onChange(on)
            }
        },
    )
}

// Whether the app may use the camera and location, and a shortcut to change that.
@Composable
private fun PermissionsSection(onMessage: (String) -> Unit) {
    val context = LocalContext.current

    // Checked again whenever you come back to the app (say, from the phone's settings).
    var checks by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        checks++
        onPauseOrDispose { }
    }
    val camera = remember(checks) { context.isGranted(Manifest.permission.CAMERA) }
    val preciseLocation = remember(checks) { context.isGranted(Manifest.permission.ACCESS_FINE_LOCATION) }
    val roughLocation = remember(checks) { context.isGranted(Manifest.permission.ACCESS_COARSE_LOCATION) }

    InfoRow(
        title = "📷  Camera",
        value = if (camera) "Allowed" else "Not allowed",
        good = camera,
        note = "For taking nature photos",
    )
    InfoRow(
        title = "📍  Location",
        value = when {
            preciseLocation -> "Precise"
            roughLocation -> "Approximate"
            else -> "Not allowed"
        },
        good = preciseLocation || roughLocation,
        note = "For putting your photos on the map and \"My Location\"",
    )
    OutlinedButton(
        onClick = {
            val intent = Intent(
                AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Log.w(TAG, "No app settings screen", e)
                onMessage("Couldn't open your phone's settings")
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) { Text("Change in phone settings", color = Turquoise) }
}

// How much space the app's saved photos and map tiles take, with buttons to free it.
@Composable
private fun StorageSection(onMessage: (String) -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var photoUsage by remember { mutableStateOf<Pair<Int, Long>?>(null) }
    var mapUsage by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var confirmingPhotos by remember { mutableStateOf(false) }

    LaunchedEffect(refresh) {
        photoUsage = try {
            LocalPhotoStore.usage(context)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't measure saved photos", e)
            0 to 0L
        }
        mapUsage = try {
            MapTileCache.usage(context)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't measure map tiles", e)
            0L to 0L
        }
    }

    val photos = photoUsage
    StorageRow(
        title = "Photos saved on this phone",
        value = when {
            photos == null -> "Checking…"
            photos.first == 0 -> "None"
            else -> "${photos.first} ${if (photos.first == 1) "photo" else "photos"} · " +
                Formatter.formatShortFileSize(context, photos.second)
        },
        action = "Delete",
        enabled = !busy && (photos?.first ?: 0) > 0,
        onAction = { confirmingPhotos = true },
    )
    SettingNote("Your photos stay in your account and download again when you open them.")

    val tiles = mapUsage
    StorageRow(
        title = "Map tiles saved on this phone",
        value = when {
            tiles == null -> "Checking…"
            tiles.first == 0L -> "None"
            else -> "${tiles.first} ${if (tiles.first == 1L) "tile" else "tiles"} · " +
                Formatter.formatShortFileSize(context, tiles.second)
        },
        action = "Clear",
        enabled = !busy && (tiles?.first ?: 0L) > 0L,
        onAction = {
            busy = true
            scope.launch {
                try {
                    MapTileCache.clear(context)
                    onMessage("Map tiles cleared. They'll download again as you use the map.")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Couldn't clear map tiles", e)
                    onMessage("Couldn't clear the map tiles.")
                } finally {
                    busy = false
                    refresh++
                }
            }
        },
    )
    SettingNote("Helps if the map shows old or broken tiles.")

    if (confirmingPhotos) {
        AlertDialog(
            onDismissRequest = { confirmingPhotos = false },
            title = { Text("Delete saved copies?") },
            text = {
                Text(
                    "This frees up space on your phone. Your photos stay in your account, on the map, " +
                        "and in your posts, and download again when you open them."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmingPhotos = false
                        busy = true
                        scope.launch {
                            try {
                                LocalPhotoStore.deleteAll(context)
                                onMessage("Saved copies deleted")
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.w(TAG, "Couldn't delete saved photos", e)
                                onMessage("Couldn't delete the saved copies.")
                            } finally {
                                busy = false
                                refresh++
                            }
                        }
                    },
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmingPhotos = false }) { Text("Cancel") }
            },
        )
    }
}

// The app's version and where its data comes from.
@Composable
private fun AboutSection() {
    val context = LocalContext.current
    val version = remember {
        try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            "${info.versionName} (build ${PackageInfoCompat.getLongVersionCode(info)})"
        } catch (e: PackageManager.NameNotFoundException) {
            Log.w(TAG, "Couldn't read the app version", e)
            "Unknown"
        }
    }

    InfoRow(title = "Nature Network", value = version)
    SettingNote("Made by students at CSU Channel Islands for exploring nature on campus and beyond.")
    SettingNote(
        "Map data © OpenStreetMap contributors. Species data and photos from iNaturalist. " +
            "Species facts from Wikipedia."
    )
}

// A label with a value on the right, like "Camera  Allowed".
@Composable
private fun InfoRow(title: String, value: String, good: Boolean? = null, note: String? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = NatureText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            if (note != null) Text(note, color = NatureMuted, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            value,
            color = when (good) {
                true -> Turquoise
                false -> CampusRed
                null -> NatureMuted
            },
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

// Something taking up space, how much, and a button to free it.
@Composable
private fun StorageRow(title: String, value: String, action: String, enabled: Boolean, onAction: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 6.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = NatureText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(value, color = NatureMuted, fontSize = 13.sp)
        }
        TextButton(onClick = onAction, enabled = enabled) {
            Text(action, color = if (enabled) CampusRed else NatureMuted)
        }
    }
}

// A 48dp icon button (big enough to tap) with a smaller icon.
@Composable
private fun SmallIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tint: Color = Turquoise,
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (enabled) tint else NatureMuted.copy(alpha = 0.35f),
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun Context.isGranted(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

// Icons, drawn here so the app doesn't need an extra icon library.
// Paths are from Google's Material Icons (Apache License 2.0).
private fun icon(name: String, pathData: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .addPath(addPathNodes(pathData), fill = SolidColor(Color.Black))
        .build()

// Material "arrow_upward".
private val ArrowUpIcon = icon("ArrowUp", "M4 12l1.41 1.41L11 7.83V20h2V7.83l5.58 5.59L20 12l-8-8-8 8z")

// Material "arrow_downward".
private val ArrowDownIcon = icon("ArrowDown", "M20 12l-1.41-1.41L13 16.17V4h-2v12.17l-5.58-5.59L4 12l8 8 8-8z")

// Material "arrow_forward".
private val ForwardArrowIcon = icon("ForwardArrow", "M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z")

// Material "visibility".
private val ShownIcon = icon(
    "Shown",
    "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17" +
        "c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3" +
        "-1.34-3-3-3z",
)

// Material "visibility_off".
private val HiddenIcon = icon(
    "Hidden",
    "M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6" +
        "-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 " +
        "8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 " +
        "2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55" +
        "c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66" +
        "-1.34-3-3-3l-.17.01z",
)
