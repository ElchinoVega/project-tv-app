package pe.yauyos33.tv.mobile

import android.app.PictureInPictureParams
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import pe.yauyos33.tv.designsystem.YauyosTheme
import pe.yauyos33.tv.mobile.ui.MobileApp

class MainActivity : ComponentActivity() {

    /** true cuando hay video en vivo sonando: al salir de la app pasa a ventana flotante (PiP). */
    private var pipEligible = false
    private var inPip by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        addOnPictureInPictureModeChangedListener { inPip = it.isInPictureInPictureMode }
        setContent {
            YauyosTheme {
                MobileApp(inPip = inPip, onPipEligibleChange = ::setPipEligible)
            }
        }
    }

    private fun setPipEligible(eligible: Boolean) {
        if (pipEligible == eligible) return
        pipEligible = eligible
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setPictureInPictureParams(pipParams(eligible))
    }

    private fun pipParams(autoEnter: Boolean): PictureInPictureParams =
        PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .apply { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setAutoEnterEnabled(autoEnter) }
            .build()

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // En Android 12+ lo maneja setAutoEnterEnabled.
        if (pipEligible && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) enterPictureInPictureMode(pipParams(false))
    }
}
