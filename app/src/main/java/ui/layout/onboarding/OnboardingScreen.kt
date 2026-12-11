package ui.layout.onboarding

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.puretube.R
import kotlinx.coroutines.delay

private const val TAG = "PureTubeLog"

@Composable
fun OnboardingScreen(
    onProceedToHome: () -> Unit = {}
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        delay(1500L)
        val connected = isNetworkAvailable(context)
        Log.d(TAG, "Onboarding -> cek jaringan di latar belakang: connected=$connected -> lanjut ke HomeScreen")
        onProceedToHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "App Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(190.dp)
                .offset(x = 10.dp, y = (-20).dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewOnboardingScreen() {
    OnboardingScreen()
}