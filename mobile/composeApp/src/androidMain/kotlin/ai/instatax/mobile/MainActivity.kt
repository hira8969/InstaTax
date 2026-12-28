package ai.instatax.mobile

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import ai.instatax.mobile.data.AndroidActivityHolder

class MainActivity : ComponentActivity() {

    private fun applyCleanEdgeToEdgeBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidActivityHolder.set(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
        )
        applyCleanEdgeToEdgeBars()

        setContent {
            InstaTaxMobileApp(
                onEnsureStatusBarHidden = { applyCleanEdgeToEdgeBars() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        AndroidActivityHolder.set(this)
        applyCleanEdgeToEdgeBars()
    }
}
