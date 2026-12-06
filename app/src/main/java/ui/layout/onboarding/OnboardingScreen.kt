package ui.layout.onboarding

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puretube.R
import kotlinx.coroutines.delay
import ui.theme.InterFont

private const val TAG = "PureTubeLog"

@Composable
fun OnboardingScreen(
    onProceedToHome: () -> Unit = {}
) {
    val context = LocalContext.current
    var isCheckingNetwork by remember { mutableStateOf(true) }
    var noInternet by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(retryTrigger) {
        isCheckingNetwork = true
        noInternet = false
        Log.d(TAG, "Onboarding -> mulai cek jaringan (attempt=${retryTrigger + 1})")

        // Jeda loading beberapa detik agar logo & pengecekan jaringan terasa mulus
        delay(2000L)

        val connected = isNetworkAvailable(context)
        Log.d(TAG, "Onboarding -> hasil cek jaringan: connected=$connected")

        isCheckingNetwork = false
        if (connected) {
            onProceedToHome()
        } else {
            noInternet = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(230.dp)
                    .offset(x = 10.dp, y = (-20).dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                isCheckingNetwork -> {
                    CircularProgressIndicator(
                        color = Color.Red,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Memeriksa koneksi jaringan...",
                        fontFamily = InterFont,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
                noInternet -> {
                    Text(
                        text = "Tidak ada koneksi internet",
                        fontFamily = InterFont,
                        fontSize = 14.sp,
                        color = Color.Red
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { retryTrigger++ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text(
                            text = "Coba Lagi",
                            fontFamily = InterFont,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewOnboardingScreen() {
    OnboardingScreen()
}