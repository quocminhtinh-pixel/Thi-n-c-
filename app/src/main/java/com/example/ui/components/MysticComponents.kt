package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LifeDomain
import com.example.esoteric.DrawnTarotCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoCardElevated
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseCarnelian
import kotlin.random.Random

@Composable
fun CelestialBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(ObsidianNight, Color(0xFF0E1122), ObsidianVoid)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NebulaViolet.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.width * 0.7f
            ),
            radius = size.width * 0.7f,
            center = Offset(size.width * 0.85f, size.height * 0.08f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AntiqueGold.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.35f),
                radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.15f, size.height * 0.35f)
        )
        val rng = Random(42)
        repeat(42) {
            val x = rng.nextFloat() * size.width
            val y = rng.nextFloat() * size.height
            val r = rng.nextFloat() * 1.8f + 0.6f
            val alpha = rng.nextFloat() * 0.38f + 0.1f
            drawCircle(
                color = if (it % 5 == 0) ChampagneGold.copy(alpha = alpha) else Color.White.copy(alpha = alpha),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun MysticCard(
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = if (highlight) {
        Brush.linearGradient(listOf(AntiqueGold.copy(alpha = 0.75f), NebulaViolet.copy(alpha = 0.4f)))
    } else {
        Brush.linearGradient(listOf(AntiqueGold.copy(alpha = 0.25f), Color.White.copy(alpha = 0.07f)))
    }
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.medium,
        color = if (highlight) IndigoCardElevated.copy(alpha = 0.94f) else IndigoCard.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, borderBrush),
        tonalElevation = if (highlight) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SectionHeading(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(AntiqueGold)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ChampagneGold
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = DimText,
                modifier = Modifier.padding(start = 14.dp)
            )
        }
    }
}

@Composable
fun DomainSelectorRow(
    selected: LifeDomain,
    onSelect: (LifeDomain) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LifeDomain.entries.forEach { domain ->
            FilterChip(
                selected = selected == domain,
                onClick = { onSelect(domain) },
                label = {
                    Text(
                        text = domain.shortVi,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AntiqueGold.copy(alpha = 0.22f),
                    selectedLabelColor = ChampagneGold,
                    containerColor = IndigoCard.copy(alpha = 0.8f),
                    labelColor = MistText
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected == domain,
                    selectedBorderColor = AntiqueGold.copy(alpha = 0.8f),
                    borderColor = Color.White.copy(alpha = 0.12f)
                ),
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }
    }
}

@Composable
fun LocalArtworkImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun GoldTagChip(
    text: String,
    accent: Color = AntiqueGold,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TarotFlipCard(
    drawn: DrawnTarotCard,
    revealed: Boolean,
    onToggleReveal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "tarot_flip"
    )
    val showFront = rotation > 90f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = drawn.positionLabel,
            style = MaterialTheme.typography.labelMedium,
            color = AntiqueGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.64f)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable(onClick = onToggleReveal),
            shape = RoundedCornerShape(14.dp),
            color = IndigoCardElevated,
            border = BorderStroke(
                width = 1.2.dp,
                color = if (showFront) {
                    if (drawn.reversed) RoseCarnelian.copy(alpha = 0.7f) else AntiqueGold
                } else AntiqueGold.copy(alpha = 0.55f)
            )
        ) {
            if (!showFront) {
                Box(Modifier.fillMaxSize()) {
                    LocalArtworkImage(
                        resId = R.drawable.img_tarot_card_back,
                        contentDescription = "Lá bài Tarot úp",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(ObsidianVoid.copy(alpha = 0.72f))
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Chạm lật", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1E223B), ObsidianVoid)
                            )
                        )
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(drawn.card.code, style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                        Text(
                            text = if (drawn.reversed) "Ngược" else "Xuôi",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (drawn.reversed) RoseCarnelian else JadeEmerald
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = drawn.card.suit.symbol,
                            fontSize = 30.sp,
                            color = ChampagneGold,
                            modifier = if (drawn.reversed) Modifier.graphicsLayer { rotationZ = 180f } else Modifier
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = drawn.card.nameVi,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = drawn.card.nameEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = DimText,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = drawn.card.element,
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaViolet
                    )
                }
            }
        }
    }
}

@Composable
fun HexagramCanvasView(
    bitsBottomToTop: String,
    movingLines: List<Int> = emptyList(),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val lineCount = 6
        val spacing = size.height / (lineCount + 0.6f)
        val stroke = (spacing * 0.42f).coerceAtLeast(4f)
        val gap = size.width * 0.16f

        for (i in 0 until 6) {
            val y = size.height - spacing * (i + 0.8f)
            val isYang = bitsBottomToTop.getOrNull(i) == '1'
            val isMoving = (i + 1) in movingLines
            val color = if (isMoving) RoseCarnelian else AntiqueGold

            if (isYang) {
                drawLine(
                    color = color,
                    start = Offset(stroke / 2, y),
                    end = Offset(size.width - stroke / 2, y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            } else {
                val segEnd = (size.width - gap) / 2f
                drawLine(
                    color = color,
                    start = Offset(stroke / 2, y),
                    end = Offset(segEnd, y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(size.width - segEnd, y),
                    end = Offset(size.width - stroke / 2, y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
