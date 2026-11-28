package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainScreen
import com.example.ui.MarketingViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Safe App Check initialization that cannot block Activity creation
        try {
            configureAppCheck(this, intent)
        } catch (t: Throwable) {
            android.util.Log.e("MainActivity", "AppCheck initialization bypassed", t)
        }

        enableEdgeToEdge()

        val initialDeepLinkTab = intent?.data?.getQueryParameter("tab")

        setContent {
            MyApplicationTheme {
                AppContent(initialDeepLinkTab = initialDeepLinkTab)
            }
        }
    }
}

@Composable
fun AppContent(initialDeepLinkTab: String? = null) {
    val viewModel: MarketingViewModel = viewModel()
    MainScreen(
        viewModel = viewModel,
        initialDeepLinkTab = initialDeepLinkTab
    )
}
