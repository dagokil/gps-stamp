package app.gpsstamp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.gpsstamp.ui.CameraScreen
import app.gpsstamp.ui.theme.GpsStampTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GpsStampTheme { CameraScreen() } }
    }
}
