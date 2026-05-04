package com.schedule.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schedule.app.domain.CalendarDayCell
import com.schedule.app.domain.buildMonthGrid
import com.schedule.app.ui.theme.ScheduleTheme
import com.schedule.app.ui.theme.ThemeMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val StickerCardShape = RoundedCornerShape(32.dp)
private val StickerPillShape = RoundedCornerShape(999.dp)
private val CutePink = Color(0xFFC9ADA7)
private val CuteMint = Color(0xFF9CAF9C)
private val CuteBlue = Color(0xFFA8B4BC)
private val CuteYellow = Color(0xFFB5A397)
private val SoftPeach = Color(0xFFD8E0E4)
private val SoftLilac = Color(0xFFD8E0D8)

private const val TEXT_TODO = "\u65e5\u8ff9"
private const val TEXT_CALENDAR = "\u65e5\u5386"
private const val TEXT_QUADRANT = "\u56db\u8c61\u9650"
private const val TEXT_STATS = "\u7edf\u8ba1"
private const val TEXT_PROFILE = "\u6211\u7684"
private const val TEXT_NEW_TASK = "\u65b0\u5efa\u4efb\u52a1"
private const val TEXT_QUICK_ENTRY = "\u5feb\u901f\u5165\u53e3"
private const val TEXT_CATEGORY = "\u5206\u7c7b"
private const val TEXT_MANAGE = "\u7ba1\u7406"
private const val TEXT_ACTIVE = "\u8fdb\u884c\u4e2d"
private const val TEXT_COMPLETED = "\u5df2\u5b8c\u6210"
private const val TEXT_TOTAL_TASKS = "\u603b\u4efb\u52a1"
private const val TEXT_COMPLETION_RATE = "\u5b8c\u6210\u7387"
private const val TEXT_REALTIME_STATS = "\u5b9e\u65f6\u7edf\u8ba1"
private const val TEXT_CURRENT_TOTAL = "\u5f53\u524d\u4efb\u52a1\u603b\u6570"
private const val TEXT_RECENT_TREND_SUFFIX = "\u4efb\u52a1\u8d8b\u52bf"
private const val TEXT_CREATED = "\u65b0\u589e"
private const val TEXT_DONE = "\u5b8c\u6210"
private const val TEXT_CUSTOM = "\u81ea\u5b9a\u4e49"
private const val TEXT_SEVEN_DAYS = "7\u5929"
private const val TEXT_THIRTY_DAYS = "30\u5929"
private const val TEXT_WEEKLY_CHART_NOTE = "\u6700\u8fd1\u4e00\u5468\u65b0\u589e\u4e0e\u5b8c\u6210\u5bf9\u6bd4"
private const val TEXT_THEME_MODE = "\u5916\u89c2\u6a21\u5f0f"
private const val TEXT_THEME_MODE_NOTE = "\u9009\u62e9\u4f60\u60f3\u8981\u7684\u767d\u5929\u3001\u665a\u4e0a\u6216\u8ddf\u968f\u7cfb\u7edf\u5916\u89c2"
private const val TEXT_THEME_SYSTEM = "\u8ddf\u968f\u7cfb\u7edf"
private const val TEXT_THEME_LIGHT = "\u767d\u5929"
private const val TEXT_THEME_DARK = "\u665a\u4e0a"
private const val TEXT_THEME_CURRENT_PREFIX = "\u5f53\u524d\uff1a"
private const val TEXT_BRAND_TITLE = "DayTrace"
private const val TEXT_BRAND_NOTE = "\u628a\u65f6\u95f4\u8fc7\u6210\u6709\u8ff9\u53ef\u5faa\u7684\u65e5\u5b50"
private const val TEXT_HERO_TODO = "\u4eca\u5929\u7684\u91cd\u70b9\u4efb\u52a1"
private const val TEXT_HERO_CALENDAR = "\u672c\u6708\u65e5\u7a0b\u8282\u594f"
private const val TEXT_HERO_QUADRANT = "\u4f18\u5148\u7ea7\u5206\u5e03"
private const val TEXT_HERO_STATS = "\u8fd1\u671f\u6548\u7387\u6982\u89c8"
private const val TEXT_HERO_PROFILE = "\u4ea7\u54c1\u4f53\u9a8c\u8bbe\u7f6e"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    onOpenTaskEditor: (String?) -> Unit = {},
    onOpenCategoryManagement: () -> Unit = {}
) {
    val tasks by FrontendMockStore.tasks.collectAsState()
    val sections = remember(tasks) { buildFrontendTodoSections(tasks).filter { it.tasks.isNotEmpty() } }
    val stats = remember(tasks) { buildStatsSnapshot(tasks) }

    AppScreenScaffold(title = TEXT_TODO, subtitle = TEXT_BRAND_TITLE) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { DayTraceGreetingCard() }
            item {
                CompactActionBar(
                    note = "\u8bb0\u5f55\u4eca\u5929\u7684\u7b2c\u4e00\u6761\u8f68\u8ff9",
                    actionLabel = TEXT_NEW_TASK
                ) { onOpenTaskEditor(null) }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricSticker(TEXT_ACTIVE, stats.activeCount.toString(), "\u5f53\u524d\u5f85\u529e\u6570", CuteYellow, Modifier.weight(1f))
                    MetricSticker(TEXT_COMPLETED, stats.completedCount.toString(), "\u5b8c\u6210\u7387 ${stats.completionRateLabel}", CuteBlue, Modifier.weight(1f))
                }
            }
            sections.forEach { section ->
                item {
                    val title = if (section.status == FrontendTaskStatus.ACTIVE) "\u5f85\u5b8c\u6210 ${section.tasks.size}" else "\u5df2\u5b8c\u6210 ${section.tasks.size}"
                    SectionTitle(title)
                }
                items(section.tasks) { task ->
                    FrontendTaskCard(task, { onOpenTaskEditor(task.id) }) { FrontendMockStore.toggleCompleted(task.id) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onOpenTaskEditor: (String) -> Unit = {},
    onOpenExistingTask: (String) -> Unit = {}
) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    var isMonthYearPickerVisible by remember { mutableStateOf(false) }
    val cells = remember(month) { buildMonthGrid(month) }
    val tasks by FrontendMockStore.tasks.collectAsState()
    val markers = remember(tasks) { tasks.groupBy { it.dateLabel } }

    AppScreenScaffold(title = TEXT_CALENDAR, subtitle = "\u65f6\u95f4\u4ee5\u66f4\u6e05\u6670\u7684\u65b9\u5f0f\u5c55\u5f00") { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                StickerSurface {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { month = month.minusMonths(1) }) {
                                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "\u4e0a\u4e2a\u6708")
                                }
                                Text(
                                    "${month.year} \u5e74 ${month.monthValue} \u6708",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { isMonthYearPickerVisible = true }
                                )
                                IconButton(onClick = { month = month.plusMonths(1) }) {
                                    Icon(Icons.Outlined.ChevronRight, contentDescription = "\u4e0b\u4e2a\u6708")
                                }
                            }
                            Text("\u70b9\u65e5\u671f\u65b0\u589e", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        CalendarWeekdayHeader()
                        monthChunkedRows(cells).forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                week.forEach { cell ->
                                    val date = cell.date.toString()
                                    MonthGridCell(cell, markers[date]?.size ?: 0, { onOpenTaskEditor(date) }, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
            if (tasks.isNotEmpty()) {
                item { SectionTitle("\u8fd1\u671f\u5b89\u6392") }
                items(tasks.take(4)) { task ->
                    FrontendTaskCard(task, { onOpenExistingTask(task.id) }) { FrontendMockStore.toggleCompleted(task.id) }
                }
            }
        }
    }

    if (isMonthYearPickerVisible) {
        MonthYearWheelBottomSheet(
            initialYearMonth = month,
            onDismiss = { isMonthYearPickerVisible = false },
            onConfirm = { picked ->
                month = picked
                isMonthYearPickerVisible = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuadrantScreen(
    onOpenQuadrantCreate: (Int, Int) -> Unit = { _, _ -> }
) {
    val tasks by FrontendMockStore.tasks.collectAsState()
    val quadrants = remember(tasks) { buildFrontendQuadrants(tasks) }
    val orderedQuadrants = quadrants.sortedWith(compareByDescending<FrontendQuadrant> { it.tasks.isNotEmpty() }.thenByDescending { it.tasks.size })

    AppScreenScaffold(title = TEXT_QUADRANT, subtitle = "\u8ba9\u8f7b\u91cd\u7f13\u6025\u4e00\u773c\u53ef\u89c1") { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { QuadrantBoard(orderedQuadrants, onOpenQuadrantCreate) }
            items(orderedQuadrants) { quadrant ->
                QuadrantListSection(quadrant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen() {
    val tasks by FrontendMockStore.tasks.collectAsState()
    val stats = remember(tasks) { buildStatsSnapshot(tasks) }
    var selectedRange by remember { mutableStateOf<FrontendStatsRange>(FrontendStatsRange.SevenDays) }
    val today = LocalDate.now()
    var customDateStep by remember { mutableStateOf(0) }
    var customStart by remember { mutableStateOf<LocalDate?>(null) }
    var customEnd by remember { mutableStateOf<LocalDate?>(null) }

    val dateWindow = remember(tasks, selectedRange) { buildStatsDateWindow(tasks, selectedRange, today) }
    val barPoints = remember(tasks, selectedRange) { buildStatsBarPoints(tasks, selectedRange, today) }

    AppScreenScaffold(title = TEXT_STATS, subtitle = "\u6bcf\u4e00\u4e2a\u52a8\u4f5c\u90fd\u53ef\u4ee5\u88ab\u770b\u89c1") { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricSticker(TEXT_TOTAL_TASKS, stats.totalCount.toString(), TEXT_CURRENT_TOTAL, CuteMint, Modifier.weight(1f))
                    MetricSticker(TEXT_COMPLETION_RATE, stats.completionRateLabel, TEXT_REALTIME_STATS, CuteYellow, Modifier.weight(1f))
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatsRangeChip(TEXT_SEVEN_DAYS, selectedRange == FrontendStatsRange.SevenDays) {
                            selectedRange = FrontendStatsRange.SevenDays
                        }
                        StatsRangeChip(TEXT_THIRTY_DAYS, selectedRange == FrontendStatsRange.ThirtyDays) {
                            selectedRange = FrontendStatsRange.ThirtyDays
                        }
                        StatsRangeChip(
                            label = if (selectedRange is FrontendStatsRange.Custom) dateWindow.label else TEXT_CUSTOM,
                            selected = selectedRange is FrontendStatsRange.Custom
                        ) {
                            customStart = dateWindow.startDate
                            customEnd = (selectedRange as? FrontendStatsRange.Custom)?.endDate ?: dateWindow.endDate
                            customDateStep = 1
                        }
                    }
                    StatsBarChart("${dateWindow.label}$TEXT_RECENT_TREND_SUFFIX", barPoints)
                }
            }
        }
    }

    if (customDateStep == 1) {
        DateWheelBottomSheet(
            initialDate = customStart ?: dateWindow.startDate,
            onDismiss = { customDateStep = 0 },
            onConfirm = {
                customStart = it
                customDateStep = 2
            }
        )
    }
    if (customDateStep == 2) {
        DateWheelBottomSheet(
            initialDate = customEnd ?: customStart ?: dateWindow.startDate,
            onDismiss = { customDateStep = 0 },
            onConfirm = { pickedEnd ->
                val start = customStart ?: pickedEnd
                selectedRange = FrontendStatsRange.Custom(
                    minOf(start, pickedEnd),
                    maxOf(start, pickedEnd)
                )
                customDateStep = 0
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    themeMode: ThemeMode = ThemeMode.System,
    onThemeModeChange: (ThemeMode) -> Unit = {}
) {
    AppScreenScaffold(title = TEXT_PROFILE, subtitle = "\u4fdd\u6301\u4f53\u9a8c\u7684\u8fde\u8d2f\u611f") { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                StickerSurface {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(TEXT_THEME_MODE, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(TEXT_THEME_MODE_NOTE, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ThemeMode.entries.toList()) { mode ->
                                FilterChip(
                                    selected = mode == themeMode,
                                    onClick = { onThemeModeChange(mode) },
                                    label = { Text(themeModeLabel(mode)) },
                                    shape = StickerPillShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(
                                text = TEXT_THEME_CURRENT_PREFIX + themeModeLabel(themeMode),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScreenScaffold(
    title: String,
    subtitle: String,
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        content = content
    )
}

@Composable
private fun HeroPanel(
    eyebrow: String,
    title: String,
    note: String
) {
    Card(
        shape = StickerCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFAF8F6),
                            Color(0xFFE9E6E2)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(StickerCardShape)
            ) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .offset(x = 160.dp, y = (-40).dp)
                        .blur(6.dp)
                        .background(
                            brush = Brush.radialGradient(listOf(CuteBlue.copy(alpha = 0.30f), Color.Transparent)),
                            shape = CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .offset(x = (-20).dp, y = 120.dp)
                        .blur(4.dp)
                        .background(
                            brush = Brush.radialGradient(listOf(CuteMint.copy(alpha = 0.22f), Color.Transparent)),
                            shape = CircleShape
                        )
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(
                    shape = StickerPillShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Text(eyebrow, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PremiumTile("\u5c42\u6b21\u6e05\u6670", "\u5361\u7247")
                    PremiumTile("\u8f7b\u73bb\u7483", "\u8d28\u611f")
                    PremiumTile("\u9ad8\u5bf9\u6bd4", "\u4fe1\u606f")
                }
            }
        }
    }
}

@Composable
private fun PremiumTile(
    value: String,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.82f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CompactActionBar(
    note: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    StickerSurface {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(TEXT_QUICK_ENTRY, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(note, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = onAction,
                shape = StickerPillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Text(actionLabel, modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun DayTraceGreetingCard() {
    val today = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)
    Card(
        shape = StickerCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            CuteBlue.copy(alpha = 0.18f),
                            CuteMint.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = today.format(formatter),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "\u6bcf\u4e00\u5929\uff0c\u90fd\u662f\u65b0\u7684\u8f68\u8ff9",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StickerSurface(content: @Composable () -> Unit) {
    Card(
        shape = StickerCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun MetricSticker(
    label: String,
    value: String,
    note: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = StickerCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(note, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(accentColor.copy(alpha = 0.92f), accentColor.copy(alpha = 0.30f))
                        ),
                        shape = StickerPillShape
                    )
            )
        }
    }
}

@Composable
private fun StatsRangeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = StickerPillShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            selectedLabelColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Composable
private fun StatsBarChart(
    title: String,
    points: List<FrontendStatsBarPoint>
) {
    val isWeeklyView = points.size <= 7
    val isCompactFitMode = isWeeklyView
    val maxValue = (points.maxOfOrNull { maxOf(it.createdCount, it.completedCount) } ?: 1).coerceAtLeast(1)
    val yAxisLabels = listOf(maxValue, (maxValue * 2 / 3).coerceAtLeast(1), (maxValue / 3).coerceAtLeast(1), 0).distinct()
    val scrollState = rememberScrollState()
    val barSlotWidth = when {
        points.size > 14 -> 34.dp
        else -> 28.dp
    }
    val chartContentWidth = (
        points.size * barSlotWidth.value +
            (points.size - 1).coerceAtLeast(0) * 6f +
            10f
        ).dp.coerceAtLeast(240.dp)
    val labelStep = when {
        points.size <= 7 -> 1
        points.size <= 14 -> 2
        points.size <= 31 -> 5
        else -> 7
    }

    LaunchedEffect(scrollState.maxValue, isCompactFitMode) {
        if (!isCompactFitMode && scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    StickerSurface {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (isWeeklyView) {
                        Text(TEXT_WEEKLY_CHART_NOTE, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChartLegend(TEXT_CREATED, CutePink)
                    ChartLegend(TEXT_DONE, CuteMint)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.height(220.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yAxisLabels.forEach { value ->
                        Text(value.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(if (isCompactFitMode) Modifier else Modifier.horizontalScroll(scrollState))
                ) {
                    Box(
                        modifier = Modifier
                            .then(if (isCompactFitMode) Modifier.fillMaxWidth() else Modifier.width(chartContentWidth))
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            repeat(4) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 4.dp, end = 6.dp, bottom = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            points.forEachIndexed { index, point ->
                                StatsBarGroup(
                                    point = point,
                                    maxValue = maxValue,
                                    compactLabel = isWeeklyView,
                                    showLabel = shouldShowStatsLabel(index, points.lastIndex, labelStep),
                                    modifier = if (isCompactFitMode) Modifier.weight(1f) else Modifier.width(barSlotWidth)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.36f))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.36f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsBarGroup(
    point: FrontendStatsBarPoint,
    maxValue: Int,
    compactLabel: Boolean,
    showLabel: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {
            RoundedBar(point.createdCount, maxValue, CutePink, Modifier.width(12.dp))
            Box(modifier = Modifier.width(6.dp))
            RoundedBar(point.completedCount, maxValue, CuteMint, Modifier.width(12.dp))
        }
        Text(
            text = if (showLabel) statsAxisLabel(point.label, compactLabel) else "",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun RoundedBar(
    value: Int,
    maxValue: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val heightFraction = (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxHeight(heightFraction.coerceAtLeast(0.04f))
            .background(color, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
    )
}

@Composable
private fun ChartLegend(
    label: String,
    color: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StickerPill(
    text: String,
    color: Color
) {
    Surface(
        color = color.copy(alpha = 0.16f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = StickerPillShape
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FrontendTaskCard(
    task: FrontendTask,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit
) {
    val category = frontendMockCategories.firstOrNull { it.id == task.categoryId }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = StickerCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(72.dp)
                    .background(colorFromHex(task.colorHex), StickerPillShape)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (task.status == FrontendTaskStatus.COMPLETED) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Button(
                        onClick = onToggleComplete,
                        shape = StickerPillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (task.status == FrontendTaskStatus.COMPLETED) CuteMint.copy(alpha = 0.32f) else CuteYellow.copy(alpha = 0.32f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(if (task.status == FrontendTaskStatus.COMPLETED) TEXT_COMPLETED else TEXT_DONE)
                    }
                }
                if (task.description.isNotBlank()) {
                    Text(task.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (category != null) {
                        StickerPill(category.name, colorFromHex(category.colorHex))
                    }
                    Text(if (task.isAllDay) "\u5168\u5929" else (task.timeLabel ?: ""), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(task.dateLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun CalendarWeekdayHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf("\u4e00", "\u4e8c", "\u4e09", "\u56db", "\u4e94", "\u516d", "\u65e5").forEach { label ->
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MonthGridCell(
    cell: CalendarDayCell,
    markerCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (cell.isCurrentMonth) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.76f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(cell.date.dayOfMonth.toString(), color = if (cell.isCurrentMonth) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("+ \u6dfb\u52a0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                if (markerCount > 0 && cell.isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(CuteMint.copy(alpha = 0.75f), StickerPillShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuadrantBoard(
    quadrants: List<FrontendQuadrant>,
    onOpenQuadrantCreate: (Int, Int) -> Unit
) {
    StickerSurface {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth(0.5f)
                    .height(230.dp)
                    .clickable { onOpenQuadrantCreate(1, 0) }
                    .background(SoftPeach.copy(alpha = 0.55f), RoundedCornerShape(topStart = 22.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxWidth(0.5f)
                    .height(230.dp)
                    .clickable { onOpenQuadrantCreate(1, 1) }
                    .background(CuteYellow.copy(alpha = 0.15f), RoundedCornerShape(topStart = 10.dp, topEnd = 22.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.5f)
                    .height(230.dp)
                    .clickable { onOpenQuadrantCreate(0, 0) }
                    .background(SoftLilac.copy(alpha = 0.55f), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 22.dp, bottomEnd = 10.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxWidth(0.5f)
                    .height(230.dp)
                    .clickable { onOpenQuadrantCreate(0, 1) }
                    .background(CuteMint.copy(alpha = 0.14f), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 22.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.32f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(2.dp)
                    .height(460.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.32f))
            )
            Text("\u91cd\u8981\u5ea6 \u2192", modifier = Modifier.align(Alignment.TopStart), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("\u7d27\u6025\u5ea6 \u2192", modifier = Modifier.align(Alignment.BottomEnd), color = MaterialTheme.colorScheme.onSurfaceVariant)
            QuadrantCornerLabel("\u91cd\u8981\u4e0d\u7d27\u6025", CuteMint.copy(alpha = 0.20f), Alignment.TopStart)
            QuadrantCornerLabel("\u91cd\u8981\u4e14\u7d27\u6025", CuteYellow.copy(alpha = 0.20f), Alignment.TopEnd)
            QuadrantCornerLabel("\u4e0d\u91cd\u8981\u4e0d\u7d27\u6025", CuteBlue.copy(alpha = 0.18f), Alignment.BottomStart)
            QuadrantCornerLabel("\u4e0d\u91cd\u8981\u4f46\u7d27\u6025", CutePink.copy(alpha = 0.18f), Alignment.BottomEnd)
            QuadrantAxisArea(
                tasks = quadrants.firstOrNull { it.type == FrontendQuadrantType.IMPORTANT_NOT_URGENT }?.tasks.orEmpty(),
                modifier = Modifier.align(Alignment.TopStart).fillMaxWidth(0.5f).height(230.dp).padding(start = 22.dp, top = 58.dp, end = 14.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.Start
            )
            QuadrantAxisArea(
                tasks = quadrants.firstOrNull { it.type == FrontendQuadrantType.IMPORTANT_AND_URGENT }?.tasks.orEmpty(),
                modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth(0.5f).height(230.dp).padding(start = 14.dp, top = 58.dp, end = 22.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.End
            )
            QuadrantAxisArea(
                tasks = quadrants.firstOrNull { it.type == FrontendQuadrantType.NOT_IMPORTANT_NOT_URGENT }?.tasks.orEmpty(),
                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(0.5f).height(230.dp).padding(start = 22.dp, top = 36.dp, end = 14.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.Start
            )
            QuadrantAxisArea(
                tasks = quadrants.firstOrNull { it.type == FrontendQuadrantType.NOT_IMPORTANT_BUT_URGENT }?.tasks.orEmpty(),
                modifier = Modifier.align(Alignment.BottomEnd).fillMaxWidth(0.5f).height(230.dp).padding(start = 14.dp, top = 36.dp, end = 22.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.End
            )
        }
    }
}

@Composable
private fun QuadrantAxisArea(
    tasks: List<FrontendTask>,
    modifier: Modifier,
    horizontalAlignment: Alignment.Horizontal
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = horizontalAlignment) {
        tasks.forEach { task ->
            AxisTaskChip(task)
        }
    }
}

@Composable
private fun AxisTaskChip(task: FrontendTask) {
    Surface(
        shape = StickerPillShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(10.dp).background(colorFromHex(task.colorHex), CircleShape))
            Text(
                text = task.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textDecoration = if (task.status == FrontendTaskStatus.COMPLETED) TextDecoration.LineThrough else TextDecoration.None
            )
        }
    }
}

@Composable
private fun QuadrantCornerLabel(
    text: String,
    color: Color,
    alignment: Alignment
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Surface(modifier = Modifier.align(alignment).padding(10.dp), color = color, shape = StickerPillShape) {
            Text(text = text, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun QuadrantListSection(
    quadrant: FrontendQuadrant
) {
    StickerSurface {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(12.dp).background(colorFromHex(quadrant.colorHex), CircleShape))
                    Text("${quadrant.title} (${quadrant.tasks.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            if (quadrant.tasks.isEmpty()) {
                Text("\u5f53\u524d\u8c61\u9650\u8fd8\u6ca1\u6709\u4efb\u52a1", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                quadrant.tasks.forEach { task ->
                    QuadrantTaskRow(task) { FrontendMockStore.toggleCompleted(task.id) }
                }
            }
        }
    }
}

@Composable
private fun QuadrantTaskRow(
    task: FrontendTask,
    onToggleComplete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(10.dp).background(colorFromHex(task.colorHex), CircleShape))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(task.title, fontWeight = FontWeight.Bold, textDecoration = if (task.status == FrontendTaskStatus.COMPLETED) TextDecoration.LineThrough else TextDecoration.None)
            if (task.description.isNotBlank()) {
                Text(task.description, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        Button(
            onClick = onToggleComplete,
            shape = StickerPillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (task.status == FrontendTaskStatus.COMPLETED) CuteMint.copy(alpha = 0.32f) else CuteYellow.copy(alpha = 0.32f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Text(if (task.status == FrontendTaskStatus.COMPLETED) TEXT_COMPLETED else TEXT_DONE)
        }
    }
}

private fun monthChunkedRows(cells: List<CalendarDayCell>): List<List<CalendarDayCell>> = cells.chunked(7)

private fun colorFromHex(value: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(value)) }.getOrElse { CuteMint }

private fun shouldShowStatsLabel(
    index: Int,
    lastIndex: Int,
    step: Int
): Boolean {
    if (index == 0 || index == lastIndex) return true
    return index % step == 0
}

private fun statsAxisLabel(
    rawLabel: String,
    compact: Boolean
): String {
    if (!compact) return rawLabel
    return rawLabel.replace("/", ".")
}

private fun themeModeLabel(mode: ThemeMode): String =
    when (mode) {
        ThemeMode.System -> TEXT_THEME_SYSTEM
        ThemeMode.Light -> TEXT_THEME_LIGHT
        ThemeMode.Dark -> TEXT_THEME_DARK
    }

@Preview(showBackground = true, widthDp = 420, heightDp = 900)
@Composable
private fun TodoScreenPreview() {
    ScheduleTheme { TodoScreen() }
}

@Preview(showBackground = true, widthDp = 420, heightDp = 900)
@Composable
private fun CalendarScreenPreview() {
    ScheduleTheme { CalendarScreen() }
}

@Preview(showBackground = true, widthDp = 420, heightDp = 900)
@Composable
private fun QuadrantScreenPreview() {
    ScheduleTheme { QuadrantScreen() }
}
