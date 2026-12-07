package ui.layout.home

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.puretube.BuildConfig
import com.example.puretube.R
import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import ui.layout.onboarding.isNetworkAvailable
import ui.theme.InterFont

private const val TAG = "PureTubeLog"

private fun maskApiKey(key: String): String {
    if (key.isBlank()) return "<KOSONG / BLANK>"
    if (key.length <= 8) return "***(${key.length} chars)"
    return "${key.take(4)}...${key.takeLast(4)} (${key.length} chars)"
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    var videoList by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isNetworkError by remember { mutableStateOf(false) }
    var retryKey by remember { mutableIntStateOf(0) }

    fun loadHomeData() {
        isLoading = true
        isNetworkError = false

        if (!isNetworkAvailable(context)) {
            Log.e(TAG, "HomeScreen -> tidak ada koneksi jaringan, tampilkan Galat jaringan")
            isNetworkError = true
            isLoading = false
            return
        }

        val searchQuery = "lofi hip hop"
        val maskedKey = maskApiKey(BuildConfig.YOUTUBE_API_KEY)
        Log.d(TAG, "HomeScreen -> mulai fetchVideos | query='$searchQuery' | apiKey=$maskedKey")

        if (BuildConfig.YOUTUBE_API_KEY.isBlank()) {
            Log.e(TAG, "YOUTUBE_API_KEY kosong! Cek local.properties dan BuildConfig.")
        }

        fetchVideos(
            query = searchQuery,
            onSuccess = { videos ->
                Log.d(TAG, "fetchVideos SUKSES -> jumlah video valid: ${videos.size}")
                videoList = videos
                isNetworkError = false
                isLoading = false
            },
            onError = { error ->
                Log.e(TAG, "fetchVideos GAGAL -> detail: $error")
                isNetworkError = true
                isLoading = false
            }
        )
    }

    LaunchedEffect(retryKey) {
        loadHomeData()
    }

    Scaffold(
        containerColor = Color.White,
        topBar = { HomeTopBar() }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            when {
                isLoading -> {
                    Log.d(TAG, "UI State -> Loading")
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Red
                    )
                }
                isNetworkError -> {
                    Log.e(TAG, "UI State -> Galat jaringan")
                    NetworkErrorState(
                        onRetry = { retryKey++ }
                    )
                }
                else -> {
                    Log.d(TAG, "UI State -> Render LazyColumn dengan ${videoList.size} item")
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 92.dp)
                    ) {
                        item { CategoryTabs() }
                        item { ShortsSection() }
                        items(videoList, key = { it.id.videoId ?: it.hashCode() }) { video ->
                            RealVideoItem(video = video)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkErrorState(
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(
            modifier = Modifier.size(120.dp)
        ) {
            // Antena kiri & kanan
            drawLine(
                color = Color(0xFF8A949E),
                start = Offset(size.width * 0.34f, size.height * 0.52f),
                end = Offset(size.width * 0.34f, size.height * 0.24f),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF8A949E),
                start = Offset(size.width * 0.66f, size.height * 0.52f),
                end = Offset(size.width * 0.66f, size.height * 0.24f),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Badan router
            drawRoundRect(
                color = Color(0xFF6E7781),
                topLeft = Offset(size.width * 0.22f, size.height * 0.48f),
                size = Size(size.width * 0.56f, size.height * 0.24f),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )

            // Lampu indikator mati (redup)
            val dotXs = listOf(0.32f, 0.44f, 0.50f, 0.56f, 0.62f)
            dotXs.forEach { ratio ->
                drawCircle(
                    color = Color(0xFF9EA7B0).copy(alpha = 0.7f),
                    radius = 2.5.dp.toPx(),
                    center = Offset(size.width * ratio, size.height * 0.60f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Galat jaringan",
            fontFamily = InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Ulangi",
                fontFamily = InterFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun HomeTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(34.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFF2F2F2)),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cari",
                    fontFamily = InterFont,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Outlined.Notifications, contentDescription = "Notif", tint = Color.Black)
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.Gray)
            )
        }
    }
}

@Composable
fun CategoryTabs() {
    val tabs = listOf("Langganan", "Semua", "Live/Siaran Langsung", "Gaming")
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(tabs) { tab ->
            Text(
                text = tab,
                fontFamily = InterFont,
                fontWeight = if (tab == "Semua") FontWeight.Bold else FontWeight.Normal,
                color = if (tab == "Semua") Color.Black else Color.Gray,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun ShortsSection() {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Shorts",
                tint = Color.Red,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Shorts",
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Black
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(3) {
                Column(modifier = Modifier.width(140.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray)
                    )
                    Text(
                        text = "Placeholder Shorts Video",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RealVideoItem(video: VideoItem) {
    val thumbnailUrl = video.snippet.thumbnails.high.url
    val title = video.snippet.title
    val channelTitle = video.snippet.channelTitle

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = "Thumbnail $title",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(Color.LightGray),
            onError = { state ->
                Log.e(TAG, "Coil gagal load thumbnail untuk '${video.id.videoId}' | url=$thumbnailUrl | err=${state.result.throwable.message}")
            }
        )

        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = channelTitle,
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

// ==========================================
// BAGIAN API YOUTUBE & RETROFIT
// ==========================================

fun fetchVideos(query: String, onSuccess: (List<VideoItem>) -> Unit, onError: (String) -> Unit) {
    val apiKey = BuildConfig.YOUTUBE_API_KEY
    Log.d(TAG, "Retrofit enqueue -> GET search?q=$query&key=${maskApiKey(apiKey)}")

    RetrofitInstance.api.searchVideos(
        query = query,
        apiKey = apiKey
    ).enqueue(object : Callback<YouTubeResponse> {
        override fun onResponse(call: Call<YouTubeResponse>, response: Response<YouTubeResponse>) {
            Log.d(TAG, "Retrofit onResponse -> code=${response.code()} | message=${response.message()} | url=${call.request().url}")

            if (response.isSuccessful) {
                val rawItems = response.body()?.items.orEmpty()
                val videos = rawItems.filter { it.id.videoId != null }
                Log.d(TAG, "Response sukses -> rawItems=${rawItems.size}, validVideoId=${videos.size}")
                onSuccess(videos)
            } else {
                val errorBody = try {
                    response.errorBody()?.string()
                } catch (e: Exception) {
                    "Gagal baca errorBody: ${e.message}"
                }
                val msg = "HTTP ${response.code()} (${response.message()}) | body=$errorBody"
                Log.e(TAG, "Response error dari YouTube API -> $msg")
                onError(msg)
            }
        }

        override fun onFailure(call: Call<YouTubeResponse>, t: Throwable) {
            val msg = "${t::class.simpleName}: ${t.message ?: "Unknown network error"}"
            Log.e(TAG, "Retrofit onFailure -> url=${call.request().url} | $msg", t)
            onError(msg)
        }
    })
}

object RetrofitInstance {
    private const val BASE_URL = "https://www.googleapis.com/youtube/v3/"

    val api: YouTubeApiService by lazy {
        Log.d(TAG, "Inisialisasi RetrofitInstance dengan BASE_URL=$BASE_URL")
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(YouTubeApiService::class.java)
    }
}

interface YouTubeApiService {
    @GET("search")
    fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("q") query: String,
        @Query("type") type: String = "video",
        @Query("maxResults") maxResults: Int = 20,
        @Query("key") apiKey: String
    ): Call<YouTubeResponse>
}

data class YouTubeResponse(
    @SerializedName("items") val items: List<VideoItem>
)

data class VideoItem(
    @SerializedName("id") val id: VideoId,
    @SerializedName("snippet") val snippet: Snippet
)

data class VideoId(
    @SerializedName("videoId") val videoId: String?
)

data class Snippet(
    @SerializedName("title") val title: String,
    @SerializedName("channelTitle") val channelTitle: String,
    @SerializedName("thumbnails") val thumbnails: Thumbnails
)

data class Thumbnails(
    @SerializedName("high") val high: ThumbnailInfo
)

data class ThumbnailInfo(
    @SerializedName("url") val url: String
)

@Preview(showBackground = true)
@Composable
fun PreviewHomeScreen() {
    MaterialTheme {
        HomeScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNetworkErrorState() {
    MaterialTheme {
        NetworkErrorState(onRetry = {})
    }
}