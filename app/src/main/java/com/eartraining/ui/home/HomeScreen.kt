package com.eartraining.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.R
import com.eartraining.domain.GameProgress
import com.eartraining.domain.SessionSummary
import com.eartraining.ui.components.AnimatedFlameBadge
import com.eartraining.ui.components.AnimatedGemBadge
import com.eartraining.ui.components.AnimatedHeartBadge
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.HudStatPill
import com.eartraining.ui.components.PrecisionProgressRing
import com.eartraining.ui.theme.EarTheme
import kotlin.math.roundToInt

/**
 * Redesigned Home / Journey Map screen (v3).
 *
 * Signature features:
 * - Animated HUD row (waving flame, faceted gem, double-beating heart, gradient goal ring)
 * - Unit 1 gradient banner with tactile 5.dp lip and embedded PrecisionProgressRing
 * - Curved cubic-Bezier SVG-equivalent spline connecting all nodes in the zigzag
 * - 3D path nodes (6.dp lip) with pulsing radar halo & rotating orbit arc on the active node
 */
@Composable
fun HomeScreen(
    lastSession: SessionSummary?,
    progress: GameProgress,
    onStartLevel: (JourneyLevel) -> Unit,
    onSheetVisibilityChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var selectedLevel by remember { mutableStateOf<JourneyLevel?>(null) }

    DisposableEffect(Unit) {
        onDispose { onSheetVisibilityChange(false) }
    }

    val unit1 = journeyChapters.first()
    val unit1Levels = unit1.levels
    val completedCount = progress.completedLessons.coerceIn(0, journeyLevels.size)
    val unit1Done = unit1Levels.count { it.available && it.index < completedCount }
    val unit1Pct = if (unit1Levels.isEmpty()) 0 else (unit1Done * 100) / unit1Levels.size
    val currentIndex = journeyLevels
        .firstOrNull { it.available && it.index >= completedCount }
        ?.index ?: -1
    val dailyPct = (progress.dailyFraction * 100).roundToInt()

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("journey_map"),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen"),
            contentPadding = PaddingValues(
                start = spacing.md,
                end = spacing.md,
                top = spacing.xs,
                bottom = 112.dp,
            ),
        ) {
            // Animated HUD row
            item(key = "hud") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = spacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HudStatPill {
                        AnimatedFlameBadge(size = 19.dp)
                        Text(
                            text = "${progress.streak}",
                            style = typography.monoBadge,
                            color = colors.textPrimary,
                        )
                    }
                    HudStatPill(
                        enableSweep = true,
                        modifier = Modifier.semantics { contentDescription = "${progress.xp} XP" },
                    ) {
                        AnimatedGemBadge(size = 19.dp)
                        Text(
                            text = "${progress.xp}",
                            style = typography.monoBadge,
                            color = colors.textPrimary,
                        )
                    }
                    HudStatPill {
                        AnimatedHeartBadge(size = 19.dp)
                        Text(
                            text = "${progress.hearts}",
                            style = typography.monoBadge,
                            color = colors.textPrimary,
                        )
                    }
                    HudStatPill {
                        PrecisionProgressRing(
                            progress = progress.dailyFraction,
                            size = 24.dp,
                            strokeWidth = 2.8.dp,
                        )
                        Text(
                            text = "$dailyPct%",
                            style = typography.monoBadge,
                            color = if (dailyPct >= 100) colors.accentSage else colors.textSecondary,
                        )
                    }
                }
            }

            // Unit 1 Banner with 5.dp lip & embedded PrecisionProgressRing
            item(key = "unit_banner") {
                val bannerShape = RoundedCornerShape(24.dp)
                Box(modifier = Modifier.fillMaxWidth().testTag("journey_progress")) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(top = 5.dp)
                            .clip(bannerShape)
                            .background(colors.unitBannerLip),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 5.dp)
                            .clip(bannerShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(colors.unitBannerStart, colors.unitBannerEnd),
                                )
                            )
                            .padding(horizontal = spacing.md, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${unit1.section} · INTERVALS",
                                style = typography.monoBadge.copy(fontSize = 10.sp),
                                color = Color(0xFFF4F7FC).copy(alpha = 0.85f),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = unit1.title,
                                style = typography.titleLarge.copy(fontSize = 24.sp),
                                color = Color(0xFFF4F7FC),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "$unit1Done/${unit1Levels.size} lessons completed",
                                style = typography.bodyMedium.copy(fontSize = 12.sp),
                                color = Color(0xFFF4F7FC).copy(alpha = 0.85f),
                            )
                        }
                        PrecisionProgressRing(
                            progress = unit1Pct / 100f,
                            size = 58.dp,
                            strokeWidth = 5.dp,
                            trackColor = Color(0xFF0C1829).copy(alpha = 0.28f),
                        ) {
                            Text(
                                text = "$unit1Pct%",
                                style = typography.monoBadge,
                                color = Color(0xFFF4F7FC),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(spacing.lg))
            }

            // Connected curved winding path
            item(key = "winding_path") {
                WindingUnitPath(
                    levels = unit1Levels,
                    completedCount = completedCount,
                    currentIndex = currentIndex,
                    onNodeClick = { level ->
                        selectedLevel = level
                        onSheetVisibilityChange(true)
                    },
                    onPlayLevel = onStartLevel,
                )
            }

            // Upcoming unit teaser cards
            journeyChapters.drop(1).forEach { chapter ->
                item(key = "upcoming_${chapter.index}") {
                    Spacer(Modifier.height(spacing.sm))
                    val cardShape = RoundedCornerShape(20.dp)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = 4.dp)
                                .clip(cardShape)
                                .background(Color(0xFF0A0E16).copy(alpha = if (colors.isDark) 0.55f else 0.16f)),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                                .clip(cardShape)
                                .background(colors.surface1)
                                .padding(spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surface3),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_lock),
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${chapter.section} · COMING SOON",
                                    style = typography.monoBadge.copy(fontSize = 10.sp),
                                    color = colors.accentViolet,
                                )
                                Text(
                                    text = chapter.title,
                                    style = typography.titleMedium,
                                    color = colors.textPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom level popover sheet
        selectedLevel?.let { level ->
            val completed = level.available && level.index < completedCount
            val unlocked = level.available && (completed || level.index == currentIndex)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF070B12).copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        selectedLevel = null
                        onSheetVisibilityChange(false)
                    },
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(colors.surface1)
                    .padding(horizontal = spacing.lg, vertical = spacing.md)
                    .testTag("level_sheet"),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.hairline),
                )
                Spacer(Modifier.height(spacing.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.accentAmber),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(nodeIconFor(level)),
                            contentDescription = null,
                            tint = colors.onAccentAmber,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "LEVEL ${level.index + 1}",
                            style = typography.monoBadge.copy(fontSize = 10.sp),
                            color = colors.accentAmber,
                        )
                        Text(
                            text = "${level.title} — ${level.skill}",
                            style = typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "${level.exerciseCount} questions",
                            style = typography.bodyMedium.copy(fontSize = 12.sp),
                            color = colors.textSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(spacing.md))
                ChunkyButton(
                    label = when {
                        !level.available -> "Soon"
                        completed -> "Replay"
                        unlocked -> "Start"
                        else -> "Locked"
                    },
                    onClick = {
                        selectedLevel = null
                        onSheetVisibilityChange(false)
                        onStartLevel(level)
                    },
                    enabled = unlocked,
                    containerColor = colors.accentAmber,
                    contentColor = colors.onAccentAmber,
                    lipColor = colors.accentAmberLip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("level_sheet_start"),
                )
                Spacer(Modifier.height(spacing.xs))
            }
        }
    }
}

@Composable
private fun WindingUnitPath(
    levels: List<JourneyLevel>,
    completedCount: Int,
    currentIndex: Int,
    onNodeClick: (JourneyLevel) -> Unit,
    onPlayLevel: (JourneyLevel) -> Unit,
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val reducedMotion = EarTheme.reducedMotion

    val xOffsetsDp = listOf(0.dp, (-64).dp, 64.dp, (-46).dp, 0.dp)
    val rowSpacingDp = 112.dp
    val topPaddingDp = 42.dp
    val nodeWidthDp = 72.dp
    val nodeHeightDp = 66.dp
    val totalHeightDp = topPaddingDp + rowSpacingDp * (levels.size - 1).coerceAtLeast(0) + 104.dp

    val infinite = rememberInfiniteTransition(label = "pathNode")
    val haloProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing)),
        label = "halo",
    )
    val orbitDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "orbit",
    )
    val breathScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.055f,
        animationSpec = infiniteRepeatable(
            tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    val pathObject = remember { Path() }
    val dashedEffect = remember { PathEffect.dashPathEffect(floatArrayOf(18f, 20f), 0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(totalHeightDp),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Curved cubic-Bezier spline connecting all nodes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            for (i in 0 until levels.size - 1) {
                val x1 = cx + xOffsetsDp.getOrElse(i) { 0.dp }.toPx()
                val y1 = (topPaddingDp + rowSpacingDp * i + nodeHeightDp / 2).toPx()
                val x2 = cx + xOffsetsDp.getOrElse(i + 1) { 0.dp }.toPx()
                val y2 = (topPaddingDp + rowSpacingDp * (i + 1) + nodeHeightDp / 2).toPx()
                val midY = (y1 + y2) / 2f
                val done = levels[i].index < completedCount

                pathObject.reset()
                pathObject.moveTo(x1, y1)
                pathObject.cubicTo(x1, midY, x2, midY, x2, y2)

                drawPath(
                    path = pathObject,
                    color = if (done) colors.accentSage else colors.hairline,
                    style = Stroke(
                        width = if (done) 5.dp.toPx() else 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = if (done) null else dashedEffect,
                    ),
                )
            }
        }

        // Individual 3D path nodes
        levels.forEachIndexed { idx, level ->
            val xOff = xOffsetsDp.getOrElse(idx) { 0.dp }
            val yPos = topPaddingDp + rowSpacingDp * idx
            val isDone = level.available && level.index < completedCount
            val isActive = level.available && level.index == currentIndex
            val isBoss = level.kind == JourneyLevelKind.Boss

            val faceColor = when {
                isDone -> colors.accentSage
                isActive -> colors.accentAmber
                isBoss -> colors.accentViolet
                else -> colors.surface3
            }
            val lipColor = when {
                isDone -> colors.accentSageLip
                isActive -> colors.accentAmberLip
                isBoss -> colors.accentVioletLip
                else -> colors.hairline
            }
            val iconTint = when {
                isDone -> colors.onAccentSage
                isActive -> colors.onAccentAmber
                isBoss -> Color(0xFFF5F2FF)
                else -> colors.textMuted
            }

            Column(
                modifier = Modifier
                    .offset(x = xOff, y = yPos - 26.dp)
                    .width(96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surface2)
                            .border(1.dp, colors.accentAmber.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .clickable { onPlayLevel(level) }
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                            .testTag("start_session"),
                    ) {
                        Text(
                            text = "PLAY",
                            style = typography.labelSmall.copy(fontSize = 10.sp),
                            color = colors.accentAmber,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                } else {
                    Spacer(Modifier.height(26.dp))
                }

                Box(
                    modifier = Modifier
                        .size(width = nodeWidthDp, height = nodeHeightDp + 6.dp)
                        .testTag("level_${level.index}")
                        .graphicsLayer {
                            if (isActive && !reducedMotion) {
                                scaleX = breathScale
                                scaleY = breathScale
                            }
                        }
                        .clickable(
                            enabled = level.available || isBoss,
                            role = Role.Button,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onNodeClick(level) },
                    contentAlignment = Alignment.TopCenter,
                ) {
                    if (isActive && !reducedMotion) {
                        Canvas(modifier = Modifier.size(96.dp).offset(y = (-12).dp)) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            // Pulsing radar halo
                            val haloScale = 0.85f + haloProgress * 0.45f
                            val haloAlpha = (1f - haloProgress).coerceAtLeast(0f) * 0.55f
                            drawCircle(
                                color = colors.accentAmber.copy(alpha = haloAlpha),
                                radius = (size.minDimension * 0.42f) * haloScale,
                                center = center,
                                style = Stroke(width = 2.5.dp.toPx()),
                            )
                            // Rotating dashed orbit arc
                            rotate(degrees = orbitDeg, pivot = center) {
                                drawArc(
                                    color = colors.accentAmber.copy(alpha = 0.65f),
                                    startAngle = 0f,
                                    sweepAngle = 52f,
                                    useCenter = false,
                                    topLeft = Offset(center.x - 42.dp.toPx(), center.y - 42.dp.toPx()),
                                    size = androidx.compose.ui.geometry.Size(84.dp.toPx(), 84.dp.toPx()),
                                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                        }
                    }

                    // 6.dp solid 3D bottom lip
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(0, 6.dp.roundToPx()) }
                            .size(width = nodeWidthDp, height = nodeHeightDp)
                            .clip(CircleShape)
                            .background(lipColor),
                    )
                    // Raised circular node face
                    Box(
                        modifier = Modifier
                            .size(width = nodeWidthDp, height = nodeHeightDp)
                            .clip(CircleShape)
                            .background(faceColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(if (isDone) R.drawable.ic_star else nodeIconFor(level)),
                            contentDescription = level.title,
                            tint = iconTint,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = level.title,
                    style = typography.labelSmall,
                    color = if (isActive) colors.textPrimary else colors.textSecondary,
                )
            }
        }
    }
}

private fun nodeIconFor(level: JourneyLevel): Int = when {
    level.kind == JourneyLevelKind.Boss -> R.drawable.ic_trophy
    level.index == 0 -> R.drawable.ic_waves
    level.index == 1 -> R.drawable.ic_note
    level.index == 2 -> R.drawable.ic_target
    level.index == 3 -> R.drawable.ic_spark
    else -> R.drawable.ic_target
}
