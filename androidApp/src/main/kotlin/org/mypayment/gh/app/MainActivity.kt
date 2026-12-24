package org.mypayment.gh.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            App(deepLinkToken = extractDeepLinkToken(intent))
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        setContent {
            App(deepLinkToken = extractDeepLinkToken(intent))
        }
    }
}

private fun extractDeepLinkToken(intent: Intent?): String? {
    val uri = intent?.data ?: return null
    return when {
        uri.scheme == "mlink" && uri.host == "pay" ->
            uri.pathSegments.firstOrNull() ?: uri.lastPathSegment
        uri.scheme == "https" && uri.host == "bankapi.pbadministration.nl" ->
            uri.lastPathSegment
        else -> null
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
