package com.schedule.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schedule.app.R
import com.schedule.app.data.SupabaseCategoryRepository
import com.schedule.app.data.SupabaseProvider
import com.schedule.app.data.SupabaseTaskRepository
import com.schedule.app.domain.model.Category
import com.schedule.app.domain.model.TaskStatus
import com.schedule.app.ui.theme.ScheduleTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val editorFallbackCategories = emptyList<Category>()

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorScreen(
    taskId: String? = null,
    defaultDate: String? = null,
    defaultImportanceLevel: Int = 0,
    defaultUrgencyLevel: Int = 0,
    onBack: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val useMockMode = isPreview || !SupabaseProvider.hasCloudConfig()
    val context = LocalContext.current
    val taskRepository = remember { SupabaseTaskRepository() }
    val categoryRepository = remember { SupabaseCategoryRepository() }
    val scope = rememberCoroutineScope()

    var categories by remember { mutableStateOf(emptyList<Category>()) }
    var editorState by remember { mutableStateOf(rememberTaskEditorState()) }
    var currentTaskId by remember { mutableStateOf<String?>(null) }
    var dateText by remember { mutableStateOf(defaultDate ?: LocalDate.now().toString()) }
    var timeText by remember { mutableStateOf("") }
    var isTimeSheetVisible by remember { mutableStateOf(false) }
    var sheetTimeSelection by remember {
        mutableStateOf(ChineseTwelveHourSelection(DayPeriod.AM, 9, 30))
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isDateSheetVisible by remember { mutableStateOf(false) }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val invalidTimeMessage = stringResource(R.string.task_editor_invalid_time)

    val openDatePicker = { isDateSheetVisible = true }

    val openTimePicker = {
        val selectedTime = editorState.taskTime ?: LocalTime.of(9, 30)
        sheetTimeSelection = selectedTime.toChineseTwelveHourSelection()
        isTimeSheetVisible = true
    }

    LaunchedEffect(taskId, defaultDate, defaultImportanceLevel, defaultUrgencyLevel) {
        if (useMockMode) {
            categories = editorFallbackCategories
            val mockTask = FrontendMockStore.findTask(taskId)
            currentTaskId = mockTask?.id
            editorState = if (mockTask != null) {
                rememberTaskEditorState(mockTask.toDomainTask())
            } else {
                rememberTaskEditorState().copy(
                    categoryId = categories.firstOrNull()?.id ?: "work",
                    taskDate = parseDefaultDate(defaultDate)
                ).withPriority(defaultImportanceLevel, defaultUrgencyLevel)
            }
            dateText = editorState.taskDate.toString()
            timeText = formatChineseTwelveHourTime(editorState.taskTime)
            isLoading = false
            errorMessage = null
            return@LaunchedEffect
        }

        isLoading = true
        errorMessage = null
        val loadedCategories = categoryRepository.fetchCategories().getOrElse {
            errorMessage = it.message
            emptyList()
        }
        categories = loadedCategories.ifEmpty { editorFallbackCategories }

        if (taskId.isNullOrBlank()) {
            currentTaskId = null
            editorState = rememberTaskEditorState().copy(
                categoryId = categories.firstOrNull()?.id ?: "work",
                taskDate = parseDefaultDate(defaultDate)
            ).withPriority(defaultImportanceLevel, defaultUrgencyLevel)
        } else {
            taskRepository.fetchTaskModels()
                .onSuccess { tasks ->
                    val currentTask = tasks.firstOrNull { it.id == taskId }
                    currentTaskId = currentTask?.id
                    editorState = currentTask?.let(::rememberTaskEditorState)
                        ?: rememberTaskEditorState().copy(
                            categoryId = categories.firstOrNull()?.id ?: "work",
                            taskDate = parseDefaultDate(defaultDate)
                        ).withPriority(defaultImportanceLevel, defaultUrgencyLevel)
                }
                .onFailure {
                    errorMessage = it.message
                    currentTaskId = null
                    editorState = rememberTaskEditorState().copy(
                        categoryId = categories.firstOrNull()?.id ?: "work",
                        taskDate = parseDefaultDate(defaultDate)
                    ).withPriority(defaultImportanceLevel, defaultUrgencyLevel)
                }
        }

        dateText = editorState.taskDate.toString()
        timeText = formatChineseTwelveHourTime(editorState.taskTime)
        isLoading = false
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(
                                if (taskId.isNullOrBlank()) R.string.task_editor_title_create
                                else R.string.task_editor_title_edit
                            ),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "和原型保持一致的输入层次与视觉节奏",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("任务信息", style = MaterialTheme.typography.titleMedium)
                        Text("标题、分类、日期和优先级会在这里一次性完成配置。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = editorState.title,
                        onValueChange = { editorState = editorState.copy(title = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.task_editor_title_label)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editorState.description,
                        onValueChange = { editorState = editorState.copy(description = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.task_editor_description_label)) },
                        minLines = 3
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = stringResource(R.string.task_editor_category_label))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = editorState.categoryId.isNullOrBlank(),
                                onClick = { editorState = editorState.copy(categoryId = null) },
                                label = { Text(stringResource(R.string.task_editor_category_none)) },
                                colors = editorChipColors()
                            )
                            categories.forEach { category ->
                                FilterChip(
                                    selected = editorState.categoryId == category.id,
                                    onClick = { editorState = editorState.copy(categoryId = category.id) },
                                    label = { Text(category.name) },
                                    colors = editorChipColors()
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PickerField(
                            label = stringResource(R.string.task_editor_date_label),
                            value = dateText,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = openDatePicker),
                            supportingText = stringResource(R.string.task_editor_date_hint),
                            enabled = true
                        )
                        PickerField(
                            label = stringResource(R.string.task_editor_time_label),
                            value = timeText,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = !editorState.isAllDay, onClick = openTimePicker),
                            supportingText = stringResource(R.string.task_editor_time_hint),
                            enabled = !editorState.isAllDay
                        )
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = editorState.isAllDay,
                            onClick = {
                                val nextAllDay = !editorState.isAllDay
                                val restoredTime = if (nextAllDay) null else editorState.taskTime ?: LocalTime.of(9, 30)
                                editorState = editorState.copy(
                                    isAllDay = nextAllDay,
                                    taskTime = restoredTime
                                )
                                timeText = if (nextAllDay) "" else formatChineseTwelveHourTime(restoredTime)
                            },
                            label = { Text(stringResource(R.string.task_editor_all_day)) },
                            colors = editorChipColors()
                        )
                        FilterChip(
                            selected = editorState.importanceLevel == 1,
                            onClick = {
                                editorState = editorState.withPriority(
                                    importanceLevel = if (editorState.importanceLevel == 1) 0 else 1
                                )
                            },
                            label = { Text(stringResource(R.string.task_editor_importance_label)) },
                            colors = editorChipColors()
                        )
                        FilterChip(
                            selected = editorState.urgencyLevel == 1,
                            onClick = {
                                editorState = editorState.withPriority(
                                    urgencyLevel = if (editorState.urgencyLevel == 1) 0 else 1
                                )
                            },
                            label = { Text(stringResource(R.string.task_editor_urgency_label)) },
                            colors = editorChipColors()
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("任务颜色")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MorandiTaskColors.customPalette.forEach { color ->
                                FilterChip(
                                    selected = editorState.displayColor.equals(color, ignoreCase = true),
                                    onClick = { editorState = editorState.withManualColor(color) },
                                    label = { Text(morandiColorLabel(color)) },
                                    leadingIcon = {
                                        androidx.compose.foundation.layout.Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .background(parseColor(color), CircleShape)
                                        )
                                    },
                                    colors = editorChipColors()
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (editorState.colorMode == TaskColorMode.RECOMMENDED) "当前使用系统推荐色" else "当前使用手动颜色",
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (editorState.colorMode == TaskColorMode.MANUAL) {
                                TextButton(onClick = { editorState = editorState.resetToRecommendedColor() }) {
                                    Text("恢复推荐色")
                                }
                            }
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Text(text = errorMessage.orEmpty(), color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    }
                }
            }

            Button(
                onClick = {
                    val parsedDate = editorState.taskDate
                    val parsedTime = if (editorState.isAllDay) null else editorState.taskTime

                    when {
                        !editorState.isReadyToSave() -> errorMessage = editorState.validationMessage()
                        !editorState.isAllDay && parsedTime == null -> errorMessage = invalidTimeMessage
                        else -> {
                            if (useMockMode) {
                                val mockTask = FrontendTask(
                                    id = currentTaskId ?: editorState.taskId ?: "mock-${System.currentTimeMillis()}",
                                    title = editorState.title.trim(),
                                    description = editorState.description.trim(),
                                    categoryId = editorState.categoryId ?: "work",
                                    dateLabel = parsedDate.toString(),
                                    timeLabel = parsedTime?.format(timeFormatter),
                                    isAllDay = editorState.isAllDay,
                                    status = if (editorState.status == TaskStatus.COMPLETED) FrontendTaskStatus.COMPLETED else FrontendTaskStatus.ACTIVE,
                                    colorHex = editorState.displayColor ?: MorandiTaskColors.normal,
                                    isImportant = editorState.importanceLevel > 0,
                                    isUrgent = editorState.urgencyLevel > 0
                                )
                                FrontendMockStore.upsertTask(mockTask)
                                onBack()
                                return@Button
                            }

                            scope.launch {
                                isSaving = true
                                errorMessage = null
                                val payload = editorState.copy(taskDate = parsedDate, taskTime = parsedTime)
                                    .toTask(sortOrder = 1.0)
                                    .copy(
                                        id = currentTaskId ?: editorState.taskId ?: "task-${System.currentTimeMillis()}",
                                        status = editorState.status
                                    )

                                val result = if (taskId.isNullOrBlank() && currentTaskId == null) {
                                    taskRepository.createTask(payload)
                                } else {
                                    taskRepository.updateTask(payload)
                                }
                                result.onSuccess { onBack() }.onFailure { errorMessage = it.message }
                                isSaving = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = stringResource(
                        if (taskId.isNullOrBlank()) R.string.task_editor_action_create
                        else R.string.task_editor_action_update
                    )
                )
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving,
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(stringResource(R.string.common_cancel))
            }
        }

        if (isDateSheetVisible) {
            DateWheelBottomSheet(
                initialDate = editorState.taskDate,
                onDismiss = { isDateSheetVisible = false },
                onConfirm = { pickedDate ->
                    editorState = editorState.copy(taskDate = pickedDate)
                    dateText = pickedDate.toString()
                    errorMessage = null
                    isDateSheetVisible = false
                }
            )
        }

        if (isTimeSheetVisible) {
            TimeWheelBottomSheet(
                initialSelection = sheetTimeSelection,
                onDismiss = { isTimeSheetVisible = false },
                onConfirm = { selection ->
                    val pickedTime = selection.toLocalTime()
                    sheetTimeSelection = selection
                    editorState = editorState.copy(taskTime = pickedTime, isAllDay = false)
                    timeText = formatChineseTwelveHourTime(pickedTime)
                    errorMessage = null
                    isTimeSheetVisible = false
                }
            )
        }
    }
}

private fun parseDefaultDate(defaultDate: String?): LocalDate =
    runCatching { defaultDate?.let(LocalDate::parse) }.getOrNull() ?: LocalDate.now()

@Composable
private fun PickerField(
    label: String,
    value: String,
    supportingText: String,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = if (enabled) androidx.compose.material3.MaterialTheme.colorScheme.outline
                    else androidx.compose.material3.MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(20.dp)
                )
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            Text(
                text = value.ifBlank { "请选择" },
                color = if (enabled) androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = supportingText,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeWheelBottomSheet(
    initialSelection: ChineseTwelveHourSelection,
    onDismiss: () -> Unit,
    onConfirm: (ChineseTwelveHourSelection) -> Unit
) {
    var dayPeriod by remember(initialSelection) { mutableStateOf(initialSelection.dayPeriod) }
    var hour by remember(initialSelection) { mutableStateOf(initialSelection.hour) }
    var minute by remember(initialSelection) { mutableStateOf(initialSelection.minute) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .width(64.dp)
                    .height(5.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
                TextButton(onClick = { onConfirm(ChineseTwelveHourSelection(dayPeriod, hour, minute)) }) {
                    Text("确定")
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "选择时间",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "上下滑动选择上午下午、小时和分钟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(28.dp),
                tonalElevation = 2.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WheelPickerColumn(
                        title = "时段",
                        values = listOf("上午", "下午"),
                        selectedIndex = if (dayPeriod == DayPeriod.AM) 0 else 1,
                        modifier = Modifier.weight(1f),
                        onValueSelected = { dayPeriod = if (it == 0) DayPeriod.AM else DayPeriod.PM }
                    )
                    WheelPickerColumn(
                        title = "时",
                        values = (1..12).map { "%02d".format(it) },
                        selectedIndex = hour - 1,
                        modifier = Modifier.weight(1f),
                        onValueSelected = { hour = it + 1 }
                    )
                    WheelPickerColumn(
                        title = "分",
                        values = (0..59).map { "%02d".format(it) },
                        selectedIndex = minute,
                        modifier = Modifier.weight(1f),
                        onValueSelected = { minute = it }
                    )
                }
            }

            Text(
                text = "当前时间：${formatChineseTwelveHourTime(ChineseTwelveHourSelection(dayPeriod, hour, minute).toLocalTime())}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateWheelBottomSheet(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    var selectedYear by remember(initialDate) { mutableIntStateOf(initialDate.year) }
    var selectedMonth by remember(initialDate) { mutableIntStateOf(initialDate.monthValue) }
    var selectedDay by remember(initialDate) { mutableIntStateOf(initialDate.dayOfMonth) }

    val yearRange = remember { (LocalDate.now().year - 5..LocalDate.now().year + 5).toList() }
    val monthValues = remember { (1..12).map { "%02d月".format(it) } }
    val maxDay = remember(selectedYear, selectedMonth) {
        val isLeap = (selectedYear % 4 == 0 && selectedYear % 100 != 0) || (selectedYear % 400 == 0)
        when (selectedMonth) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            else -> if (isLeap) 29 else 28
        }
    }
    val dayValues = remember(maxDay) { (1..maxDay).map { "%02d日".format(it) } }
    val effectiveDay = selectedDay.coerceAtMost(maxDay)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .width(64.dp)
                    .height(5.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
                TextButton(onClick = { onConfirm(LocalDate.of(selectedYear, selectedMonth, effectiveDay)) }) {
                    Text("确定")
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "选择日期",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "上下滑动选择年、月和日",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(28.dp),
                tonalElevation = 2.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WheelPickerColumn(
                        title = "年",
                        values = yearRange.map { it.toString() },
                        selectedIndex = yearRange.indexOf(selectedYear).coerceAtLeast(0),
                        modifier = Modifier.weight(1f),
                        onValueSelected = { selectedYear = yearRange[it] }
                    )
                    WheelPickerColumn(
                        title = "月",
                        values = monthValues,
                        selectedIndex = selectedMonth - 1,
                        modifier = Modifier.weight(1f),
                        onValueSelected = { selectedMonth = it + 1 }
                    )
                    WheelPickerColumn(
                        title = "日",
                        values = dayValues,
                        selectedIndex = (effectiveDay - 1).coerceIn(0, dayValues.lastIndex),
                        modifier = Modifier.weight(1f),
                        onValueSelected = { selectedDay = it + 1 }
                    )
                }
            }

            Text(
                text = "当前日期：${selectedYear}年${"%02d".format(selectedMonth)}月${"%02d".format(effectiveDay)}日",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthYearWheelBottomSheet(
    initialYearMonth: YearMonth,
    onDismiss: () -> Unit,
    onConfirm: (YearMonth) -> Unit
) {
    var selectedYear by remember(initialYearMonth) { mutableIntStateOf(initialYearMonth.year) }
    var selectedMonth by remember(initialYearMonth) { mutableIntStateOf(initialYearMonth.monthValue) }

    val yearRange = remember { (LocalDate.now().year - 10..LocalDate.now().year + 10).toList() }
    val monthValues = remember { (1..12).map { "%02d月".format(it) } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .width(64.dp)
                    .height(5.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
                TextButton(onClick = { onConfirm(YearMonth.of(selectedYear, selectedMonth)) }) {
                    Text("确定")
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "选择年月",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "上下滑动选择年份和月份",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(28.dp),
                tonalElevation = 2.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WheelPickerColumn(
                        title = "年",
                        values = yearRange.map { it.toString() },
                        selectedIndex = yearRange.indexOf(selectedYear).coerceAtLeast(0),
                        modifier = Modifier.weight(1f),
                        onValueSelected = { selectedYear = yearRange[it] }
                    )
                    WheelPickerColumn(
                        title = "月",
                        values = monthValues,
                        selectedIndex = selectedMonth - 1,
                        modifier = Modifier.weight(1f),
                        onValueSelected = { selectedMonth = it + 1 }
                    )
                }
            }

            Text(
                text = "当前：${selectedYear}年${"%02d".format(selectedMonth)}月",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun WheelPickerColumn(
    title: String,
    values: List<String>,
    selectedIndex: Int,
    onValueSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleItemsCount = 5
    val centerOffset = visibleItemsCount / 2
    val halfItemHeightPx = with(LocalDensity.current) { 22.dp.roundToPx() }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = selectedIndex.coerceAtLeast(0)
    )

    val safeIndex = remember(selectedIndex, values) { selectedIndex.coerceIn(0, values.lastIndex) }
    LaunchedEffect(safeIndex) {
        if (listState.firstVisibleItemIndex != safeIndex) {
            listState.animateScrollToItem(safeIndex)
        }
    }

    LaunchedEffect(listState, values) {
        snapshotFlow {
            val offsetAdjustment =
                if (listState.firstVisibleItemScrollOffset > halfItemHeightPx) 1 else 0
            (listState.firstVisibleItemIndex + offsetAdjustment)
                .coerceIn(0, values.lastIndex)
        }
            .distinctUntilChanged()
            .collect { onValueSelected(it) }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(androidx.compose.ui.Alignment.Center)
                        .fillMaxWidth()
                        .height(46.dp)
                        .padding(horizontal = 10.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f), RoundedCornerShape(16.dp))
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState,
                    flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    items(centerOffset) {
                        Box(modifier = Modifier.height(44.dp))
                    }
                    items(values.size) { index ->
                        val isSelected = index == selectedIndex.coerceIn(0, values.lastIndex)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Text(
                                text = values[index],
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                            )
                        }
                    }
                    items(centerOffset) {
                        Box(modifier = Modifier.height(44.dp))
                    }
                }
            }
        }
    }
}

private fun parseColor(value: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(value)) }.getOrElse { Color(0xFFA8B4BC) }

@Composable
private fun editorChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
    selectedLabelColor = MaterialTheme.colorScheme.primary,
    selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
    containerColor = MaterialTheme.colorScheme.surface,
    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
)

private fun morandiColorLabel(color: String): String =
    when (color.uppercase()) {
        MorandiTaskColors.lowPriority -> "低优先"
        MorandiTaskColors.normal -> "普通"
        MorandiTaskColors.important -> "重要"
        MorandiTaskColors.urgent -> "紧急"
        MorandiTaskColors.critical -> "重要且紧急"
        else -> "颜色"
    }

@Preview(showBackground = true, widthDp = 420, heightDp = 920)
@Composable
private fun TaskEditorCreatePreview() {
    ScheduleTheme { TaskEditorScreen() }
}
