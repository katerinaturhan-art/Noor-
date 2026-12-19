package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.SoftGradientHeroOverlay
import com.example.ui.components.WeeklyPrayerStrip
import com.example.ui.viewmodel.SakinaUiState
import com.example.util.HijriCalendarUtil
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleScreen(
    state: SakinaUiState,
    onToggleMenstruationDate: (String) -> Unit,
    onToggleFastingDate: (String) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onAdjustQadaFasts: (Int) -> Unit,
    onAdjustQadaPrayers: (Int) -> Unit,
    onOpenHaidReading: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalNoorStrings.current
    val todayCal = remember { Calendar.getInstance() }
    var displayYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDateKey by remember { mutableStateOf<String?>(null) }

    val monthCells = remember(displayYear, displayMonth) {
        buildCalendarGrid(displayYear, displayMonth)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = s.cycleKicker,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = s.cycleTitle,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = s.cycleSub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            val bannerBg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp),
                shape = RoundedCornerShape(28.dp),
                color = bannerBg,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cycle_banner),
                        contentDescription = stringResource(R.string.cd_cycle_banner),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    SoftGradientHeroOverlay(
                        startColor = bannerBg,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (state.isTodayMenstruation) s.cycleNowPause else s.cycleNowRegular,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Column {
                            Text(
                                text = when {
                                    state.isTodayMenstruation -> s.cycleStatusPrayersCredited
                                    state.currentCycleDay != null -> s.cycleStatusDay(state.currentCycleDay)
                                    else -> s.cycleStatusEmpty
                                },
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    state.isTodayMenstruation -> s.cycleHintPause
                                    state.nextPeriodDaysAway != null && state.nextPeriodDaysAway > 0 ->
                                        s.cycleHintNext(state.nextPeriodDaysAway)
                                    else -> s.cycleHintTap
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onToggleMenstruationDate(state.todayKey) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cycle_toggle_today_haid"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isTodayMenstruation) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (state.isTodayMenstruation) s.btnRemoveHaid else s.btnTodayHaid,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onOpenHaidReading,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.btnAboutHaid, maxLines = 1)
                }
            }
        }

        item {
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (displayMonth == 0) {
                            displayMonth = 11
                            displayYear -= 1
                        } else {
                            displayMonth -= 1
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_prev_month)
                        )
                    }
                    Text(
                        text = HijriCalendarUtil.formatMonthYear(displayYear, displayMonth, s),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = {
                        if (displayMonth == 11) {
                            displayMonth = 0
                            displayYear += 1
                        } else {
                            displayMonth += 1
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_next_month)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    s.weekdaysShort.forEach { day ->
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Calendar grid rows
                monthCells.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        week.forEach { cell ->
                            if (cell == null) {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(0.95f))
                            } else {
                                val entity = state.cycleDays[cell.dateKey]
                                val isHaid = entity?.isMenstruation == true
                                val isFasting = entity?.isFasting == true
                                val isToday = cell.dateKey == state.todayKey

                                val bg = when {
                                    isHaid -> MaterialTheme.colorScheme.secondaryContainer
                                    isFasting -> MaterialTheme.colorScheme.primaryContainer
                                    else -> Color.Transparent
                                }
                                val borderColor = if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.95f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(bg)
                                        .border(
                                            width = if (isToday) 1.5.dp else 0.dp,
                                            color = borderColor,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedDateKey = cell.dateKey },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${cell.day}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = when {
                                                isHaid -> MaterialTheme.colorScheme.onSecondaryContainer
                                                isFasting -> MaterialTheme.colorScheme.onPrimaryContainer
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                            fontWeight = if (isToday || isHaid) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Text(
                                            text = "${cell.hijriDay}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.85f)
                                        )
                                    }
                                    if (isHaid || isFasting) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isHaid) MaterialTheme.colorScheme.secondary
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LegendDot(color = MaterialTheme.colorScheme.secondary, text = s.legendHaid)
                    LegendDot(color = MaterialTheme.colorScheme.primary, text = s.legendFast)
                }
            }
        }

        item {
            EditorialCard {
                Text(
                    text = s.worship7Days,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = s.worship7DaysSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                WeeklyPrayerStrip(days = state.weeklySummary)
            }
        }

        item {
            EditorialCard {
                Text(
                    text = s.qadaTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = s.qadaSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))

                QadaRow(
                    label = s.qadaFasts,
                    subtitle = s.qadaFastsSub,
                    count = state.qadaFasts,
                    onDecrease = { onAdjustQadaFasts(-1) },
                    onIncrease = { onAdjustQadaFasts(1) },
                    testTagPrefix = "qada_fasts"
                )
                Spacer(Modifier.height(10.dp))
                QadaRow(
                    label = s.qadaPrayers,
                    subtitle = s.qadaPrayersSub,
                    count = state.qadaPrayers,
                    onDecrease = { onAdjustQadaPrayers(-1) },
                    onIncrease = { onAdjustQadaPrayers(1) },
                    testTagPrefix = "qada_prayers"
                )
            }
        }
    }

    val activeKey = selectedDateKey
    if (activeKey != null) {
        val dayEntity = state.cycleDays[activeKey]
        val isHaid = dayEntity?.isMenstruation == true
        val isFasting = dayEntity?.isFasting == true
        var noteText by remember(activeKey) { mutableStateOf(dayEntity?.note ?: "") }
        val cal = HijriCalendarUtil.keyToCalendar(activeKey)
        val hijri = HijriCalendarUtil.toHijri(cal)

        ModalBottomSheet(
            onDismissRequest = { selectedDateKey = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = HijriCalendarUtil.formatShortDay(activeKey, s),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = hijri.format(s),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onToggleMenstruationDate(activeKey) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHaid) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = if (isHaid) MaterialTheme.colorScheme.onSecondary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHaid) s.sheetHaidMarked else s.sheetHaidBtn, maxLines = 1)
                    }
                    Button(
                        onClick = { onToggleFastingDate(activeKey) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFasting) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = if (isFasting) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isFasting) s.sheetFastMarked else s.sheetFastBtn, maxLines = 1)
                    }
                }

                if (isHaid) {
                    Text(
                        text = s.sheetHaidNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(s.noteLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    maxLines = 3
                )

                Button(
                    onClick = {
                        onSaveNote(activeKey, noteText)
                        selectedDateKey = null
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.btnSave)
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QadaRow(
    label: String,
    subtitle: String,
    count: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    testTagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDecrease,
                modifier = Modifier.testTag("${testTagPrefix}_minus")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.cd_decrease),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(36.dp),
                textAlign = TextAlign.Center
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.testTag("${testTagPrefix}_plus")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_increase),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private data class CalendarCell(
    val dateKey: String,
    val day: Int,
    val hijriDay: Int
)

private fun buildCalendarGrid(year: Int, monthZeroBased: Int): List<CalendarCell?> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Shift so Monday = 0 .. Sunday = 6
    val firstDayOfWeek = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        else -> 6
    }

    val cells = MutableList<CalendarCell?>(firstDayOfWeek) { null }
    for (d in 1..daysInMonth) {
        cal.set(Calendar.DAY_OF_MONTH, d)
        val hijri = HijriCalendarUtil.toHijri(cal)
        cells.add(CalendarCell(HijriCalendarUtil.calendarToKey(cal), d, hijri.day))
    }
    while (cells.size % 7 != 0) {
        cells.add(null)
    }
    return cells
}
