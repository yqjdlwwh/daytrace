package com.schedule.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.schedule.app.domain.model.TaskStatus
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schedule.app.data.SupabaseTaskRepository
import com.schedule.app.data.SupabaseProvider
import com.schedule.app.data.auth.SupabaseAuthRepository
import com.schedule.app.data.auth.AuthTokenStore
import com.schedule.app.data.auth.resolvedNickname
import com.schedule.app.reminder.TaskReminderScheduler
import com.schedule.app.ui.theme.ScheduleTheme
import com.schedule.app.ui.theme.ThemeMode
import com.schedule.app.ui.theme.DayTraceShapes
import com.schedule.app.ui.theme.DayTraceSpacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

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
    onOpenCategoryManagement: () -> Unit = {},
    authTokenStore: AuthTokenStore? = null
) {
    val context = LocalContext.current
    val tasks by FrontendMockStore.tasks.collectAsState()
    val taskRepository = remember(authTokenStore) {
        authTokenStore?.takeIf { SupabaseProvider.hasCloudConfig() }?.let { SupabaseTaskRepository(it) }
    }
    val scope = rememberCoroutineScope()
    val reminderScheduler = remember(context) { TaskReminderScheduler(context) }

    LaunchedEffect(taskRepository, reminderScheduler) {
        if (taskRepository != null) {
            taskRepository.fetchTaskModels().onSuccess { remoteTasks ->
                FrontendMockStore.setTasks(remoteTasks.map { it.toFrontendTask() })
                reminderScheduler.reconcile(remoteTasks)
            }
        }
    }
    val today = remember { LocalDate.now() }
    val taskScope = remember(tasks, today) { buildFrontendTodayTaskScope(tasks, today) }
    val sections = remember(taskScope.todayTasks) { buildFrontendTodoSections(taskScope.todayTasks).filter { it.tasks.isNotEmpty() } }
    val stats = remember(taskScope.todayTasks) { buildStatsSnapshot(taskScope.todayTasks) }
    val completedToday = remember(taskScope.todayTasks) {
        taskScope.todayTasks.count { it.status == FrontendTaskStatus.COMPLETED }
    }
    val onToggleTask: (FrontendTask) -> Unit = remember(taskRepository, scope, reminderScheduler) {
        { task -> toggleFrontendTaskCompletion(task, taskRepository, reminderScheduler, scope) }
    }

    AppScreenScaffold(title = TEXT_TODO, subtitle = null) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = DayTraceSpacing.Screen, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(DayTraceSpacing.Section)
        ) {
            item {
                CompactActionBar(
                    actionLabel = TEXT_NEW_TASK
                ) { onOpenTaskEditor(null) }
            }
            item {
                TodoOverview(
                    activeCount = stats.activeCount,
                    completedCount = completedToday,
                    futureCount = taskScope.futureTasks.size
                )
            }
            if (taskScope.futureTasks.isNotEmpty()) {
                item {
                    UpcomingTaskSummary(
                        tasks = taskScope.futureTasks,
                        onOpenTaskEditor = onOpenTaskEditor,
                        onToggleTask = onToggleTask
                    )
                }
            }
            if (taskScope.overdueActiveTasks.isNotEmpty()) {
                item {
                    OverdueTaskSummary(
                        tasks = taskScope.overdueActiveTasks,
                        onOpenTaskEditor = onOpenTaskEditor,
                        onToggleTask = onToggleTask
                    )
                }
            }
            if (sections.isEmpty()) {
                item {
                    TodoEmptyState()
                }
            }
            sections.forEach { section ->
                item {
                    val title = if (section.status == FrontendTaskStatus.ACTIVE) "今日待办" else "今日已完成"
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TodoSectionHeader(title = title, count = section.tasks.size)
                        section.tasks.forEach { task ->
                            FrontendTaskCard(task, { onOpenTaskEditor(task.id) }) { onToggleTask(task) }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onOpenTaskEditor: (String) -> Unit = {},
    onOpenExistingTask: (String) -> Unit = {},
    authTokenStore: AuthTokenStore? = null
) {
    val tasks by FrontendMockStore.tasks.collectAsState()

    LaunchedEffect(authTokenStore) {
        if (authTokenStore != null && SupabaseProvider.hasCloudConfig()) {
            SupabaseTaskRepository(authTokenStore).fetchTaskModels().onSuccess { remoteTasks ->
                FrontendMockStore.setTasks(remoteTasks.map { it.toFrontendTask() })
            }
        }
    }

    MultiViewCalendarScreen(
        tasks = tasks,
        onCreateTask = { onOpenTaskEditor(it.toString()) },
        onOpenTask = onOpenExistingTask
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuadrantScreen(
    onOpenQuadrantCreate: (Int, Int) -> Unit = { _, _ -> },
    onOpenTaskEditor: (String?) -> Unit = {},
    authTokenStore: AuthTokenStore? = null
) {
    val context = LocalContext.current
    val tasks by FrontendMockStore.tasks.collectAsState()
    val taskRepository = remember(authTokenStore) {
        authTokenStore?.takeIf { SupabaseProvider.hasCloudConfig() }?.let { SupabaseTaskRepository(it) }
    }
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val taskScope = remember(tasks, today) { buildFrontendTodayTaskScope(tasks, today) }
    val quadrants = remember(taskScope.todayTasks) { buildFrontendQuadrants(taskScope.todayTasks) }
    val orderedQuadrants = quadrants.sortedWith(compareByDescending<FrontendQuadrant> { it.tasks.isNotEmpty() }.thenByDescending { it.tasks.size })
    val reminderScheduler = remember(context) { TaskReminderScheduler(context) }
    val onToggleTask: (FrontendTask) -> Unit = remember(taskRepository, scope, reminderScheduler) {
        { task -> toggleFrontendTaskCompletion(task, taskRepository, reminderScheduler, scope) }
    }

    LaunchedEffect(taskRepository) {
        if (taskRepository != null) {
            taskRepository.fetchTaskModels().onSuccess { remoteTasks ->
                FrontendMockStore.setTasks(remoteTasks.map { it.toFrontendTask() })
                reminderScheduler.reconcile(remoteTasks)
            }
        }
    }

    AppScreenScaffold(title = TEXT_QUADRANT, subtitle = "\u53ea\u770b\u4eca\u5929\uff0c\u8ba9\u8f7b\u91cd\u7f13\u6025\u4e00\u773c\u53ef\u89c1") { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (taskScope.overdueActiveTasks.isNotEmpty()) {
                item {
                    OverdueTaskSummary(
                        tasks = taskScope.overdueActiveTasks,
                        onOpenTaskEditor = onOpenTaskEditor,
                        onToggleTask = onToggleTask
                    )
                }
            }
            item { QuadrantBoard(orderedQuadrants, onOpenQuadrantCreate) }
            if (taskScope.todayTasks.isEmpty()) {
                item {
                    Text(
                        text = "\u4eca\u5929\u8fd8\u6ca1\u6709\u56db\u8c61\u9650\u4efb\u52a1\uff0c\u70b9\u51fb\u4e0a\u65b9\u533a\u57df\u5373\u53ef\u5feb\u901f\u65b0\u5efa\u3002",
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(orderedQuadrants.filter { it.tasks.isNotEmpty() }) { quadrant ->
                QuadrantListSection(quadrant, onToggleTask)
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
    authTokenStore: com.schedule.app.data.auth.AuthTokenStore? = null,
    themeMode: ThemeMode = ThemeMode.System,
    onThemeModeChange: (ThemeMode) -> Unit = {}
) {
    val context = LocalContext.current
    val authState by authTokenStore?.authState?.collectAsState() ?: remember {
        mutableStateOf(com.schedule.app.data.auth.AuthState(isLoggedIn = false, userId = null, email = null))
    }
    var showLoginDialog by remember { mutableStateOf(false) }
    var showSignUpDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var isEditingNickname by remember { mutableStateOf(false) }
    var isSavingNickname by remember { mutableStateOf(false) }
    var nicknameDraft by remember(authState.email, authState.nickname) {
        mutableStateOf(authState.nickname ?: authState.email.orEmpty())
    }
    var profileNotice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val authRepository = remember {
        SupabaseAuthRepository(SupabaseProvider.url, SupabaseProvider.publishableKey)
    }
    val reminderScheduler = remember(context) { TaskReminderScheduler(context) }

    LaunchedEffect(authState.isLoggedIn, authState.email) {
        val accessToken = authTokenStore?.getAccessToken()
        if (!authState.isLoggedIn || accessToken.isNullOrBlank()) return@LaunchedEffect
        authRepository.fetchCurrentUser(accessToken)
            .onSuccess { user ->
                user.resolvedNickname()
                    ?.takeIf { it != authState.nickname }
                    ?.let(authTokenStore::saveNickname)
            }
    }

    if (showLoginDialog && authTokenStore != null) {
        LoginDialog(
            authTokenStore = authTokenStore,
            onDismiss = { showLoginDialog = false },
            onSuccess = { showLoginDialog = false }
        )
    }
    if (showSignUpDialog && authTokenStore != null) {
        SignUpDialog(
            authTokenStore = authTokenStore,
            onDismiss = { showSignUpDialog = false },
            onSuccess = { showSignUpDialog = false }
        )
    }
    if (showChangePasswordDialog && authTokenStore != null) {
        ChangePasswordDialog(
            authTokenStore = authTokenStore,
            onDismiss = { showChangePasswordDialog = false }
        )
    }
    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isDeletingAccount) showDeleteAccountDialog = false
            },
            title = { Text("永久注销账号") },
            text = {
                Text("注销后，该账号的任务、分类、重复规则和设置都会永久删除，无法恢复。")
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = {
                        val tokenStore = authTokenStore
                        if (tokenStore == null) {
                            showDeleteAccountDialog = false
                            profileNotice = "登录已过期，请重新登录后再注销"
                            return@TextButton
                        }
                        isDeletingAccount = true
                        scope.launch {
                            authRepository.deleteCurrentUser(tokenStore)
                                .onSuccess {
                                    reminderScheduler.cancelAll()
                                    FrontendMockStore.setTasks(emptyList())
                                    tokenStore.clearDeletedAccount()
                                    showDeleteAccountDialog = false
                                }
                                .onFailure { error ->
                                    profileNotice = error.message ?: "注销账号失败，请稍后再试"
                                }
                            isDeletingAccount = false
                        }
                    }
                ) {
                    Text(
                        if (isDeletingAccount) "正在注销..." else "永久注销",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { showDeleteAccountDialog = false }
                ) {
                    Text("取消")
                }
            }
        )
    }

    AppScreenScaffold(
        title = TEXT_PROFILE,
        subtitle = if (authState.isLoggedIn) "账户与外观设置" else "登录后管理你的日迹"
    ) { innerPadding ->
        if (authState.isLoggedIn) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SettingsGroup(title = "账户") {
                        ProfileSettingRow(
                            icon = Icons.Outlined.Person,
                            iconColor = CutePink,
                            title = authState.nickname ?: authState.email.orEmpty(),
                            note = authState.email.orEmpty(),
                            trailingText = "已登录",
                            onClick = { isEditingNickname = !isEditingNickname }
                        )
                        if (isEditingNickname) {
                            ProfileInlineEditor(
                                value = nicknameDraft,
                                isSaving = isSavingNickname,
                                onValueChange = {
                                    nicknameDraft = it
                                    profileNotice = null
                                },
                                onSave = {
                                    val nickname = nicknameDraft.trim().ifBlank { authState.email.orEmpty() }
                                    val accessToken = authTokenStore?.getAccessToken()
                                    if (accessToken.isNullOrBlank()) {
                                        profileNotice = "登录已过期，请重新登录后再保存昵称"
                                    } else {
                                        isSavingNickname = true
                                        scope.launch {
                                            authRepository.updateNickname(accessToken, nickname)
                                                .onSuccess { user ->
                                                    val syncedNickname = user.resolvedNickname() ?: nickname
                                                    authTokenStore?.saveNickname(syncedNickname)
                                                    nicknameDraft = syncedNickname
                                                    isEditingNickname = false
                                                    profileNotice = "昵称已保存"
                                                }
                                                .onFailure { error ->
                                                    profileNotice = error.message ?: "昵称保存失败，请稍后再试"
                                                }
                                            isSavingNickname = false
                                        }
                                    }
                                }
                            )
                        }
                        SettingsDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.Lock,
                            iconColor = CuteBlue,
                            title = "修改密码",
                            note = "保护你的账号与云端任务",
                            onClick = { showChangePasswordDialog = true }
                        )
                        SettingsDivider()
                        ProfileSettingRow(
                            icon = Icons.AutoMirrored.Outlined.Logout,
                            iconColor = MaterialTheme.colorScheme.error,
                            title = "退出登录",
                            note = "退出当前账号",
                            destructive = true,
                            onClick = {
                                reminderScheduler.cancelAll()
                                FrontendMockStore.setTasks(emptyList())
                                authTokenStore?.clearTokens()
                            }
                        )
                        SettingsDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.DeleteForever,
                            iconColor = MaterialTheme.colorScheme.error,
                            title = "注销账号",
                            note = "永久删除账号及全部数据",
                            destructive = true,
                            onClick = { showDeleteAccountDialog = true }
                        )
                        if (!profileNotice.isNullOrBlank()) {
                            Text(
                                text = profileNotice.orEmpty(),
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                item {
                    SettingsGroup(title = "外观") {
                        ProfileSettingRow(
                            icon = Icons.Outlined.DarkMode,
                            iconColor = CutePink,
                            title = "外观模式",
                            note = "跟随系统、浅色或深色",
                            trailingText = themeModeLabel(themeMode),
                            showChevron = false
                        )
                        ThemeModeSelector(
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SettingsGroup(title = "账户") {
                        ProfileSettingRow(
                            icon = Icons.Outlined.Person,
                            iconColor = CutePink,
                            title = "登录",
                            note = "登录后管理任务与账号",
                            onClick = { showLoginDialog = true }
                        )
                        SettingsDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.Public,
                            iconColor = CuteBlue,
                            title = "注册账号",
                            note = "使用邮箱创建 DayTrace 账号",
                            onClick = { showSignUpDialog = true }
                        )
                    }
                }
                item {
                    SettingsGroup(title = "外观") {
                        ProfileSettingRow(
                            icon = Icons.Outlined.DarkMode,
                            iconColor = CutePink,
                            title = "外观模式",
                            note = "登录前也可以调整显示模式",
                            trailingText = themeModeLabel(themeMode),
                            showChevron = false
                        )
                        ThemeModeSelector(themeMode, onThemeModeChange)
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountSummaryCard(
    nickname: String,
    email: String,
    nicknameDraft: String,
    isEditingNickname: Boolean,
    isSavingNickname: Boolean,
    profileNotice: String?,
    onStartEditNickname: () -> Unit,
    onNicknameChange: (String) -> Unit,
    onSaveNickname: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "\u8d26\u6237\u4fe1\u606f",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                StatusPill("\u5df2\u767b\u5f55", CuteMint)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        nickname.ifBlank { email.ifBlank { "DayTrace \u7528\u6237" } },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onStartEditNickname, enabled = !isSavingNickname) {
                        Text("\u4fee\u6539\u6635\u79f0")
                    }
                }
                Text(
                    email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isEditingNickname) {
                OutlinedTextField(
                    value = nicknameDraft,
                    onValueChange = onNicknameChange,
                    label = { Text("\u6635\u79f0") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = onSaveNickname,
                    enabled = !isSavingNickname,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(if (isSavingNickname) "保存中..." else "\u4fdd\u5b58\u6635\u79f0")
                }
            }
            if (!profileNotice.isNullOrBlank()) {
                Text(
                    text = profileNotice,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}


@Composable
private fun AccountHeroCard(
    nickname: String,
    email: String,
    nicknameDraft: String,
    isEditingNickname: Boolean,
    profileNotice: String?,
    onStartEditNickname: () -> Unit,
    onNicknameChange: (String) -> Unit,
    onSaveNickname: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "账户概览",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        nickname.ifBlank { email.ifBlank { "DayTrace 用户" } },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onStartEditNickname) {
                        Text("\u4fee\u6539\u6635\u79f0")
                    }
                    Text(
                        email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill("已登录", CuteMint)
            }

            if (isEditingNickname) {
                OutlinedTextField(
                    value = nicknameDraft,
                    onValueChange = onNicknameChange,
                    label = { Text("\u6635\u79f0") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = onSaveNickname,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("\u4fdd\u5b58\u6635\u79f0")
                }
            }
            if (!profileNotice.isNullOrBlank()) {
                Text(
                    text = profileNotice,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill("云端存储", CuteBlue)
                StatusPill("安全存储", CutePink)
            }
        }
    }
}

@Composable
private fun GuestProfileCard() {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "\u5f00\u542f\u4f60\u7684 DayTrace \u8d26\u6237",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "\u4f7f\u7528\u90ae\u7bb1\u548c\u5bc6\u7801\u6ce8\u518c\u5373\u53ef\u4f7f\u7528\u3002\u767b\u5f55\u540e\u53ef\u4ee5\u7ba1\u7406\u6635\u79f0\u3001\u5b89\u5168\u548c\u504f\u597d\u8bbe\u7f6e\u3002",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill("邮箱注册", CuteBlue)
                StatusPill("安全存储", CuteMint)
            }
        }
    }
}

@Composable
private fun StatusPill(
    label: String,
    accentColor: Color
) {
    Surface(
        shape = StickerPillShape,
        color = accentColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.18f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 8.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            shadowElevation = 2.dp
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun ProfileSettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    note: String,
    trailingText: String? = null,
    showChevron: Boolean = true,
    destructive: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val rowModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier = rowModifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (destructive) MaterialTheme.colorScheme.error else iconColor,
            modifier = Modifier.size(26.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            if (note.isNotBlank()) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showChevron && onClick != null) {
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 58.dp, end = 18.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    )
}

@Composable
private fun ProfileInlineEditor(
    value: String,
    isSaving: Boolean,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier.padding(start = 58.dp, end = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("昵称") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onSave,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(if (isSaving) "保存中..." else "保存昵称")
        }
    }
}

@Composable
private fun SettingInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    note: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(9.dp).size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    note: String,
    actionLabel: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(9.dp).size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 0.24f else 0.12f)),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Text(actionLabel)
        }
    }
}

@Composable
private fun ThemeModeSelector(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    Column(
        modifier = Modifier.padding(start = 58.dp, end = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(ThemeMode.System, ThemeMode.Light, ThemeMode.Dark).forEach { mode ->
                FilterChip(
                    selected = themeMode == mode,
                    onClick = { onThemeModeChange(mode) },
                    label = { Text(themeModeLabel(mode)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScreenScaffold(
    title: String,
    subtitle: String?,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!subtitle.isNullOrBlank()) {
                            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = actions,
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
    actionLabel: String,
    onAction: () -> Unit
) {
    Button(
        onClick = onAction,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = DayTraceShapes.Control,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 1.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(20.dp))
        Text(
            actionLabel,
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TodoOverview(
    activeCount: Int,
    completedCount: Int,
    futureCount: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = DayTraceShapes.Content,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TodoOverviewItem(
                label = "今日待办",
                value = activeCount,
                accent = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            TodoOverviewDivider()
            TodoOverviewItem(
                label = "今日完成",
                value = completedCount,
                accent = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            TodoOverviewDivider()
            TodoOverviewItem(
                label = "未来任务",
                value = futureCount,
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TodoOverviewItem(
    label: String,
    value: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TodoOverviewDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.38f))
    )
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
    val completed = task.status == FrontendTaskStatus.COMPLETED
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (completed) 0.72f else 1f)
            .clickable(onClick = onClick),
        shape = DayTraceShapes.Content,
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (completed) 0.58f else 0.86f),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = if (completed) 0.22f else 0.38f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .background(colorFromHex(task.colorHex), RoundedCornerShape(4.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Text(
                    text = buildString {
                        append(if (task.isAllDay) "全天" else task.timeLabel.orEmpty())
                        if (isNotEmpty()) append("  ·  ")
                        append(task.dateLabel)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(48.dp)
            ) {
                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    color = if (completed) {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                    } else {
                        Color.Transparent
                    },
                    border = BorderStroke(
                        1.5.dp,
                        if (completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    if (completed) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "标记为未完成",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "",
                                modifier = Modifier.semantics {
                                    contentDescription = "标记为已完成"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingTaskSummary(
    tasks: List<FrontendTask>,
    onOpenTaskEditor: (String?) -> Unit,
    onToggleTask: (FrontendTask) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "future-task-arrow"
    )
    TodoSectionSurface {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "未来任务",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${tasks.size} 项",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = if (expanded) "收起未来任务" else "展开未来任务",
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(arrowRotation),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tasks.forEach { task ->
                        FrontendTaskCard(task, { onOpenTaskEditor(task.id) }) { onToggleTask(task) }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverdueTaskSummary(
    tasks: List<FrontendTask>,
    onOpenTaskEditor: (String?) -> Unit,
    onToggleTask: (FrontendTask) -> Unit
) {
    TodoSectionSurface {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("\u8fc7\u671f\u672a\u5b8c\u6210", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "\u5b83\u4eec\u4e0d\u4f1a\u6df7\u5165\u4eca\u5929\uff0c\u4f46\u4f1a\u5728\u8fd9\u91cc\u8f7b\u63d0\u9192\u4f60\u5904\u7406\u3002",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "${tasks.size} \u9879",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tasks.take(3).forEach { task ->
                    FrontendTaskCard(task, { onOpenTaskEditor(task.id) }) { onToggleTask(task) }
                }
            }
            if (tasks.size > 3) {
                Text("\u8fd8\u6709 ${tasks.size - 3} \u9879\u8fc7\u671f\u4efb\u52a1\uff0c\u53ef\u5728\u5168\u90e8\u6216\u65e5\u5386\u89c6\u56fe\u4e2d\u7ee7\u7eed\u6574\u7406\u3002", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TodoSectionSurface(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = DayTraceShapes.Content,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f))
    ) {
        Column(modifier = Modifier.padding(DayTraceSpacing.Content)) {
            content()
        }
    }
}

@Composable
private fun TodoEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "今天没有待办",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "给自己留一点从容，或者创建一项新任务。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TodoSectionHeader(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyFocusCard(
    title: String,
    note: String
) {
    StickerSurface {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(note, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    quadrant: FrontendQuadrant,
    onToggleTask: (FrontendTask) -> Unit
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
                    QuadrantTaskRow(task) { onToggleTask(task) }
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

private fun toggleFrontendTaskCompletion(
    task: FrontendTask,
    taskRepository: SupabaseTaskRepository?,
    reminderScheduler: TaskReminderScheduler,
    scope: kotlinx.coroutines.CoroutineScope
) {
    val previousStatus = task.status
    val nextStatus = if (task.status == FrontendTaskStatus.COMPLETED) FrontendTaskStatus.ACTIVE else FrontendTaskStatus.COMPLETED
    FrontendMockStore.updateTaskStatus(task.id, nextStatus)
    val updatedTask = task.toDomainTask().copy(
        status = if (nextStatus == FrontendTaskStatus.COMPLETED) TaskStatus.COMPLETED else TaskStatus.ACTIVE
    )
    reminderScheduler.schedule(updatedTask)

    if (taskRepository == null) {
        return
    }

    scope.launch {
        taskRepository.updateTask(updatedTask).onFailure {
            FrontendMockStore.updateTaskStatus(task.id, previousStatus)
            reminderScheduler.schedule(task.toDomainTask())
        }
    }
}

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
