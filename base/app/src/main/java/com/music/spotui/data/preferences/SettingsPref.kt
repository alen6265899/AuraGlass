package com.music.spotui.data.preferences

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// Trimmed from Spotui: stream quality, YouTube and web-playback settings are gone (the Web
// Player engine streams Spotify's own audio). Crossfade is ours: a fade, not an overlap.

private const val PREF = "settings_prefs"
private const val KEY_LIBRARY_GRID = "library_grid_view"
private const val KEY_LYRIC_TRANSLATE_LANG = "lyric_translate_lang"
private const val KEY_LYRICS_EXTRA = "lyrics_extra_sources"
private const val KEY_CROSSFADE = "crossfade_seconds"

/** Extra lyrics sources (NetEase, Genius) when Spotify and LRCLIB have none. Off by default. */
fun isLyricsExtraSources(c: Context): Boolean = prefs(c).getBoolean(KEY_LYRICS_EXTRA, false)
fun setLyricsExtraSources(c: Context, v: Boolean) = prefs(c).edit().putBoolean(KEY_LYRICS_EXTRA, v).apply()
/** The extra sources were turned off by hand (never touched: Genius is still the last resort). */
fun isLyricsExtraSourcesOff(c: Context): Boolean = prefs(c).let { it.contains(KEY_LYRICS_EXTRA) && !it.getBoolean(KEY_LYRICS_EXTRA, false) }

/** Lyrics timed word by word first (karaoke); off: line by line, Spotify's first. */
fun isLyricsWordSync(c: Context): Boolean = prefs(c).getBoolean("lyrics_word_sync", true)
fun setLyricsWordSync(c: Context, v: Boolean) = prefs(c).edit().putBoolean("lyrics_word_sync", v).apply()

private fun prefs(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)

/**
 * "Show romanization" under the lyrics' lines (the song in Latin letters), offered when the lyrics
 * carry one. Off by default; read as state by both looks, so the menu and the lines agree.
 */
object LyricsRomanizationPref {
    private const val KEY = "lyrics_romanization"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/** The bottom bar: fading into the list (the default), or solid black. Read by the bar as state. */
object SolidNavBar {
    private const val KEY = "solid_nav_bar"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/** "When your music ends, keep playing similar songs" (on by default). Read by the player. */
object AutoplayPref {
    private const val KEY = "autoplay_similar"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Myspoti shuffle" (off by default): with shuffle on, a list plays every one of its songs once, in
 * an order Myspoti draws, before it starts over, instead of Spotify's shuffle (see
 * [com.music.spotui.di.AppShuffle]). Off: Spotify shuffles, as before.
 */
object AppShufflePref {
    private const val KEY = "myspoti_shuffle"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
        if (!value) com.music.spotui.di.AppShuffle.forget()
    }
}

/**
 * "Count extension plays on Spotify" (on by default): a song an extension streams is played by the
 * Web Player too, unheard, so Spotify counts it and Spotify Connect sees and controls it (see
 * [com.music.spotui.di.ConnectMirror]). Off: the extension's stream alone, as before.
 */
object ConnectMirrorPref {
    private const val KEY = "connect_mirror"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
        com.music.spotui.di.ConnectMirror.settingChanged()
    }
}

/**
 * "Sync downloaded songs with Spotify" (on by default): a downloaded song with a Spotify id, played
 * from its file while the phone is online, is played by the Web Player too, unheard, as an
 * extension's stream is (see [com.music.spotui.di.ConnectMirror]): Spotify counts it, Spotify Connect
 * sees and controls it. Off, or offline: the file plays alone, as before.
 */
object DownloadSyncPref {
    private const val KEY = "download_spotify_sync"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
        com.music.spotui.di.ConnectMirror.settingChanged()
    }
}

/**
 * The automatic update check at launch (on by default: the app behaved that way before this
 * option existed). Off means no check when the app starts — a check asked for in Settings still
 * works, it reads the same release list.
 */
object AutoUpdateCheckPref {
    private const val KEY = "auto_update_check"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/** Screen rotation: portrait (the default), automatic (follows the system), or landscape. */
object OrientationPref {
    private const val KEY = "screen_orientation"
    const val PORTRAIT = "portrait"
    const val AUTO = "auto"
    const val LANDSCAPE = "landscape"
    var mode by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getString(KEY, PORTRAIT) ?: PORTRAIT)
        private set

    fun set(c: Context, value: String) {
        mode = value
        prefs(c).edit().putString(KEY, value).apply()
    }

    /** The [android.content.pm.ActivityInfo] value for the chosen mode. */
    fun requested(): Int = when (mode) {
        AUTO -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        LANDSCAPE -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        else -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
}

/** Library layout: false = rows (default), true = Spotify-style 3-column grid. */
fun isLibraryGridView(c: Context): Boolean = prefs(c).getBoolean(KEY_LIBRARY_GRID, false)
fun setLibraryGridView(c: Context, v: Boolean) = prefs(c).edit().putBoolean(KEY_LIBRARY_GRID, v).apply()

/**
 * Crossfade length in seconds, 0 = off (the default: nothing changes unless asked for).
 *
 * It is a fade, not an overlap: the page plays one media element, so the next song cannot
 * start before this one ends. The song fades out over its last N seconds, the next one fades
 * in. The value is Compose state, so the settings row redraws when it changes.
 */
object CrossfadePref {
    const val MAX = 12
    var seconds by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getInt(KEY_CROSSFADE, 0).coerceIn(0, MAX),
    )
        private set

    /** Saves it and hands it to the player: the change applies to the song playing now. */
    fun set(c: Context, value: Int) {
        val v = value.coerceIn(0, MAX)
        seconds = v
        prefs(c).edit().putInt(KEY_CROSSFADE, v).apply()
        applyCrossfade(v)
    }
}

/**
 * How the local player's songs follow each other: one choice over [CrossfadePref] and AutoMix,
 * which never run together (AutoMix on, the crossfade's length is kept for later but unused).
 * Spotify songs, which AutoMix cannot mix (the app never has the Web Player's audio), then change
 * with a short fade of [SPOTIFY_FADE_SECONDS] rather than with that kept length (up to 12 s).
 */
object TransitionPref {
    enum class Mode { OFF, CROSSFADE, AUTOMIX }

    /** The Spotify songs' fade while AutoMix is on, seconds. */
    const val SPOTIFY_FADE_SECONDS = 3

    val mode: Mode get() = when {
        com.music.spotui.automix.AutoMix.on -> Mode.AUTOMIX
        CrossfadePref.seconds > 0 -> Mode.CROSSFADE
        else -> Mode.OFF
    }

    fun set(c: Context, mode: Mode) {
        val automix = mode == Mode.AUTOMIX
        if (automix != com.music.spotui.automix.AutoMix.on) {
            com.music.spotui.automix.AutoMix.set(automix)
            com.music.spotui.di.LocalPlayer.autoMixChanged(automix)
        }
        when (mode) {
            Mode.OFF -> CrossfadePref.set(c, 0)
            // Back to the crossfade: its last length, 6 s the first time.
            Mode.CROSSFADE -> if (CrossfadePref.seconds == 0) CrossfadePref.set(c, 6)
            Mode.AUTOMIX -> Unit
        }
    }
}

/**
 * "Music videos": the video button in the player, the lookup behind it and a clip that starts
 * by itself on the next song. On by default; off, the player is audio (and Canvas) only.
 */
object MusicVideoPref {
    private const val KEY = "music_video_enabled"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
        if (!value) com.music.spotui.video.MusicVideoController.setOn(false)
    }
}

/**
 * "Hide the DJ" on Home (off by default): Spotify's DJ, which comes in the home feed as a
 * playlist card, leaves the shelves. Read by both Home screens as state.
 */
object HideDjPref {
    private const val KEY = "hide_dj"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    /** Hidden here or by an extension's look (`home.dj`). */
    val hidden: Boolean get() = on || com.music.spotui.extensions.ExtensionLook.hides(app.myspoti.extensions.UiPart.HOME_DJ)

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

fun getCrossfadeSeconds(c: Context): Int =
    prefs(c).getInt(KEY_CROSSFADE, 0).coerceIn(0, CrossfadePref.MAX)

/** Gives the saved length to the player (at start, and at every change); 0 stops a fade at once. */
fun applyCrossfade(seconds: Int) {
    val runtime = app.myspoti.host.android.MyspotiRuntime
    if (!runtime.isStarted) return
    // AutoMix on: the crossfade length is only kept for later, the Spotify songs get a short fade.
    runtime.spotify.player.crossfadeSeconds = if (com.music.spotui.automix.AutoMix.on) TransitionPref.SPOTIFY_FADE_SECONDS else seconds
}

fun getLyricTranslateLang(c: Context): String =
    prefs(c).getString(KEY_LYRIC_TRANSLATE_LANG, "").orEmpty()

fun setLyricTranslateLang(c: Context, code: String) =
    prefs(c).edit().putString(KEY_LYRIC_TRANSLATE_LANG, code.trim()).apply()

enum class GlassTintPreset(val key: String, val label: String, val rgb: Long) {
    OBSIDIAN("obsidian", "Obsidian", 0xFF141824),
    MIDNIGHT("midnight", "Midnight", 0xFF10192E),
    OCEAN("ocean", "Ocean", 0xFF0A2436),
    AURORA("aurora", "Aurora", 0xFF1F1638),
    ROSE("rose", "Rose", 0xFF2E1224),
    EMERALD("emerald", "Emerald", 0xFF0D2822),
    CLEAR("clear", "Crystal", 0xFF262B36),
}

enum class GlassPreset(
    val key: String,
    val label: String,
    val blurScale: Float,
    val refractionScale: Float,
    val tintAlpha: Float,
    val saturation: Float,
    val rimAlpha: Float,
    val rimWidthDp: Float,
    val shadowAlpha: Float,
    val pressBulge: Float,
    val chromaticAberration: Boolean,
    val adaptiveLargeTint: Boolean,
    val tintPreset: GlassTintPreset,
) {
    LIQUID("liquid", "Liquid", 1.0f, 1.15f, 0.38f, 1.75f, 0.92f, 0.9f, 0.26f, 0.40f, true, true, GlassTintPreset.MIDNIGHT),
    CRYSTAL("crystal", "Crystal", 0.55f, 1.45f, 0.22f, 1.95f, 1.0f, 1.1f, 0.20f, 0.50f, true, true, GlassTintPreset.CLEAR),
    FROSTED("frosted", "Frosted", 1.75f, 0.65f, 0.52f, 1.45f, 0.72f, 0.75f, 0.24f, 0.25f, false, true, GlassTintPreset.OBSIDIAN),
    NEON("neon", "Aurora", 0.90f, 1.35f, 0.32f, 2.20f, 1.0f, 1.35f, 0.34f, 0.55f, true, false, GlassTintPreset.AURORA),
    SMOKED("smoked", "Smoked", 1.25f, 0.85f, 0.64f, 1.20f, 0.60f, 0.65f, 0.38f, 0.20f, false, true, GlassTintPreset.OBSIDIAN),
}

/**
 * Liquid Glass in the Immersive look (Settings > Display > Liquid Glass): full user control
 * over blur intensity, lens refraction, chromatic aberration, tint colour and opacity, vibrancy,
 * specular rim highlight, shadow, and press elasticity.
 */
object LiquidGlassPref {
    private const val KEY = "immersive_liquid_glass"
    private const val KEY_PRESET = "lg_preset"
    private const val KEY_BLUR = "lg_blur_scale"
    private const val KEY_REFRACTION = "lg_refraction_scale"
    private const val KEY_TINT_ALPHA = "lg_tint_alpha"
    private const val KEY_TINT_PRESET = "lg_tint_preset"
    private const val KEY_SATURATION = "lg_saturation"
    private const val KEY_RIM_ALPHA = "lg_rim_alpha"
    private const val KEY_RIM_WIDTH = "lg_rim_width"
    private const val KEY_SHADOW_ALPHA = "lg_shadow_alpha"
    private const val KEY_PRESS_BULGE = "lg_press_bulge"
    private const val KEY_CHROMATIC = "lg_chromatic"
    private const val KEY_ADAPTIVE_LARGE = "lg_adaptive_large"
    private const val KEY_BRIGHTNESS = "lg_brightness"

    private val p get() = prefs(com.music.spotui.di.Graph.app)

    var on by androidx.compose.runtime.mutableStateOf(p.getBoolean(KEY, true))
        private set
    var preset by androidx.compose.runtime.mutableStateOf(
        p.getString(KEY_PRESET, GlassPreset.LIQUID.key).orEmpty()
    )
        private set
    var blurScale by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_BLUR, 1.0f))
        private set
    var refractionScale by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_REFRACTION, 1.15f))
        private set
    var tintAlpha by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_TINT_ALPHA, 0.38f))
        private set
    var tintPreset by androidx.compose.runtime.mutableStateOf(
        GlassTintPreset.entries.firstOrNull { it.key == p.getString(KEY_TINT_PRESET, GlassTintPreset.MIDNIGHT.key) }
            ?: GlassTintPreset.MIDNIGHT
    )
        private set
    var saturation by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_SATURATION, 1.75f))
        private set
    var rimAlpha by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_RIM_ALPHA, 0.92f))
        private set
    var rimWidthDp by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_RIM_WIDTH, 0.9f))
        private set
    var shadowAlpha by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_SHADOW_ALPHA, 0.26f))
        private set
    var pressBulge by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_PRESS_BULGE, 0.40f))
        private set
    var chromaticAberration by androidx.compose.runtime.mutableStateOf(p.getBoolean(KEY_CHROMATIC, true))
        private set
    var adaptiveLargeTint by androidx.compose.runtime.mutableStateOf(p.getBoolean(KEY_ADAPTIVE_LARGE, true))
        private set
    var brightness by androidx.compose.runtime.mutableFloatStateOf(p.getFloat(KEY_BRIGHTNESS, -0.02f))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }

    fun applyPreset(c: Context, target: GlassPreset) {
        preset = target.key
        blurScale = target.blurScale
        refractionScale = target.refractionScale
        tintAlpha = target.tintAlpha
        saturation = target.saturation
        rimAlpha = target.rimAlpha
        rimWidthDp = target.rimWidthDp
        shadowAlpha = target.shadowAlpha
        pressBulge = target.pressBulge
        chromaticAberration = target.chromaticAberration
        adaptiveLargeTint = target.adaptiveLargeTint
        tintPreset = target.tintPreset
        prefs(c).edit()
            .putString(KEY_PRESET, target.key)
            .putFloat(KEY_BLUR, target.blurScale)
            .putFloat(KEY_REFRACTION, target.refractionScale)
            .putFloat(KEY_TINT_ALPHA, target.tintAlpha)
            .putFloat(KEY_SATURATION, target.saturation)
            .putFloat(KEY_RIM_ALPHA, target.rimAlpha)
            .putFloat(KEY_RIM_WIDTH, target.rimWidthDp)
            .putFloat(KEY_SHADOW_ALPHA, target.shadowAlpha)
            .putFloat(KEY_PRESS_BULGE, target.pressBulge)
            .putBoolean(KEY_CHROMATIC, target.chromaticAberration)
            .putBoolean(KEY_ADAPTIVE_LARGE, target.adaptiveLargeTint)
            .putString(KEY_TINT_PRESET, target.tintPreset.key)
            .apply()
    }

    fun setBlurScale(c: Context, v: Float) {
        val clamped = v.coerceIn(0.3f, 2.2f)
        blurScale = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_BLUR, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun setRefractionScale(c: Context, v: Float) {
        val clamped = v.coerceIn(0f, 2.0f)
        refractionScale = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_REFRACTION, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun setTintAlpha(c: Context, v: Float) {
        val clamped = v.coerceIn(0.10f, 0.85f)
        tintAlpha = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_TINT_ALPHA, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun setTintPreset(c: Context, v: GlassTintPreset) {
        tintPreset = v; preset = "custom"
        prefs(c).edit().putString(KEY_TINT_PRESET, v.key).putString(KEY_PRESET, "custom").apply()
    }

    fun setSaturation(c: Context, v: Float) {
        val clamped = v.coerceIn(0.8f, 2.4f)
        saturation = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_SATURATION, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun setRimAlpha(c: Context, v: Float) {
        val clamped = v.coerceIn(0f, 1.0f)
        rimAlpha = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_RIM_ALPHA, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun setRimWidthDp(c: Context, v: Float) {
        val clamped = v.coerceIn(0.4f, 2.4f)
        rimWidthDp = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_RIM_WIDTH, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun setShadowAlpha(c: Context, v: Float) {
        val clamped = v.coerceIn(0f, 0.6f)
        shadowAlpha = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_SHADOW_ALPHA, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun setPressBulge(c: Context, v: Float) {
        val clamped = v.coerceIn(0f, 0.8f)
        pressBulge = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_PRESS_BULGE, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun setChromaticAberration(c: Context, v: Boolean) {
        chromaticAberration = v; preset = "custom"
        prefs(c).edit().putBoolean(KEY_CHROMATIC, v).putString(KEY_PRESET, "custom").apply()
    }

    fun setAdaptiveLargeTint(c: Context, v: Boolean) {
        adaptiveLargeTint = v; preset = "custom"
        prefs(c).edit().putBoolean(KEY_ADAPTIVE_LARGE, v).putString(KEY_PRESET, "custom").apply()
    }

    fun setBrightness(c: Context, v: Float) {
        val clamped = v.coerceIn(-0.18f, 0.14f)
        brightness = clamped; preset = "custom"
        prefs(c).edit().putFloat(KEY_BRIGHTNESS, clamped).putString(KEY_PRESET, "custom").apply()
    }

    fun reset(c: Context) {
        on = true
        brightness = -0.02f
        prefs(c).edit().putBoolean(KEY, true).putFloat(KEY_BRIGHTNESS, -0.02f).apply()
        applyPreset(c, GlassPreset.LIQUID)
    }
}

/**
 * Overall Immersive background/surface theme palette (AuraGlass appearance customization).
 */
enum class AppearanceTheme(val key: String, val label: String, val pageRgb: Long, val raisedRgb: Long, val glassFillRgb: Long) {
    MIDNIGHT("midnight", "Midnight", 0xFF090C14, 0xFF141A28, 0xFF1A2234),
    OBSIDIAN("obsidian", "Obsidian", 0xFF0E0F12, 0xFF1C1E24, 0xFF23262E),
    OCEAN("ocean", "Deep Ocean", 0xFF06131C, 0xFF0F2433, 0xFF142E40),
    COSMIC("cosmic", "Cosmic Plum", 0xFF120B1A, 0xFF20152D, 0xFF271A38),
    EMERALD("emerald", "Pine Night", 0xFF071411, 0xFF11241F, 0xFF162E28),
}

object AppearanceThemePref {
    private const val KEY = "auraglass_appearance_theme"
    var theme by androidx.compose.runtime.mutableStateOf(
        AppearanceTheme.entries.firstOrNull {
            it.key == prefs(com.music.spotui.di.Graph.app).getString(KEY, AppearanceTheme.MIDNIGHT.key)
        } ?: AppearanceTheme.MIDNIGHT
    )
        private set

    fun set(c: Context, value: AppearanceTheme) {
        theme = value
        prefs(c).edit().putString(KEY, value.key).apply()
    }
}

/**
 * "Lyrics preview in the player" (Settings > Display, Classic look): the lyrics card under the
 * player. On by default; off, the lyrics still open with a flick up on the cover.
 */
object PlayerLyricsCardPref {
    private const val KEY = "player_lyrics_card"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    /** Shown: on here and not hidden by an extension's look (`player.lyrics-card`). */
    val shown: Boolean get() = on && !com.music.spotui.extensions.ExtensionLook.hides(app.myspoti.extensions.UiPart.PLAYER_LYRICS_CARD)

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Source and quality in the player" (Settings > Display, both looks): the line that says what
 * plays and how (under the title in the Immersive look, under the device in the Classic one). On
 * by default; off, the player's menu has the Sound quality row (and Stats for nerds) instead.
 */
object PlayerSourceLinePref {
    private const val KEY = "player_source_line"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    /** Shown: on here and not hidden by an extension's look (`player.source`). */
    val shown: Boolean get() = on && !com.music.spotui.extensions.ExtensionLook.hides(app.myspoti.extensions.UiPart.PLAYER_SOURCE)

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Capsule in the player" (Settings > Display, Immersive look): the capsule at the bottom of the
 * player (devices, with shuffle and repeat when [PlayerModesPref] is on). On by default; off, the
 * player's menu has a Listen on row for the devices.
 */
object PlayerCapsulePref {
    private const val KEY = "immersive_player_capsule"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    /** Shown: on here and not hidden by an extension's look (`player.capsule`). */
    val shown: Boolean get() = on && !com.music.spotui.extensions.ExtensionLook.hides(app.myspoti.extensions.UiPart.PLAYER_CAPSULE)

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Shuffle and repeat in the player" (Settings > Display, Immersive look): on, the player's
 * bottom capsule holds shuffle, repeat and devices (2.2); off, only devices, as in 2.1.0 (the
 * queue panel keeps shuffle and repeat). Off by default: the owner's call, and asked on Discord.
 */
object PlayerModesPref {
    private const val KEY = "immersive_player_modes"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Volume bar in the player" (Settings > Display, Immersive look): the volume slider under the
 * transport. On by default; off, the phone's volume keys still do it, and the controls sit lower.
 */
object PlayerVolumePref {
    private const val KEY = "immersive_player_volume"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Keep the screen on with lyrics" (Settings > Playback, both looks): while the lyrics are open
 * the screen does not go dark, so the lines can be followed. On by default. Read as state by the
 * lyrics of both looks.
 */
object LyricsKeepAwakePref {
    private const val KEY = "lyrics_keep_screen_on"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Picture-in-picture" (Settings > Display, both looks): leaving the app while a song plays opens
 * a small window with its cover, the line being sung and previous, play/pause and next buttons
 * ([com.music.spotui.ui.components.SongPip]). Off by default: asked for on Discord, and "keep it
 * optional" there too. A music video keeps its own window whatever this says.
 */
object SongPipPref {
    private const val KEY = "song_pip"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}
