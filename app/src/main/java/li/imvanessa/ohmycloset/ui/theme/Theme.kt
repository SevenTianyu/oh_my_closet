package li.imvanessa.ohmycloset.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ClosetColors = lightColorScheme(
    primary = Color(0xFF2A2722),
    secondary = Color(0xFF746A5D),
    background = Color(0xFFFAF7F1),
    surface = Color(0xFFFFFCF6),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF211F1B),
    onSurface = Color(0xFF211F1B)
)

@Composable
fun OhMyClosetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClosetColors,
        content = content
    )
}
