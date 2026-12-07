package ui.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import ui.layout.bottombar.GlassyBottomNav
import ui.layout.home.HomeScreen
import ui.layout.onboarding.OnboardingScreen
import ui.theme.InterFont

@Composable
fun AppRoot() {
    var showOnboarding by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }

    if (showOnboarding) {
        OnboardingScreen(
            onProceedToHome = {
                showOnboarding = false
            }
        )
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> HomeScreen()
                1 -> TabPlaceholder("Shorts")
                2 -> TabPlaceholder("Langganan")
                3 -> TabPlaceholder("Akun")
            }

            GlassyBottomNav(
                selectedIndex = selectedTab,
                onSelectItem = { newIndex -> selectedTab = newIndex },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun TabPlaceholder(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Halaman $name",
            fontFamily = InterFont,
            color = Color.Black
        )
    }
}