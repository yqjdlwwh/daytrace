package com.schedule.app.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarViewDay
import androidx.compose.material.icons.outlined.CalendarViewMonth
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schedule.app.domain.buildMonthGrid
import com.schedule.app.ui.theme.DayTraceShapes
import com.schedule.app.ui.theme.DayTraceSpacing
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val CALENDAR_PREFS = "calendar_view_prefs"
private const val KEY_CALENDAR_VIEW = "calendar_view"
private val HourHeight = 56.dp
private val TimelineHeight = HourHeight * 24

@Composable
fun MultiViewCalendarScreen(
    tasks: List<FrontendTask>,
    onCreateTask: (LocalDate) -> Unit,
    onOpenTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initialMode = remember {
        runCatching {
            CalendarViewMode.valueOf(
                context.getSharedPreferences(CALENDAR_PREFS, Context.MODE_PRIVATE)
                    .getString(KEY_CALENDAR_VIEW, CalendarViewMode.MONTH.name)
                    .orEmpty()
            )
        }.getOrDefault(CalendarViewMode.MONTH)
    }
    var mode by rememberSaveable { mutableStateOf(initialMode) }
    var selectedDateText by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    val selectedDate = runCatching { LocalDate.parse(selectedDateText) }.getOrDefault(LocalDate.now())
    val taskIndex = remember(tasks) { buildCalendarTaskIndex(tasks) }

    LaunchedEffect(mode) {
        context.getSharedPreferences(CALENDAR_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CALENDAR_VIEW, mode.name)
            .apply()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = DayTraceSpacing.Screen)
    ) {
        CalendarTopBar(
            mode = mode,
            selectedDate = selectedDate,
            onPrevious = {
                selectedDateText = moveCalendarDate(selectedDate, mode, -1).toString()
            },
            onNext = {
                selectedDateText = moveCalendarDate(selectedDate, mode, 1).toString()
            },
            onToday = { selectedDateText = LocalDate.now().toString() },
            onModeSelected = { mode = it }
        )
        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "calendar-view",
            modifier = Modifier
                .fillMaxSize()
                .calendarZoomGesture(mode) { next -> mode = next }
        ) { currentMode ->
            when (currentMode) {
                CalendarViewMode.MONTH -> MonthCalendarView(
                    selectedDate = selectedDate,
                    taskIndex = taskIndex,
                    onSelectDate = { selectedDateText = it.toString() },
                    onCreateTask = onCreateTask,
                    onOpenTask = onOpenTask
                )
                CalendarViewMode.WEEK -> WeekTimelineView(
                    selectedDate = selectedDate,
                    taskIndex = taskIndex,
                    onSelectDate = { selectedDateText = it.toString() },
                    onCreateTask = onCreateTask,
                    onOpenTask = onOpenTask
                )
                CalendarViewMode.DAY -> DayTimelineView(
                    selectedDate = selectedDate,
                    entries = taskIndex[selectedDate].orEmpty(),
                    onCreateTask = onCreateTask,
                    onOpenTask = onOpenTask
                )
                CalendarViewMode.AGENDA -> AgendaListView(
                    selectedDate = selectedDate,
                    taskIndex = taskIndex,
                    onSelectDate = { selectedDateText = it.toString() },
                    onCreateTask = onCreateTask,
                    onOpenTask = onOpenTask
                )
            }
        }
    }
}

@Composable
private fun CalendarTopBar(
    mode: CalendarViewMode,
    selectedDate: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onModeSelected: (CalendarViewMode) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (mode != CalendarViewMode.AGENDA) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "上一个周期")
            }
        }
        Text(
            text = calendarTitle(mode, selectedDate),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        if (mode != CalendarViewMode.AGENDA) {
            IconButton(onClick = onNext) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "下一个周期")
            }
        }
        IconButton(onClick = onToday) {
            Icon(Icons.Outlined.Today, contentDescription = "回到今天")
        }
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "切换日历视图")
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                CalendarViewMode.entries.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(calendarModeLabel(item)) },
                        leadingIcon = { Icon(calendarModeIcon(item), contentDescription = null) },
                        onClick = {
                            onModeSelected(item)
                            menuExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MonthCalendarView(
    selectedDate: LocalDate,
    taskIndex: Map<LocalDate, List<CalendarTaskEntry>>,
    onSelectDate: (LocalDate) -> Unit,
    onCreateTask: (LocalDate) -> Unit,
    onOpenTask: (String) -> Unit
) {
    val month = YearMonth.from(selectedDate)
    val cells = remember(month) { buildMonthGrid(month) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { CalendarWeekdayStrip() }
        items(cells.chunked(7)) { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { cell ->
                    val entries = taskIndex[cell.date].orEmpty()
                    MonthDateCell(
                        date = cell.date,
                        currentMonth = cell.isCurrentMonth,
                        selected = cell.date == selectedDate,
                        entries = entries,
                        onClick = { onSelectDate(cell.date) },
                        onLongClick = { onCreateTask(cell.date) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        item {
            DateTaskSection(
                date = selectedDate,
                entries = taskIndex[selectedDate].orEmpty(),
                onCreateTask = onCreateTask,
                onOpenTask = onOpenTask
            )
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun CalendarWeekdayStrip() {
    Row(modifier = Modifier.fillMaxWidth()) {
        listOf("一", "二", "三", "四", "五", "六", "日").forEach { label ->
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MonthDateCell(
    date: LocalDate,
    currentMonth: Boolean,
    selected: Boolean,
    entries: List<CalendarTaskEntry>,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isToday = date == LocalDate.now()
    Surface(
        modifier = modifier
            .heightIn(min = 132.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(10.dp),
        color = when {
            selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.surface.copy(alpha = if (currentMonth) 0.42f else 0.18f)
        },
        border = if (isToday && !selected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
        } else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Medium,
                color = if (currentMonth) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            )
            val summary = monthCellTaskSummary(entries)
            summary.visible.forEach { entry ->
                MonthTaskChip(entry)
            }
            if (summary.overflowCount > 0) {
                Text(
                    text = "+${summary.overflowCount}",
                    modifier = Modifier.padding(start = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MonthTaskChip(entry: CalendarTaskEntry) {
    val completed = entry.task.status == FrontendTaskStatus.COMPLETED
    val color = calendarColor(entry.task.colorHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (completed) 0.58f else 1f),
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.24f)
    ) {
        Text(
            text = buildString {
                if (completed) append("✓ ")
                append(entry.task.title.ifBlank { "未命名任务" })
            },
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DateTaskSection(
    date: LocalDate,
    entries: List<CalendarTaskEntry>,
    onCreateTask: (LocalDate) -> Unit,
    onOpenTask: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = date.format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = { onCreateTask(date) }) {
                Icon(Icons.Outlined.Add, contentDescription = "在该日期新建任务")
            }
        }
        if (entries.isEmpty()) {
            Text(
                text = "这一天没有任务",
                modifier = Modifier.padding(vertical = 16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            entries.forEach { CalendarAgendaTaskRow(it, onOpenTask) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WeekTimelineView(
    selectedDate: LocalDate,
    taskIndex: Map<LocalDate, List<CalendarTaskEntry>>,
    onSelectDate: (LocalDate) -> Unit,
    onCreateTask: (LocalDate) -> Unit,
    onOpenTask: (String) -> Unit
) {
    val dates = remember(selectedDate) { calendarWeekDates(selectedDate) }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            Spacer(Modifier.width(42.dp))
            dates.forEach { date ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .combinedClickable(
                            onClick = { onSelectDate(date) },
                            onLongClick = { onCreateTask(date) }
                        ),
                    color = if (date == selectedDate) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.CHINA), style = MaterialTheme.typography.labelSmall)
                        Text(date.dayOfMonth.toString(), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        TimelineCanvas(
            dates = dates,
            taskIndex = taskIndex,
            selectedDate = selectedDate,
            onOpenTask = onOpenTask,
            weekMode = true
        )
    }
}

@Composable
private fun DayTimelineView(
    selectedDate: LocalDate,
    entries: List<CalendarTaskEntry>,
    onCreateTask: (LocalDate) -> Unit,
    onOpenTask: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(selectedDate) {
                    detectTapGestures(onLongPress = { onCreateTask(selectedDate) })
                }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                selectedDate.format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text("长按日期新建", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TimelineCanvas(
            dates = listOf(selectedDate),
            taskIndex = mapOf(selectedDate to entries),
            selectedDate = selectedDate,
            onOpenTask = onOpenTask,
            weekMode = false
        )
    }
}

@Composable
private fun TimelineCanvas(
    dates: List<LocalDate>,
    taskIndex: Map<LocalDate, List<CalendarTaskEntry>>,
    selectedDate: LocalDate,
    onOpenTask: (String) -> Unit,
    weekMode: Boolean
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    LaunchedEffect(dates) {
        val targetHour = if (LocalDate.now() in dates) (LocalTime.now().hour - 2).coerceAtLeast(0) else 7
        scrollState.scrollTo(with(density) { (HourHeight * targetHour).roundToPx() })
    }
    Row(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Column(modifier = Modifier.width(42.dp).height(TimelineHeight)) {
            repeat(24) { hour ->
                Text(
                    text = "%02d:00".format(hour),
                    modifier = Modifier.height(HourHeight),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(TimelineHeight)
        ) {
            repeat(25) { hour ->
                HorizontalDivider(
                    modifier = Modifier.offset(y = HourHeight * hour),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                )
            }
            val dayWidth = maxWidth / dates.size
            dates.forEachIndexed { dayIndex, date ->
                if (weekMode && dayIndex > 0) {
                    Box(
                        Modifier
                            .offset(x = dayWidth * dayIndex)
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                    )
                }
                val layouts = layoutTimelineTasks(taskIndex[date].orEmpty())
                layouts.forEach { layout ->
                    val availableWidth = dayWidth / layout.columnCount
                    val x = dayWidth * dayIndex + availableWidth * layout.column
                    val y = HourHeight * (layout.startMinute / 60f)
                    val height = HourHeight * (layout.durationMinutes / 60f)
                    TimelineTaskBlock(
                        layout = layout,
                        modifier = Modifier
                            .offset(x = x + 2.dp, y = y)
                            .widthIn(max = availableWidth - 4.dp)
                            .width(availableWidth - 4.dp)
                            .height(height.coerceAtLeast(36.dp)),
                        compact = weekMode,
                        onClick = { onOpenTask(layout.entry.task.id) }
                    )
                }
            }
            if (LocalDate.now() in dates) {
                val now = LocalTime.now()
                val y = HourHeight * ((now.hour * 60 + now.minute) / 60f)
                Box(
                    Modifier
                        .offset(y = y)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.75f))
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimelineTaskBlock(
    layout: TimelineTaskLayout,
    modifier: Modifier,
    compact: Boolean,
    onClick: () -> Unit
) {
    val completed = layout.entry.task.status == FrontendTaskStatus.COMPLETED
    Surface(
        modifier = modifier
            .alpha(if (completed) 0.62f else 1f)
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onClick, onLongClick = {}),
        color = calendarColor(layout.entry.task.colorHex).copy(alpha = 0.24f),
        border = BorderStroke(1.dp, calendarColor(layout.entry.task.colorHex).copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(5.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = layout.entry.task.title,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = if (compact) 2 else 1,
                textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None
            )
            if (!compact) {
                Text(
                    text = layout.entry.time.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AgendaListView(
    selectedDate: LocalDate,
    taskIndex: Map<LocalDate, List<CalendarTaskEntry>>,
    onSelectDate: (LocalDate) -> Unit,
    onCreateTask: (LocalDate) -> Unit,
    onOpenTask: (String) -> Unit
) {
    val dates = taskIndex.keys.sorted()
    if (dates.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("还没有日程", style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = { onCreateTask(selectedDate) },
                modifier = Modifier.padding(top = 12.dp),
                shape = DayTraceShapes.Control,
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Text("新建任务", modifier = Modifier.padding(start = 6.dp))
            }
        }
        return
    }
    val listState = rememberLazyListState()
    LaunchedEffect(dates, selectedDate) {
        val targetDate = dates.minByOrNull { kotlin.math.abs(it.toEpochDay() - selectedDate.toEpochDay()) }
        val targetIndex = dates.indexOf(targetDate).coerceAtLeast(0)
        listState.scrollToItem(targetIndex)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(dates, key = LocalDate::toString) { date ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { onSelectDate(date) },
                            onLongClick = { onCreateTask(date) }
                        )
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = date.format(DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", Locale.CHINA)),
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("${taskIndex[date].orEmpty().size} 项", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                taskIndex[date].orEmpty().forEach { CalendarAgendaTaskRow(it, onOpenTask) }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalendarAgendaTaskRow(
    entry: CalendarTaskEntry,
    onOpenTask: (String) -> Unit
) {
    val completed = entry.task.status == FrontendTaskStatus.COMPLETED
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (completed) 0.65f else 1f)
            .combinedClickable(onClick = { onOpenTask(entry.task.id) }, onLongClick = {}),
        shape = DayTraceShapes.Content,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(38.dp)
                    .background(calendarColor(entry.task.colorHex), RoundedCornerShape(4.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    entry.task.title,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    entry.time?.toString() ?: "无具体时间",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (completed) {
                Icon(Icons.Outlined.Check, contentDescription = "已完成", tint = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

private fun Modifier.calendarZoomGesture(
    mode: CalendarViewMode,
    onModeChange: (CalendarViewMode) -> Unit
): Modifier = if (mode == CalendarViewMode.AGENDA) this else pointerInput(mode) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var cumulativeZoom = 1f
        var triggered = false
        do {
            val event = awaitPointerEvent()
            if (event.changes.size >= 2) {
                cumulativeZoom *= event.calculateZoom()
                if (!triggered && (cumulativeZoom >= 1.18f || cumulativeZoom <= 0.82f)) {
                    val direction = if (cumulativeZoom >= 1.18f) CalendarZoomDirection.IN else CalendarZoomDirection.OUT
                    val next = nextCalendarViewMode(mode, direction)
                    if (next != mode) onModeChange(next)
                    triggered = true
                }
                event.changes.forEach { it.consume() }
            }
        } while (event.changes.any { it.pressed })
    }
}

private fun moveCalendarDate(date: LocalDate, mode: CalendarViewMode, amount: Long): LocalDate =
    when (mode) {
        CalendarViewMode.MONTH -> date.plusMonths(amount)
        CalendarViewMode.WEEK -> date.plusWeeks(amount)
        CalendarViewMode.DAY -> date.plusDays(amount)
        CalendarViewMode.AGENDA -> date
    }

private fun calendarTitle(mode: CalendarViewMode, date: LocalDate): String = when (mode) {
    CalendarViewMode.MONTH -> "${date.year} 年 ${date.monthValue} 月"
    CalendarViewMode.WEEK -> {
        val dates = calendarWeekDates(date)
        "${dates.first().format(DateTimeFormatter.ofPattern("M/d"))} - ${dates.last().format(DateTimeFormatter.ofPattern("M/d"))}"
    }
    CalendarViewMode.DAY -> date.format(DateTimeFormatter.ofPattern("M月d日"))
    CalendarViewMode.AGENDA -> "日程"
}

private fun calendarModeLabel(mode: CalendarViewMode): String = when (mode) {
    CalendarViewMode.MONTH -> "月视图"
    CalendarViewMode.WEEK -> "周视图"
    CalendarViewMode.DAY -> "日视图"
    CalendarViewMode.AGENDA -> "日程列表"
}

private fun calendarModeIcon(mode: CalendarViewMode): ImageVector = when (mode) {
    CalendarViewMode.MONTH -> Icons.Outlined.CalendarViewMonth
    CalendarViewMode.WEEK -> Icons.Outlined.CalendarViewWeek
    CalendarViewMode.DAY -> Icons.Outlined.CalendarViewDay
    CalendarViewMode.AGENDA -> Icons.Outlined.ViewAgenda
}

private fun calendarColor(value: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(value)) }
        .getOrDefault(Color(0xFF829AA8))
