package com.music.spotui.ui.immersive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.spotui.ui.look.ImmersiveDisplay
import com.music.spotui.ui.look.ImmersiveSans

/*
 * The Immersive look's tokens, shared by every Immersive screen so they read as one app:
 * a black page, Inter, large bold titles, rounded covers, translucent "glass" bars and an
 * accent taken from the playing cover where there is one.
 */
object Immersive {
    // Colours.
    /** Deep theme background, or an extension's look background (unless the AMOLED setting is on). */
    val Page: Color get() = if (app.myspoti.power.EnergySettings.oledBlack) Color.Black
        else com.music.spotui.extensions.ExtensionLook.color(app.myspoti.extensions.UiStyle.BACKGROUND)
            ?: Color(com.music.spotui.data.preferences.AppearanceThemePref.theme.pageRgb)
    val Raised: Color get() = com.music.spotui.extensions.ExtensionLook.color(app.myspoti.extensions.UiStyle.SURFACE)
        ?: Color(com.music.spotui.data.preferences.AppearanceThemePref.theme.raisedRgb)
    val Separator = Color(0xFFD6E8FF).copy(alpha = 0.11f)
    val Text = Color.White
    val TextSecondary = Color(0xFFE6EEFF).copy(alpha = 0.64f)
    val TextTertiary = Color(0xFFD0DEFF).copy(alpha = 0.42f)
    /** AuraGlass cyan-blue until an Immersive accent colour is chosen in Settings, then that colour. */
    val Accent: Color get() = com.music.spotui.extensions.ExtensionLook.color(app.myspoti.extensions.UiStyle.ACCENT)
        ?: com.music.spotui.data.api.SupportReminder.run { if (immersiveAccentChosen) immersiveAccent.color else Color(0xFF38BDF8) }
    val GlassFill: Color get() = Color(com.music.spotui.data.preferences.AppearanceThemePref.theme.glassFillRgb).copy(alpha = 0.86f)
    val GlassEdge = Color(0xFFD6E8FF).copy(alpha = 0.18f)
    /** The red of a destructive swipe, menu entry or confirmation (Leave, Remove, an error). */
    val Destructive = Color(0xFFFF453A)

    // Shapes.
    val CoverSmall: Shape = RoundedCornerShape(8.dp)
    val CoverMedium: Shape = RoundedCornerShape(12.dp)
    val CoverLarge: Shape = RoundedCornerShape(18.dp)
    val Card: Shape = RoundedCornerShape(18.dp)
    val Button: Shape = RoundedCornerShape(16.dp)

    // Type (Inter, or the phone's system font when chosen in the settings: AppFontPref).
    private class Type(val sans: androidx.compose.ui.text.font.FontFamily, display: androidx.compose.ui.text.font.FontFamily) {
        private val base = TextStyle(fontFamily = sans, color = Text)
        private val shown = TextStyle(fontFamily = display, color = Text)
        val largeTitle = shown.copy(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
        val title = shown.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
        val headline = shown.copy(fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
        val body = base.copy(fontSize = 16.sp, lineHeight = 21.sp)
        val bodyStrong = body.copy(fontWeight = FontWeight.SemiBold)
        val subhead = base.copy(fontSize = 14.sp, lineHeight = 19.sp, color = TextSecondary)
        val caption = base.copy(fontSize = 12.sp, lineHeight = 16.sp, color = TextSecondary)
        val lyric = shown.copy(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
    }
    // The styles of the font in use, made again only when the font changes. Reading the font reads
    // its setting: a screen drawn with these styles redraws when it changes.
    @Volatile private var type: Type? = null
    private fun type(): Type {
        val sans = ImmersiveSans
        return type?.takeIf { it.sans === sans } ?: Type(sans, ImmersiveDisplay).also { type = it }
    }
    val LargeTitle: TextStyle get() = type().largeTitle
    val Title: TextStyle get() = type().title
    val Headline: TextStyle get() = type().headline
    val Body: TextStyle get() = type().body
    val BodyStrong: TextStyle get() = type().bodyStrong
    val Subhead: TextStyle get() = type().subhead
    val Caption: TextStyle get() = type().caption
    val Lyric: TextStyle get() = type().lyric

    // Spacing.
    val Gutter = 20.dp
    val RowHeight = 60.dp
    /** Room the floating tab bar and mini player take at the bottom of every page. */
    val BottomChrome = 170.dp
}

/** A translucent bar or capsule (tab bar, mini player, menus). */
fun Modifier.glass(shape: Shape = CircleShape): Modifier =
    this.background(Immersive.GlassFill, shape).border(1.dp, Immersive.GlassEdge, shape)
