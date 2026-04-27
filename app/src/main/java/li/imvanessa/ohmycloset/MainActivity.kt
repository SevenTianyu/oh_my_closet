package li.imvanessa.ohmycloset

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import li.imvanessa.ohmycloset.ui.theme.OhMyClosetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OhMyClosetTheme {
                OhMyClosetApp()
            }
        }
    }
}
