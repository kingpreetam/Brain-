package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.GameMode
import com.example.domain.model.VisualShape
import com.example.domain.model.VisualTile
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSpark
import com.example.ui.theme.LocalGamePalette
import com.example.ui.theme.ModeWordColor
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VividCoral
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val TilePaletteColors = listOf(
    ElectricCyan,
    VividCoral,
    SolarAmber,
    EmeraldSpark,
    RoyalViolet,
    ModeWordColor
)

@Composable
fun GameGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalGamePalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
        // Subtle glowing ambient orb accents
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.primaryAccent.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.12f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.88f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.secondaryAccent.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.82f),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.12f, size.height * 0.82f)
            )
        }
        content()
    }
}

@Composable
fun AnimatedBrainHero(
    size: Dp = 140.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "brain_hero")
    val pulse by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )
    val palette = LocalGamePalette.current

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.primaryAccent.copy(alpha = 0.35f),
                        palette.secondaryAccent.copy(alpha = 0.12f),
                        Color.Transparent
                    )
                ),
                radius = r * pulse
            )
            rotate(orbitAngle) {
                drawCircle(
                    color = palette.primaryAccent.copy(alpha = 0.4f),
                    radius = r * 0.9f,
                    style = Stroke(width = 2.5f)
                )
                drawCircle(
                    color = SolarAmber,
                    radius = 6f,
                    center = Offset(center.x + r * 0.9f, center.y)
                )
                drawCircle(
                    color = VividCoral,
                    radius = 5f,
                    center = Offset(center.x - r * 0.9f, center.y)
                )
            }
        }
        Image(
            painter = painterResource(id = R.drawable.img_brain_mascot_1796917679785),
            contentDescription = "Brain Battle glowing brain mascot",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.78f)
                .scale(pulse)
                .clip(CircleShape)
                .border(2.dp, palette.primaryAccent.copy(alpha = 0.7f), CircleShape)
        )
    }
}

@Composable
fun AvatarBadge(
    avatarId: String,
    size: Dp = 48.dp,
    badgeId: String = "badge_rookie",
    modifier: Modifier = Modifier
) {
    val (icon, bgColors) = when (avatarId) {
        "avatar_owl" -> Icons.Filled.Visibility to listOf(RoyalViolet, ElectricCyan)
        "avatar_rocket" -> Icons.Filled.RocketLaunch to listOf(VividCoral, SolarAmber)
        "avatar_crown" -> Icons.Filled.EmojiEvents to listOf(SolarAmber, Color(0xFFFF6D00))
        "avatar_prism" -> Icons.Filled.Diamond to listOf(EmeraldSpark, ElectricCyan)
        else -> Icons.Filled.Bolt to listOf(ElectricCyan, RoyalViolet)
    }
    val ringColor = when (badgeId) {
        "badge_diamond" -> ElectricCyan
        "badge_legend" -> CoinGold
        else -> Color.White.copy(alpha = 0.4f)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(bgColors))
            .border(2.5.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Player avatar",
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

fun modeIcon(mode: GameMode): ImageVector = when (mode) {
    GameMode.LOGIC -> Icons.Filled.Psychology
    GameMode.MATH -> Icons.Filled.Calculate
    GameMode.MEMORY -> Icons.Filled.Memory
    GameMode.OBSERVATION -> Icons.Filled.FilterCenterFocus
    GameMode.SPEED -> Icons.Filled.Timer
    GameMode.ODD_ONE_OUT -> Icons.Filled.GridView
    GameMode.WORD -> Icons.Filled.Spellcheck
    GameMode.PATTERN -> Icons.Filled.Extension
}

@Composable
fun CoinPill(
    coins: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = CoinGold.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.55f)),
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "Brain Coins",
                tint = CoinGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun StreakPill(streak: Int, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = VividCoral.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, VividCoral.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = "Daily streak",
                tint = VividCoral,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = "${streak}d",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Box(modifier = Modifier.weight(1f)) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun PrimaryGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    gradientColors: List<Color> = listOf(ElectricCyan, RoyalViolet)
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
        ),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.height(54.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (enabled) Brush.horizontalGradient(gradientColors)
                    else Brush.horizontalGradient(listOf(Color.Gray.copy(0.45f), Color.Gray.copy(0.35f)))
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Custom vector Canvas tile renderer for Observation, Odd One Out, and Pattern Master puzzles.
 */
@Composable
fun VisualTileGraphic(
    tile: VisualTile,
    modifier: Modifier = Modifier
) {
    val color = TilePaletteColors[tile.colorIndex.mod(TilePaletteColors.size)]
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val minDim = size.minDimension
            val radius = minDim * 0.42f
            val stroke = Stroke(width = (minDim * 0.08f).coerceIn(3f, 7f))

            rotate(tile.rotationDegrees) {
                when (tile.shape) {
                    VisualShape.CIRCLE -> {
                        if (tile.filled) {
                            drawCircle(color = color, radius = radius)
                        } else {
                            drawCircle(color = color, radius = radius, style = stroke)
                        }
                    }
                    VisualShape.SQUARE -> {
                        val side = radius * 1.65f
                        val tl = Offset(center.x - side / 2f, center.y - side / 2f)
                        if (tile.filled) {
                            drawRect(color = color, topLeft = tl, size = Size(side, side))
                        } else {
                            drawRect(color = color, topLeft = tl, size = Size(side, side), style = stroke)
                        }
                    }
                    VisualShape.TRIANGLE -> {
                        val path = polygonPath(center, radius * 1.1f, 3, -90f)
                        if (tile.filled) drawPath(path, color) else drawPath(path, color, style = stroke)
                    }
                    VisualShape.DIAMOND -> {
                        val path = polygonPath(center, radius * 1.1f, 4, -90f)
                        if (tile.filled) drawPath(path, color) else drawPath(path, color, style = stroke)
                    }
                    VisualShape.PENTAGON -> {
                        val path = polygonPath(center, radius * 1.05f, 5, -90f)
                        if (tile.filled) drawPath(path, color) else drawPath(path, color, style = stroke)
                    }
                    VisualShape.HEXAGON -> {
                        val path = polygonPath(center, radius * 1.05f, 6, -30f)
                        if (tile.filled) drawPath(path, color) else drawPath(path, color, style = stroke)
                    }
                    VisualShape.STAR -> {
                        val path = starPath(center, radius * 1.12f, radius * 0.48f, 5)
                        if (tile.filled) drawPath(path, color) else drawPath(path, color, style = stroke)
                    }
                    VisualShape.CROSS -> {
                        val arm = radius * 1.7f
                        val thick = radius * 0.52f
                        if (tile.filled) {
                            drawRect(color, Offset(center.x - arm / 2f, center.y - thick / 2f), Size(arm, thick))
                            drawRect(color, Offset(center.x - thick / 2f, center.y - arm / 2f), Size(thick, arm))
                        } else {
                            drawRect(color, Offset(center.x - arm / 2f, center.y - thick / 2f), Size(arm, thick), style = stroke)
                            drawRect(color, Offset(center.x - thick / 2f, center.y - arm / 2f), Size(thick, arm), style = stroke)
                        }
                    }
                }
            }

            if (tile.dots > 0) {
                val dotRadius = (minDim * 0.065f).coerceIn(3f, 6f)
                val ringRadius = radius * 0.45f
                for (i in 0 until tile.dots) {
                    val angle = (2 * PI * i / tile.dots) - PI / 2
                    val cx = if (tile.dots == 1) center.x else center.x + (cos(angle) * ringRadius).toFloat()
                    val cy = if (tile.dots == 1) center.y else center.y + (sin(angle) * ringRadius).toFloat()
                    drawCircle(color = Color.White, radius = dotRadius, center = Offset(cx, cy))
                }
            }
        }

        if (tile.label.isNotEmpty()) {
            Text(
                text = tile.label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontSize = if (tile.label.length > 2) 13.sp else 18.sp
                ),
                fontWeight = FontWeight.ExtraBold,
                color = if (tile.filled) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun polygonPath(center: Offset, radius: Float, sides: Int, startAngleDeg: Float): Path {
    val path = Path()
    for (i in 0 until sides) {
        val rad = (startAngleDeg + (360f / sides) * i) * PI / 180.0
        val x = center.x + (radius * cos(rad)).toFloat()
        val y = center.y + (radius * sin(rad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun starPath(center: Offset, outerRadius: Float, innerRadius: Float, points: Int): Path {
    val path = Path()
    val step = PI / points
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = i * step - PI / 2
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Composable
fun AchievementUnlockBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SolarAmber,
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onDismiss)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Achievement unlocked",
                tint = Color(0xFF1A1040)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF1A1040),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
