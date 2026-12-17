package ui.layout.bottombar

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFFFFFFFF))
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = Color(0xFFE5E5E5)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            val navItems = listOf(
                NavItemData(
                    icon = NavIcon.Vector(
                        selected = Icons.Rounded.Home,
                        unselected = Icons.Outlined.Home
                    ),
                    label = "Home"
                ),
                NavItemData(
                    icon = NavIcon.Drawable(
                        selected = R.drawable.youtube_shorts,
                        unselected = R.drawable.youtube_shorts
                    ),
                    label = "Shorts"
                ),
                NavItemData(
                    icon = NavIcon.Drawable(
                        selected = R.drawable.subscription,
                        unselected = R.drawable.subscription
                    ),
                    label = "Subscriptions"
                ),
                NavItemData(
                    icon = NavIcon.Drawable(
                        selected = R.drawable.folder,
                        unselected = R.drawable.folder
                    ),
                    label = "Local"
                )
            )

            navItems.forEachIndexed { index, item ->
                BottomNavItem(
                    item = item,
                    isSelected = selectedIndex == index,
                    onClick = { onSelectItem(index) },
                    modifier = Modifier.widthIn(min = 68.dp, max = 92.dp)
                )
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
        @DrawableRes val selected: Int,
        @DrawableRes val unselected: Int
    ) : NavIcon
}

data class NavItemData(
    val icon: NavIcon,
    val label: String
)

@Composable
fun BottomNavItem(
    item: NavItemData,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF000000) else Color(0xFF7A7A7A),
        animationSpec = tween(durationMillis = 160),
        label = "activeBlackIdleGrayTint"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp)
    ) {
        when (val icon = item.icon) {
            is NavIcon.Vector -> {
                Icon(
                    imageVector = if (isSelected) icon.selected else icon.unselected,
                    contentDescription = item.label,
                    tint = contentColor,
                    modifier = Modifier.size(23.dp)
                )
            }

            is NavIcon.Drawable -> {
                Icon(
                    painter = painterResource(id = if (isSelected) icon.selected else icon.unselected),
                    contentDescription = item.label,
                    tint = contentColor,
                    modifier = Modifier
                        .size(23.dp)
                        .alpha(if (isSelected) 1f else 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = item.label,
            fontFamily = InterFont,
            fontSize = 10.sp,
            lineHeight = 11.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor
        )
    }
}
