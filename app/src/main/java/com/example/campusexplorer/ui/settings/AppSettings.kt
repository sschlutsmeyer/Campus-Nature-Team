package com.example.campusexplorer.ui.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.campusexplorer.ui.Feature
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet

// Light or dark mode. System follows the phone's own dark mode setting.
enum class ThemeMode(val label: String) {
    System("System"),
    Light("Light"),
    Dark("Dark"),
}

// How the home screen's squares are laid out.
enum class HomeLayout(val label: String, val description: String) {
    Grid("Grid", "Two big squares per row"),
    Compact("Compact", "Three smaller squares per row"),
    List("List", "One row per feature, with a description"),
}

// Text size, on top of the phone's own font size setting.
enum class TextSize(val label: String, val scale: Float) {
    Small("Small", 0.9f),
    Default("Default", 1f),
    Large("Large", 1.15f),
    Largest("Largest", 1.3f),
}

// How many features fit in the bottom bar next to the Home button.
const val QUICK_ACCESS_MAX = 3

// Everything on the Settings screen. Changes are saved on the phone right away (see SettingsStore)
// and every screen updates at once.
data class AppSettings(

    // Appearance
    val theme: ThemeMode = ThemeMode.System,
    val wallpaperColors: Boolean = false,
    val textSize: TextSize = TextSize.Default,

    // Home screen. homeOrder always lists every feature; hidden ones are left off the home screen
    // (but still show up when you search for them).
    val homeLayout: HomeLayout = HomeLayout.Grid,
    val homeOrder: List<Feature> = Feature.entries,
    val hiddenFeatures: Set<Feature> = emptySet(),
    val showBanner: Boolean = true,
    val showWelcome: Boolean = true,
    val showSearch: Boolean = true,
    val showBadges: Boolean = true,

    // The screen the app opens on. Null = the home screen.
    val startScreen: Feature? = null,

    // Features in the bottom bar, to the right of the Home button.
    val quickAccess: List<Feature> = listOf(Feature.Map, Feature.Camera, Feature.Feed),
    val quickAccessLabels: Boolean = true,

    // Map. The first two are also the switch on the map and the pin list's open/closed state.
    val mapShowAllPins: Boolean = false,
    val mapPinListOpen: Boolean = true,
    val darkMap: Boolean = true,

    // Camera and photos. Defaults for the boxes on the photo review and import screens.
    val saveToCameraRoll: Boolean = false,
    val keepLocalCopy: Boolean = true,

    // Keeps the phone from going to sleep while the map or camera is open.
    val keepScreenOn: Boolean = false,

    // Feed: recent posts from people you follow go first.
    val followingFirst: Boolean = true,

    // Learn: the Species of the Day card.
    val showDailySpecies: Boolean = true,
) {
    // The home screen's squares, in order.
    val homeFeatures: List<Feature> get() = homeOrder.filter { it !in hiddenFeatures }

    // Whether the app should be dark, given whether the phone is in dark mode.
    fun useDarkTheme(phoneIsDark: Boolean): Boolean = when (theme) {
        ThemeMode.System -> phoneIsDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    fun inQuickAccess(feature: Feature) = feature in quickAccess

    val quickAccessFull: Boolean get() = quickAccess.size >= QUICK_ACCESS_MAX

    // Adds a feature to the bottom bar (if there's room), or removes it.
    fun toggleQuickAccess(feature: Feature): AppSettings = when {
        feature in quickAccess -> copy(quickAccess = quickAccess - feature)
        quickAccessFull -> this
        else -> copy(quickAccess = quickAccess + feature)
    }

    // Moves a feature left (-1) or right (+1) in the bottom bar.
    fun moveQuickAccess(feature: Feature, by: Int): AppSettings =
        copy(quickAccess = quickAccess.moved(feature, by))

    // Moves a home square earlier (-1) or later (+1).
    fun moveOnHome(feature: Feature, by: Int): AppSettings =
        copy(homeOrder = homeOrder.moved(feature, by))

    // Hides or shows a home square. Settings always stays, so it can't be lost.
    fun setHidden(feature: Feature, hidden: Boolean): AppSettings = when {
        feature == Feature.Settings -> this
        hidden -> copy(hiddenFeatures = hiddenFeatures + feature)
        else -> copy(hiddenFeatures = hiddenFeatures - feature)
    }

    // Puts the home screen back the way it came: every square, in the original order.
    fun resetHome(): AppSettings = copy(homeOrder = Feature.entries, hiddenFeatures = emptySet())

    // Fixes up lists after loading or changing them: every feature listed once (new features
    // added at the end), Settings never hidden, and no more than fits in the bottom bar.
    internal fun cleaned(): AppSettings = copy(
        homeOrder = (homeOrder.distinct() + Feature.entries).distinct(),
        hiddenFeatures = hiddenFeatures - Feature.Settings,
        quickAccess = quickAccess.distinct().take(QUICK_ACCESS_MAX),
    )
}

private fun <T> List<T>.moved(item: T, by: Int): List<T> {
    val from = indexOf(item)
    if (from < 0) return this
    val to = (from + by).coerceIn(0, lastIndex)
    if (to == from) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}

// Loads and saves AppSettings in the app's private storage (SharedPreferences). MainActivity calls
// init() before anything is drawn, so the first screen already has the right theme.
object SettingsStore {

    private const val PREFS = "app_settings"

    private var prefs: SharedPreferences? = null

    private val state = MutableStateFlow(AppSettings())

    // The current settings. Screens read them with LocalAppSettings.current.
    val settings: StateFlow<AppSettings> = state.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val app = context.applicationContext
        val saved = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = saved
        bringOverCameraRollChoice(app, saved)
        state.value = read(saved)
    }

    // Changes some settings and saves them. For example:
    // SettingsStore.update { it.copy(theme = ThemeMode.Dark) }
    fun update(change: (AppSettings) -> AppSettings) {
        val updated = state.updateAndGet { change(it).cleaned() }
        prefs?.edit { write(updated) }
    }

    // Puts every setting back to how it came.
    fun resetAll() {
        state.value = AppSettings()
        prefs?.edit { clear() }
    }

    // The camera used to remember "Save to camera roll" on its own. Move that choice over (once,
    // so "Reset all settings" isn't undone the next time the app starts).
    private fun bringOverCameraRollChoice(context: Context, saved: SharedPreferences) {
        val camera = context.getSharedPreferences("camera", Context.MODE_PRIVATE)
        if (!camera.contains(KEY_CAMERA_ROLL)) return
        if (!saved.contains(KEY_CAMERA_ROLL)) {
            saved.edit { putBoolean(KEY_CAMERA_ROLL, camera.getBoolean(KEY_CAMERA_ROLL, false)) }
        }
        camera.edit { remove(KEY_CAMERA_ROLL) }
    }

    private const val KEY_CAMERA_ROLL = "save_to_camera_roll"

    private fun read(p: SharedPreferences): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            theme = p.enum("theme", defaults.theme),
            wallpaperColors = p.getBoolean("wallpaper_colors", defaults.wallpaperColors),
            textSize = p.enum("text_size", defaults.textSize),
            homeLayout = p.enum("home_layout", defaults.homeLayout),
            homeOrder = p.features("home_order") ?: defaults.homeOrder,
            hiddenFeatures = p.features("hidden_features")?.toSet() ?: defaults.hiddenFeatures,
            showBanner = p.getBoolean("show_banner", defaults.showBanner),
            showWelcome = p.getBoolean("show_welcome", defaults.showWelcome),
            showSearch = p.getBoolean("show_search", defaults.showSearch),
            showBadges = p.getBoolean("show_badges", defaults.showBadges),
            startScreen = p.getString("start_screen", null)?.let(::featureNamed),
            quickAccess = p.features("quick_access") ?: defaults.quickAccess,
            quickAccessLabels = p.getBoolean("quick_access_labels", defaults.quickAccessLabels),
            mapShowAllPins = p.getBoolean("map_show_all_pins", defaults.mapShowAllPins),
            mapPinListOpen = p.getBoolean("map_pin_list_open", defaults.mapPinListOpen),
            darkMap = p.getBoolean("dark_map", defaults.darkMap),
            saveToCameraRoll = p.getBoolean(KEY_CAMERA_ROLL, defaults.saveToCameraRoll),
            keepLocalCopy = p.getBoolean("keep_local_copy", defaults.keepLocalCopy),
            keepScreenOn = p.getBoolean("keep_screen_on", defaults.keepScreenOn),
            followingFirst = p.getBoolean("following_first", defaults.followingFirst),
            showDailySpecies = p.getBoolean("show_daily_species", defaults.showDailySpecies),
        ).cleaned()
    }

    private fun SharedPreferences.Editor.write(s: AppSettings) {
        putString("theme", s.theme.name)
        putBoolean("wallpaper_colors", s.wallpaperColors)
        putString("text_size", s.textSize.name)
        putString("home_layout", s.homeLayout.name)
        putString("home_order", s.homeOrder.joinToString(",") { it.name })
        putString("hidden_features", s.hiddenFeatures.joinToString(",") { it.name })
        putBoolean("show_banner", s.showBanner)
        putBoolean("show_welcome", s.showWelcome)
        putBoolean("show_search", s.showSearch)
        putBoolean("show_badges", s.showBadges)
        putString("start_screen", s.startScreen?.name.orEmpty())
        putString("quick_access", s.quickAccess.joinToString(",") { it.name })
        putBoolean("quick_access_labels", s.quickAccessLabels)
        putBoolean("map_show_all_pins", s.mapShowAllPins)
        putBoolean("map_pin_list_open", s.mapPinListOpen)
        putBoolean("dark_map", s.darkMap)
        putBoolean(KEY_CAMERA_ROLL, s.saveToCameraRoll)
        putBoolean("keep_local_copy", s.keepLocalCopy)
        putBoolean("keep_screen_on", s.keepScreenOn)
        putBoolean("following_first", s.followingFirst)
        putBoolean("show_daily_species", s.showDailySpecies)
    }

    private inline fun <reified E : Enum<E>> SharedPreferences.enum(key: String, default: E): E {
        val name = getString(key, null) ?: return default
        return enumValues<E>().firstOrNull { it.name == name } ?: default
    }

    // A saved list of features, or null if it was never saved. Unknown names are skipped.
    private fun SharedPreferences.features(key: String): List<Feature>? =
        getString(key, null)?.split(',')?.mapNotNull(::featureNamed)

    private fun featureNamed(name: String): Feature? = Feature.entries.firstOrNull { it.name == name }
}
