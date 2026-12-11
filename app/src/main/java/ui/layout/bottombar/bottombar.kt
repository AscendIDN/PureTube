package ui.layout.bottombar

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puretube.R
import ui.theme.InterFont

@Composable
fun GlassyBottomNav(
    selectedIndex: Int,
    onSelectItem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = pillShape,
            color = Color.White.copy(alpha = 0.96f),
            tonalElevation = 0.dp,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF),
                                Color(0xFFF6F6F6)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFEAEAEA),
                                Color(0xFFDADADA)
                            )
                        ),
                        shape = pillShape
                    )
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val navItems = listOf(
                    NavItemData(
                        icon = NavIcon.Vector(
                            selected = Icons.Filled.Home,
                            unselected = Icons.Outlined.Home
                        ),
                        label = "Home"
                    ),
                    NavItemData(
                        icon = NavIcon.Drawable(R.drawable.youtube_shorts),
                        label = "Shorts"
                    ),
                    NavItemData(
                        icon = NavIcon.Drawable(R.drawable.video_playlist),
                        label = "Subscriptions"
                    ),
                    NavItemData(
                        icon = NavIcon.Drawable(R.drawable.video_library),
                        label = "Local"
                    )
                )

                navItems.forEachIndexed { index, item ->
                    val isSelected = selectedIndex == index
                    BottomNavItem(
                        icon = item.icon,
                        label = item.label,
                        isSelected = isSelected,
                        onClick = { onSelectItem(index) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

sealed interface NavIcon {
    data class Vector(
        val selected: ImageVector,
        val unselected: ImageVector
    ) : NavIcon

    data class Drawable(
        @DrawableRes val resId: Int
    ) : NavIcon
}

data class NavItemData(
    val icon: NavIcon,
    val label: String
)

@Composable
fun BottomNavItem(
    icon: NavIcon,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePillShape = RoundedCornerShape(24.dp)
    val indicatorColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFE9E9E9) else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "indicatorBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFD6D6D6) else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "indicatorBorder"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.Black else Color(0xFF5A5A5A),
        animationSpec = tween(durationMillis = 180),
        label = "contentTint"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(52.dp)
            .padding(horizontal = 2.dp)
            .clip(activePillShape)
            .background(indicatorColor)
            .border(width = 1.dp, color = borderColor, shape = activePillShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            when (icon) {
                is NavIcon.Vector -> {
                    Icon(
                        imageVector = if (isSelected) icon.selected else icon.unselected,
                        contentDescription = label,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                is NavIcon.Drawable -> {
                    Icon(
                        painter = painterResource(id = icon.resId),
                        contentDescription = label,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(22.dp)
                            .alpha(if (isSelected) 1f else 0.65f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = label,
                fontFamily = InterFont,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = contentColor
            )
        }
    }
}
