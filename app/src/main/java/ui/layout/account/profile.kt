package ui.layout.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.puretube.R
import ui.login.LoginScreen
import ui.theme.InterFont

private val PureWhite = Color(0xFFFFFFFF)
private val SurfaceLight = Color(0xFFF2F2F2)
private val SurfaceElevatedLight = Color(0xFFE8E8E8)
private val BorderLight = Color(0xFFE0E0E0)
private val AccentCyanSoft = Color(0xFFD5F1F8)
private val TextPrimaryLight = Color(0xFF0F0F0F)
private val TextSecondaryLight = Color(0xFF606060)
private val BadgeRed = Color(0xFFE53935)

data class HistoryVideoUi(
    val id: String,
    val title: String,
    val channelName: String,
    val duration: String,
    val thumbnailUrl: String
)

data class CollectionItemUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String
)

@Composable
fun ProfileScreen(
    isLoggedIn: Boolean = false,
    userName: String = "Ryuz_V",
    userHandle: String = "@ryuz_v",
    unreadNotifications: Int = 9,
    historyItems: List<HistoryVideoUi> = sampleHistoryItems(),
    collectionItems: List<CollectionItemUi> = sampleCollectionItems(),
    onBackClick: () -> Unit = {},
    onNavigateToSignUp: (() -> Unit)? = null,
    onViewChannelClick: () -> Unit = {},
    onGetPremiumClick: () -> Unit = {},
    onHistorySeeAllClick: () -> Unit = {},
    onVideoClick: (HistoryVideoUi) -> Unit = {},
    onCollectionClick: (CollectionItemUi) -> Unit = {},
    onSearchClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    var loggedInState by remember(isLoggedIn) { mutableStateOf(isLoggedIn) }
    var activeName by remember(userName) { mutableStateOf(userName) }
    var activeHandle by remember(userHandle) { mutableStateOf(userHandle) }

    if (!loggedInState) {
        LaunchedEffect(Unit) {
            onNavigateToSignUp?.invoke()
        }
        LoginScreen(
            onLoginSuccess = { email ->
                val prefix = email.substringBefore("@")
                    .lowercase()
                    .replace(Regex("[^a-z0-9_]+"), "_")
                    .trim('_')
                    .ifBlank { "user" }
                activeName = prefix.replaceFirstChar { it.uppercase() }
                activeHandle = "@$prefix"
                loggedInState = true
            },
            onSwitchToSignUpClick = {
                onNavigateToSignUp?.invoke()
            }
        )
        return
    }

    var selectedAccountMenu by remember { mutableStateOf("Akun") }
    var selectedFilter by remember { mutableStateOf("Didownload") }
    var sortAscending by remember { mutableStateOf(true) }

    val filters = listOf("Didownload", "Playlist", "Musik", "Kursus")

    val displayedCollections = remember(collectionItems, selectedFilter, sortAscending) {
        val filtered = when (selectedFilter) {
            "Playlist" -> collectionItems.filter { it.subtitle.contains("Playlist", ignoreCase = true) }.ifEmpty { collectionItems }
            "Didownload" -> collectionItems.filter { it.subtitle.contains("Download", ignoreCase = true) }.ifEmpty { collectionItems }
            "Musik" -> collectionItems.filter { it.subtitle.contains("Musik", ignoreCase = true) }.ifEmpty { collectionItems }
            "Kursus" -> collectionItems.filter { it.subtitle.contains("Kursus", ignoreCase = true) }.ifEmpty { collectionItems }
            else -> collectionItems
        }
        if (sortAscending) filtered.sortedBy { it.title.lowercase() }
        else filtered.sortedByDescending { it.title.lowercase() }
    }

    Scaffold(
        containerColor = PureWhite,
        topBar = {
            ProfileTopBar(
                accountLabel = selectedAccountMenu,
                unreadCount = unreadNotifications,
                onBackClick = onBackClick,
                onAccountDropdownClick = {
                    selectedAccountMenu = if (selectedAccountMenu == "Akun") "Channel" else "Akun"
                },
                onNotificationsClick = onNotificationsClick,
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(PureWhite),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "profile_identity") {
                ProfileIdentitySection(
                    userName = activeName,
                    userHandle = activeHandle,
                    onViewChannelClick = onViewChannelClick,
                    onGetPremiumClick = onGetPremiumClick
                )
            }

            item(key = "history_section") {
                HistorySection(
                    items = historyItems,
                    onSeeAllClick = onHistorySeeAllClick,
                    onVideoClick = onVideoClick
                )
            }

            item(key = "collection_section") {
                CollectionSection(
                    sortAscending = sortAscending,
                    filters = filters,
                    selectedFilter = selectedFilter,
                    items = displayedCollections,
                    onSortClick = { sortAscending = !sortAscending },
                    onFilterClick = { selectedFilter = it },
                    onCollectionClick = onCollectionClick
                )
            }
        }
    }
}

@Composable
private fun ProfileTopBar(
    accountLabel: String,
    unreadCount: Int,
    onBackClick: () -> Unit,
    onAccountDropdownClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PureWhite)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceLight)
                    .clickable(onClick = onAccountDropdownClick)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = accountLabel,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = TextPrimaryLight
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                IconButton(onClick = onNotificationsClick) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifikasi",
                        tint = TextPrimaryLight,
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = (-4).dp, y = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BadgeRed)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                            fontFamily = InterFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            lineHeight = 11.sp,
                            color = PureWhite
                        )
                    }
                }
            }

            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Cari",
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Pengaturan",
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileIdentitySection(
    userName: String,
    userHandle: String,
    onViewChannelClick: () -> Unit,
    onGetPremiumClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Avatar $userName",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(SurfaceLight)
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = userName,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    color = TextPrimaryLight
                )
                Text(
                    text = userHandle,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = TextSecondaryLight
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onViewChannelClick),
                shape = RoundedCornerShape(20.dp),
                color = AccentCyanSoft,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Lihat channel",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimaryLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onGetPremiumClick),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceLight,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Dapatkan Premium",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimaryLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HistorySection(
    items: List<HistoryVideoUi>,
    onSeeAllClick: () -> Unit,
    onVideoClick: (HistoryVideoUi) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onSeeAllClick)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Histori",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimaryLight
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Lihat semua histori",
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { video ->
                Column(
                    modifier = Modifier
                        .width(172.dp)
                        .clickable { onVideoClick(video) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(98.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceLight)
                    ) {
                        AsyncImage(
                            model = video.thumbnailUrl,
                            contentDescription = video.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF000000).copy(alpha = 0.80f))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = video.duration,
                                fontFamily = InterFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                lineHeight = 12.sp,
                                color = PureWhite
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = video.title,
                            fontFamily = InterFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            color = TextPrimaryLight,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Opsi video",
                            tint = TextSecondaryLight,
                            modifier = Modifier
                                .size(18.dp)
                                .padding(start = 2.dp)
                        )
                    }

                    Text(
                        text = video.channelName,
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        color = TextSecondaryLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionSection(
    sortAscending: Boolean,
    filters: List<String>,
    selectedFilter: String,
    items: List<CollectionItemUi>,
    onSortClick: () -> Unit,
    onFilterClick: (String) -> Unit,
    onCollectionClick: (CollectionItemUi) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Koleksi",
            fontFamily = InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextPrimaryLight,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item(key = "sort_chip") {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceLight)
                        .clickable(onClick = onSortClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (sortAscending) "A-Z" else "Z-A",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = TextPrimaryLight
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Urutkan",
                        tint = TextPrimaryLight,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            items(filters, key = { it }) { filter ->
                val isSelected = filter == selectedFilter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) TextPrimaryLight else SurfaceLight)
                        .clickable { onFilterClick(filter) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = filter,
                        fontFamily = InterFont,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (isSelected) PureWhite else TextPrimaryLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .width(164.dp)
                        .clickable { onCollectionClick(item) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(94.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceElevatedLight)
                    ) {
                        AsyncImage(
                            model = item.thumbnailUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            fontFamily = InterFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = TextPrimaryLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Opsi koleksi",
                            tint = TextSecondaryLight,
                            modifier = Modifier
                                .size(18.dp)
                        )
                    }

                    Text(
                        text = item.subtitle,
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        color = TextSecondaryLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

private fun sampleHistoryItems(): List<HistoryVideoUi> = listOf(
    HistoryVideoUi(
        id = "h1",
        title = "[FULL Trik] SOAL PSIKOTES MAT...",
        channelName = "Seekor Lebah",
        duration = "51.30",
        thumbnailUrl = "https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg"
    ),
    HistoryVideoUi(
        id = "h2",
        title = "SOAL TPA (TES POTENSI AKA...",
        channelName = "HAIRUL UMAM ID",
        duration = "35.28",
        thumbnailUrl = "https://i.ytimg.com/vi/9bZkp7q19f0/hqdefault.jpg"
    )
)

private fun sampleCollectionItems(): List<CollectionItemUi> = listOf(
    CollectionItemUi(
        id = "c1",
        title = "¿?",
        subtitle = "Pribadi · Playlist",
        thumbnailUrl = "https://i.ytimg.com/vi/kJQP7kiw5Fk/hqdefault.jpg"
    ),
    CollectionItemUi(
        id = "c2",
        title = "Badge",
        subtitle = "Pribadi · Playlist",
        thumbnailUrl = "https://i.ytimg.com/vi/3JZ_D3ELwOQ/hqdefault.jpg"
    )
)

@Preview(showBackground = true)
@Composable
fun PreviewProfileScreen() {
    MaterialTheme {
        ProfileScreen(isLoggedIn = true)
    }
}
