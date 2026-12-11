package ui.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import ui.layout.account.ProfileScreen
import ui.layout.bottombar.GlassyBottomNav
import ui.layout.home.HomeScreen
import ui.layout.onboarding.OnboardingScreen
import ui.login.LoginScreen
import ui.theme.InterFont

@Composable
fun AppRoot() {
    var showOnboarding by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Home, 1 = Shorts, 2 = Subscriptions, 3 = Akun
    var isLoggedIn by remember { mutableStateOf(false) }
    var openProfileFromHome by remember { mutableStateOf(false) }

    if (showOnboarding) {
        OnboardingScreen(
            onProceedToHome = {
                showOnboarding = false
            }
        )
    } else {
        val wantsProfile = openProfileFromHome || selectedTab == 3
        val shouldShowLogin = wantsProfile && !isLoggedIn

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                shouldShowLogin -> {
                    LoginScreen(
                        onLoginSuccess = { _ ->
                            isLoggedIn = true
                            selectedTab = 3
                            openProfileFromHome = true
                        }
                    )
                }

                wantsProfile -> {
                    ProfileScreen(
                        isLoggedIn = true,
                        onNavigateToSignUp = null
                    )
                }

                selectedTab == 0 -> {
                    HomeScreen(
                        onProfileClick = {
                            openProfileFromHome = true
                            if (!isLoggedIn) {
                                selectedTab = 3
                            }
                        }
                    )
                }

                selectedTab == 1 -> TabPlaceholder("Shorts")
                selectedTab == 2 -> TabPlaceholder("Langganan")
            }

            if (!shouldShowLogin) {
                GlassyBottomNav(
                    selectedIndex = if (wantsProfile) 3 else selectedTab,
                    onSelectItem = { newIndex ->
                        selectedTab = newIndex
                        openProfileFromHome = (newIndex == 3)
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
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
