package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DayPrayerSummary
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimeEntry
import com.example.i18n.LocalNoorStrings
import com.example.ui.theme.AmiriFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun ArabicTextBlock(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontSizeSp: Int = 24,
    textAlign: TextAlign = TextAlign.Center
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier.fillMaxWidth(),
            fontFamily = AmiriFontFamily,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.65f).sp,
            color = color,
            textAlign = textAlign
        )
    }
}

fun prayerIcon(prayer: PrayerName): ImageVector = when (prayer) {
    PrayerName.FAJR -> Icons.Rounded.WbTwilight
    PrayerName.SUNRISE -> Icons.Rounded.LightMode
    PrayerName.DHUHR -> Icons.Rounded.WbSunny
    PrayerName.ASR -> Icons.Rounded.WbSunny
    PrayerName.MAGHRIB -> Icons.Rounded.WbTwilight
    PrayerName.ISHA -> Icons.Rounded.Bedtime
}

@Composable
fun PrayerProgressRing(
    completed: Int,
    total: Int = 5,
    isMenstruation: Boolean,
    size: Dp = 68.dp,
    modifier: Modifier = Modifier
) {
    val progressTarget = if (isMenstruation) 1f else (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
        label = "prayer_progress"
    )
    val activeColor = if (isMenstruation) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val trackColor = if (isMenstruation) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 6.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${if (isMenstruation) total else completed}/$total",
                style = MaterialTheme.typography.titleMedium,
                color = activeColor,
                fontWeight = FontWeight.Bold
            )
            if (isMenstruation) {
                Text(
                    text = "хайд",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun MenstruationPauseBanner(
    isMenstruation: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalNoorStrings.current
    val bg by animateColorAsState(
        targetValue = if (isMenstruation) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceContainer,
        label = "haid_banner_bg"
    )
    val border by animateColorAsState(
        targetValue = if (isMenstruation) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outlineVariant,
        label = "haid_banner_border"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("menstruation_toggle_card"),
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isMenstruation) MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Spa,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMenstruation) s.haidBannerActiveTitle else s.haidBannerIdleTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isMenstruation) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isMenstruation) s.haidBannerActiveDesc else s.haidBannerIdleDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isMenstruation) {
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = isMenstruation,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("menstruation_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
                    checkedTrackColor = MaterialTheme.colorScheme.secondary
                )
            )
        }
    }
}

@Composable
fun PrayerCheckRow(
    entry: PrayerTimeEntry,
    isCompleted: Boolean,
    isMenstruation: Boolean,
    isNext: Boolean,
    reminderEnabled: Boolean? = null,
    onToggleCompleted: () -> Unit,
    onToggleReminder: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalNoorStrings.current
    val effectivelyDone = entry.prayer.isObligatory && (isCompleted || isMenstruation)
    val rowBg by animateColorAsState(
        targetValue = when {
            isNext && !isMenstruation -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            isMenstruation && entry.prayer.isObligatory -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            effectivelyDone -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else -> Color.Transparent
        },
        label = "prayer_row_bg"
    )
    val circleColor by animateColorAsState(
        targetValue = when {
            isMenstruation && entry.prayer.isObligatory -> MaterialTheme.colorScheme.secondary
            effectivelyDone -> MaterialTheme.colorScheme.primary
            else -> Color.Transparent
        },
        label = "prayer_circle_bg"
    )
    val borderColor = when {
        isMenstruation && entry.prayer.isObligatory -> MaterialTheme.colorScheme.secondary
        effectivelyDone -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(rowBg)
            .then(
                if (entry.prayer.isObligatory) {
                    Modifier.clickable(onClick = onToggleCompleted)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("prayer_row_${entry.prayer.key}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (entry.prayer.isObligatory) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(circleColor)
                    .border(width = 1.6.dp, color = borderColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (effectivelyDone) {
                    Icon(
                        imageVector = if (isMenstruation) Icons.Rounded.Spa else Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (isMenstruation) MaterialTheme.colorScheme.onSecondary
                        else MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = prayerIcon(entry.prayer),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = s.prayerTitle(entry.prayer),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold
                )
                if (isNext) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = s.nextBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            if (isMenstruation && entry.prayer.isObligatory) {
                Text(
                    text = s.excusedHaidLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else {
                Text(
                    text = entry.prayer.arabicName,
                    fontFamily = AmiriFontFamily,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = entry.formatted,
            style = MaterialTheme.typography.titleMedium,
            color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )

        if (onToggleReminder != null && reminderEnabled != null && entry.prayer.isObligatory) {
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = onToggleReminder,
                modifier = Modifier.testTag("reminder_toggle_${entry.prayer.key}")
            ) {
                Icon(
                    imageVector = if (reminderEnabled) Icons.Rounded.NotificationsActive
                    else Icons.Rounded.NotificationsOff,
                    contentDescription = if (reminderEnabled) "Выключить напоминание" else "Включить напоминание",
                    tint = if (reminderEnabled) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun WeeklyPrayerStrip(
    days: List<DayPrayerSummary>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { day ->
            val barColor = if (day.isMenstruation) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.primary
            }
            val trackColor = if (day.isMenstruation) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(trackColor),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (day.effectiveCompleted > 0) {
                        val heightFraction = day.progressFraction.coerceIn(0.15f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((52f * heightFraction).dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(barColor)
                        )
                    }
                    if (day.isMenstruation) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = "Хайд",
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(12.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = day.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${day.effectiveCompleted}/5",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (day.isMenstruation) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun QiblaCompassCard(
    qiblaDegrees: Double,
    deviceAzimuthDegrees: Float?,
    locationName: String,
    modifier: Modifier = Modifier
) {
    val s = LocalNoorStrings.current
    val needleAngle = if (deviceAzimuthDegrees != null) {
        (qiblaDegrees.toFloat() - deviceAzimuthDegrees + 360f) % 360f
    } else {
        qiblaDegrees.toFloat()
    }
    val smoothAngle by animateFloatAsState(
        targetValue = needleAngle,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 120f),
        label = "qibla_angle"
    )
    val ringColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

    EditorialCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(116.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 6.dp.toPx()

                    drawCircle(color = surfaceColor, radius = radius, center = center)
                    drawCircle(color = ringColor, radius = radius, center = center, style = Stroke(2.dp.toPx()))
                    drawCircle(color = ringColor.copy(alpha = 0.5f), radius = radius * 0.72f, center = center, style = Stroke(1.dp.toPx()))

                    // Subtle cardinal ticks
                    for (i in 0 until 12) {
                        val angleRad = (i * 30.0) * PI / 180.0
                        val outer = radius - 2.dp.toPx()
                        val inner = if (i % 3 == 0) radius - 11.dp.toPx() else radius - 6.dp.toPx()
                        drawLine(
                            color = if (i == 0) primaryColor else ringColor,
                            start = Offset(
                                center.x + (inner * sin(angleRad)).toFloat(),
                                center.y - (inner * cos(angleRad)).toFloat()
                            ),
                            end = Offset(
                                center.x + (outer * sin(angleRad)).toFloat(),
                                center.y - (outer * cos(angleRad)).toFloat()
                            ),
                            strokeWidth = if (i % 3 == 0) 2.5.dp.toPx() else 1.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Gold Qibla needle
                    rotate(degrees = smoothAngle, pivot = center) {
                        val arrowPath = Path().apply {
                            moveTo(center.x, center.y - radius * 0.78f)
                            lineTo(center.x - 8.dp.toPx(), center.y + 4.dp.toPx())
                            lineTo(center.x, center.y - 4.dp.toPx())
                            lineTo(center.x + 8.dp.toPx(), center.y + 4.dp.toPx())
                            close()
                        }
                        drawPath(path = arrowPath, color = goldColor)
                        drawCircle(color = primaryColor, radius = 5.dp.toPx(), center = center)
                    }
                }
                Text(
                    text = s.northShort,
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 15.dp)
                )
            }

            Spacer(Modifier.width(18.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = stringResource(R.string.cd_qibla_compass),
                        tint = goldColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = s.qiblaTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = s.northDeg(qiblaDegrees.roundToInt()),
                    style = MaterialTheme.typography.headlineMedium,
                    color = primaryColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (deviceAzimuthDegrees != null) {
                        s.qiblaLiveSub(locationName)
                    } else {
                        s.qiblaStaticSub(locationName)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SoftGradientHeroOverlay(
    startColor: Color,
    endColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.horizontalGradient(
                0f to startColor.copy(alpha = 0.96f),
                0.48f to startColor.copy(alpha = 0.85f),
                0.78f to startColor.copy(alpha = 0.25f),
                1f to endColor
            )
        )
    )
}
