package app.gpsstamp.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Generated from tokens.json. Change values there first, then here.
object Tokens {
    val Bg = Color(0xFF0F1216)
    val Surface = Color(0xFF1A1F26)
    val Border = Color(0xFF2C333D)
    val BorderInput = Color(0xFF7B8696)
    val Text = Color(0xFFF2F4F7)
    val TextMuted = Color(0xFFA7B0BD)
    val Accent = Color(0xFF5EEAD4)
    val OnAccent = Color(0xFF06201C)
    val Danger = Color(0xFFFF8A8A)
    val Success = Color(0xFF7EE2A8)
    val Warning = Color(0xFFFFD166)
    val StampBg = Color(0x8C000000)   // black at 55%
    val StampText = Color(0xFFFFFFFF)

    val RadiusSm = 6.dp
    val RadiusMd = 12.dp
    val RadiusLg = 20.dp
    val MinTarget = 48.dp
    val Shutter = 72.dp
}

private val Scheme = darkColorScheme(
    background = Tokens.Bg, surface = Tokens.Surface, onBackground = Tokens.Text,
    onSurface = Tokens.Text, primary = Tokens.Accent, onPrimary = Tokens.OnAccent,
    error = Tokens.Danger, outline = Tokens.BorderInput, outlineVariant = Tokens.Border,
    onSurfaceVariant = Tokens.TextMuted,
)

@Composable
fun GpsStampTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Scheme, content = content)
