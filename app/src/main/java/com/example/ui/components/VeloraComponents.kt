package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvatarOption
import com.example.data.model.VipTier
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraCardElevated
import com.example.ui.theme.VeloraDeepGreen
import com.example.ui.theme.VeloraError
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraInfoCyan
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraPrimaryGreen
import com.example.ui.theme.VeloraPurpleAccent
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite
import com.example.ui.theme.VipBronze
import com.example.ui.theme.VipDiamond
import com.example.ui.theme.VipElite
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipPlatinum
import com.example.ui.theme.VipSilver
import java.text.NumberFormat
import java.util.Locale

fun formatCoins(amount: Long): String = NumberFormat.getNumberInstance(Locale.US).format(amount)

fun vipColor(tier: VipTier): Color = when (tier) {
    VipTier.BRONZE -> VipBronze
    VipTier.SILVER -> VipSilver
    VipTier.GOLD -> VipGold
    VipTier.PLATINUM -> VipPlatinum
    VipTier.DIAMOND -> VipDiamond
    VipTier.ELITE -> VipElite
}

@Composable
fun VeloraCrownLogo(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val crownPath = Path().apply {
            moveTo(w * 0.14f, h * 0.72f)
            lineTo(w * 0.09f, h * 0.28f)
            lineTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.68f, h * 0.46f)
            lineTo(w * 0.91f, h * 0.28f)
            lineTo(w * 0.86f, h * 0.72f)
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.linearGradient(listOf(VeloraGold, Color(0xFFFFB22E)))
        )
        drawRoundRect(
            color = VeloraGold,
            topLeft = Offset(w * 0.15f, h * 0.76f),
            size = Size(w * 0.70f, h * 0.11f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        val gemPath = Path().apply {
            moveTo(w * 0.50f, h * 0.40f)
            lineTo(w * 0.61f, h * 0.54f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.39f, h * 0.54f)
            close()
        }
        drawPath(path = gemPath, color = VeloraNeonGreen)
        drawCircle(color = VeloraNeonGreen, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.12f))
    }
}

@Composable
fun VeloraCoinIcon(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFE58F), VeloraGold, Color(0xFFB57C18))),
            radius = r,
            center = center
        )
        drawCircle(
            color = Color(0xFF8C5D0A),
            radius = r * 0.74f,
            center = center,
            style = Stroke(width = r * 0.12f)
        )
        val star = Path().apply {
            moveTo(center.x, center.y - r * 0.42f)
            lineTo(center.x + r * 0.13f, center.y - r * 0.13f)
            lineTo(center.x + r * 0.42f, center.y - r * 0.10f)
            lineTo(center.x + r * 0.19f, center.y + r * 0.11f)
            lineTo(center.x + r * 0.27f, center.y + r * 0.40f)
            lineTo(center.x, center.y + r * 0.22f)
            lineTo(center.x - r * 0.27f, center.y + r * 0.40f)
            lineTo(center.x - r * 0.19f, center.y + r * 0.11f)
            lineTo(center.x - r * 0.42f, center.y - r * 0.10f)
            lineTo(center.x - r * 0.13f, center.y - r * 0.13f)
            close()
        }
        drawPath(star, color = Color(0xFF6B4300))
    }
}

@Composable
fun VeloraAvatarBadge(
    avatarId: String,
    vipTier: VipTier,
    size: Dp = 42.dp,
    onClick: (() -> Unit)? = null
) {
    val option = AvatarOption.fromId(avatarId)
    val frameColor = vipColor(vipTier)
    val bgBrush = when (option) {
        AvatarOption.CROWN -> Brush.linearGradient(listOf(Color(0xFF283D18), Color(0xFF0E1B11)))
        AvatarOption.EMERALD -> Brush.linearGradient(listOf(Color(0xFF0B4223), Color(0xFF061B11)))
        AvatarOption.CYBER -> Brush.linearGradient(listOf(Color(0xFF15324D), Color(0xFF0B1626)))
        AvatarOption.PHOENIX -> Brush.linearGradient(listOf(Color(0xFF472C0C), Color(0xFF1D1307)))
        AvatarOption.NOVA -> Brush.linearGradient(listOf(Color(0xFF331B4A), Color(0xFF140B1F)))
        AvatarOption.DRAGON -> Brush.linearGradient(listOf(Color(0xFF0E3C37), Color(0xFF081B18)))
        AvatarOption.TITAN -> Brush.linearGradient(listOf(Color(0xFF2A3B0B), Color(0xFF121A05)))
        AvatarOption.MYSTIC -> Brush.linearGradient(listOf(Color(0xFF46182B), Color(0xFF1B0912)))
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier.size(size)
                }
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(bgBrush)
                .border(2.dp, frameColor, CircleShape)
        ) {
            Text(
                text = option.glyph,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = (size.value * 0.34f).sp,
                    color = VeloraWhite
                )
            )
        }
    }
}

@Composable
fun VipBadgeChip(tier: VipTier, modifier: Modifier = Modifier) {
    val color = vipColor(tier)
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = tier.displayName.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun VeloraTopHeader(
    appTitle: String,
    balance: Long,
    unreadNotifications: Int,
    avatarId: String,
    vipTier: VipTier,
    isAdmin: Boolean,
    showMenuButton: Boolean,
    onMenuClick: () -> Unit,
    onWalletClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAdminClick: () -> Unit
) {
    val animatedBalance by animateIntAsState(
        targetValue = balance.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "balanceCounter"
    )
    Surface(
        color = VeloraBgSecondary.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, VeloraSurfaceOutline.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showMenuButton) {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.testTag("nav_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Open navigation menu",
                            tint = VeloraWhite
                        )
                    }
                }
                VeloraCrownLogo(size = 28.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = appTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = VeloraWhite,
                        letterSpacing = 1.4.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onWalletClick,
                    shape = RoundedCornerShape(99.dp),
                    color = VeloraCardBg,
                    border = BorderStroke(1.dp, VeloraNeonGreen.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("header_balance_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        VeloraCoinIcon(size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = formatCoins(animatedBalance.toLong()),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = VeloraNeonGreen,
                                fontSize = 13.sp
                            )
                        )
                    }
                }

                if (isAdmin) {
                    IconButton(
                        onClick = onAdminClick,
                        modifier = Modifier.testTag("header_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Admin Dashboard",
                            tint = VeloraGold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("header_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifications > 0) {
                                Badge(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain) {
                                    Text(
                                        text = if (unreadNotifications > 9) "9+" else unreadNotifications.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = VeloraWhite,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                VeloraAvatarBadge(
                    avatarId = avatarId,
                    vipTier = vipTier,
                    size = 34.dp,
                    onClick = onProfileClick
                )
            }
        }
    }
}

@Composable
fun GameArtworkCanvas(gameSlug: String, modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "artPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "pulseVal"
    )
    val palette = when (gameSlug) {
        "slots" -> listOf(Color(0xFF1A3A10), Color(0xFF0C1A0B), VeloraNeonGreen)
        "crash" -> listOf(Color(0xFF10303D), Color(0xFF08141B), VeloraInfoCyan)
        "roulette" -> listOf(Color(0xFF3B1522), Color(0xFF160910), VeloraGold)
        "blackjack" -> listOf(Color(0xFF103526), Color(0xFF081812), VeloraPrimaryGreen)
        "video_poker" -> listOf(Color(0xFF281946), Color(0xFF110A1F), VeloraPurpleAccent)
        else -> listOf(Color(0xFF1E3219), Color(0xFF0A140A), VeloraNeonGreen)
    }

    Canvas(modifier = modifier) {
        drawRoundRect(
            brush = Brush.linearGradient(listOf(palette[0], palette[1])),
            cornerRadius = CornerRadius(24f, 24f)
        )
        val w = size.width
        val h = size.height
        val accent = palette[2]

        drawCircle(
            brush = Brush.radialGradient(
                listOf(accent.copy(alpha = 0.30f * pulse), Color.Transparent),
                center = Offset(w * 0.72f, h * 0.35f),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(w * 0.72f, h * 0.35f)
        )

        when (gameSlug) {
            "slots" -> {
                val reelW = w * 0.22f
                val reelH = h * 0.52f
                val top = h * 0.24f
                listOf(0.14f, 0.39f, 0.64f).forEachIndexed { idx, xFrac ->
                    drawRoundRect(
                        color = Color(0xFF070D09),
                        topLeft = Offset(w * xFrac, top),
                        size = Size(reelW, reelH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = if (idx == 1) VeloraGold else VeloraNeonGreen.copy(alpha = 0.7f),
                        topLeft = Offset(w * xFrac, top),
                        size = Size(reelW, reelH),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = if (idx == 1) VeloraGold else VeloraNeonGreen,
                        radius = reelW * 0.24f,
                        center = Offset(w * xFrac + reelW / 2f, top + reelH / 2f)
                    )
                }
            }
            "crash" -> {
                val path = Path().apply {
                    moveTo(w * 0.12f, h * 0.78f)
                    quadraticTo(w * 0.52f, h * 0.70f, w * 0.82f, h * 0.22f)
                }
                drawPath(path, color = VeloraNeonGreen, style = Stroke(width = 6f, cap = StrokeCap.Round))
                drawCircle(color = VeloraGold, radius = 10f, center = Offset(w * 0.82f, h * 0.22f))
                drawLine(
                    color = VeloraTextSecondary.copy(alpha = 0.35f),
                    start = Offset(w * 0.12f, h * 0.78f),
                    end = Offset(w * 0.88f, h * 0.78f),
                    strokeWidth = 2f
                )
            }
            "roulette" -> {
                val c = Offset(w * 0.5f, h * 0.5f)
                val r = minOf(w, h) * 0.34f
                drawCircle(color = Color(0xFF210B11), radius = r, center = c)
                drawCircle(color = VeloraGold, radius = r, center = c, style = Stroke(width = 5f))
                drawCircle(color = VeloraNeonGreen, radius = r * 0.62f, center = c, style = Stroke(width = 3f))
                drawCircle(color = VeloraGold, radius = r * 0.20f, center = c)
            }
            "blackjack" -> {
                drawRoundRect(
                    color = Color(0xFF15251D),
                    topLeft = Offset(w * 0.26f, h * 0.22f),
                    size = Size(w * 0.28f, h * 0.56f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = VeloraGold,
                    topLeft = Offset(w * 0.26f, h * 0.22f),
                    size = Size(w * 0.28f, h * 0.56f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 3f)
                )
                drawRoundRect(
                    color = Color(0xFF0E1B14),
                    topLeft = Offset(w * 0.44f, h * 0.28f),
                    size = Size(w * 0.28f, h * 0.56f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = VeloraNeonGreen,
                    topLeft = Offset(w * 0.44f, h * 0.28f),
                    size = Size(w * 0.28f, h * 0.56f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 3f)
                )
            }
            "video_poker" -> {
                listOf(0.16f, 0.36f, 0.56f).forEachIndexed { i, xF ->
                    drawRoundRect(
                        color = Color(0xFF141126),
                        topLeft = Offset(w * xF, h * (0.24f + i * 0.04f)),
                        size = Size(w * 0.24f, h * 0.48f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = if (i == 2) VeloraGold else VeloraPurpleAccent,
                        topLeft = Offset(w * xF, h * (0.24f + i * 0.04f)),
                        size = Size(w * 0.24f, h * 0.48f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 2.5f)
                    )
                }
            }
            else -> {
                val boxSize = minOf(w, h) * 0.34f
                drawRoundRect(
                    color = VeloraCardElevated,
                    topLeft = Offset(w * 0.24f, h * 0.30f),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    color = VeloraNeonGreen,
                    topLeft = Offset(w * 0.24f, h * 0.30f),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(16f, 16f),
                    style = Stroke(width = 3f)
                )
                drawRoundRect(
                    color = VeloraCardElevated,
                    topLeft = Offset(w * 0.48f, h * 0.38f),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    color = VeloraGold,
                    topLeft = Offset(w * 0.48f, h * 0.38f),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(16f, 16f),
                    style = Stroke(width = 3f)
                )
                drawCircle(color = VeloraNeonGreen, radius = 6f, center = Offset(w * 0.24f + boxSize / 2f, h * 0.30f + boxSize / 2f))
                drawCircle(color = VeloraGold, radius = 6f, center = Offset(w * 0.48f + boxSize / 2f, h * 0.38f + boxSize / 2f))
            }
        }
    }
}

@Composable
fun VeloraSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite)
        )
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                color = Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(color = VeloraNeonGreen),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
fun VeloraCard(
    modifier: Modifier = Modifier,
    borderColor: Color = VeloraSurfaceOutline,
    containerColor: Color = VeloraCardBg,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = modifier
        ) {
            content()
        }
    } else {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = modifier
        ) {
            content()
        }
    }
}
