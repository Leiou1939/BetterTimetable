package com.liangyuchen.timetable.ui

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.filled.Edit
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.animateContentSize
import androidx.compose.material3.Switch
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.foundation.layout.ColumnScope
import android.content.Context
import androidx.compose.material.icons.filled.Code
import android.net.Uri
import android.content.Intent
import android.provider.CalendarContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.key
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.TimePicker
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liangyuchen.timetable.AppViewModel
import com.liangyuchen.timetable.data.CalendarAccount
import com.liangyuchen.timetable.data.CalendarSync
import com.liangyuchen.timetable.data.Course
import com.liangyuchen.timetable.data.IcsExport
import com.liangyuchen.timetable.data.ScheduleCalc
import com.liangyuchen.timetable.data.ScheduleData
import com.liangyuchen.timetable.data.SyncSettings
import com.liangyuchen.timetable.data.SyncPrefs
import com.liangyuchen.timetable.school.School
import com.liangyuchen.timetable.data.at
import com.liangyuchen.timetable.update.UpdateInfo
import com.liangyuchen.timetable.update.UpdateDialog
import com.liangyuchen.timetable.update.UpdateChecker
import com.liangyuchen.timetable.update.AutoUpdateCheck
import com.liangyuchen.timetable.update.UpdateAvailableDialog
import com.liangyuchen.timetable.update.UpdateSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** 权限通过后要继续执行的动作。 */
enum class PendingCalendarAction { SYNC, EXPORT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    viewModel: AppViewModel,
    context: Context,
    pendingCalendarAction: PendingCalendarAction?,
    onCalendarPermissionNeeded: (PendingCalendarAction) -> Unit,
    onCalendarActionFinished: () -> Unit,
) {
    val data = viewModel.data
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val today = viewModel.today
    // 极窄屏（<340dp，如 320dp 老机型）顶栏放不下 4 个图标 + 周次条，
    // 此时把「导入 PDF」收进设置里（设置页一直有这一项）。
    val compactBar = LocalConfiguration.current.screenWidthDp < 340

    var selectedDay by remember { mutableStateOf(ScheduleCalc.dayIndexOf(today)) }
    var dayMode by remember { mutableStateOf(false) }
    var detailCourse by remember { mutableStateOf<Course?>(null) }
    var editMode by remember { mutableStateOf(false) }
    var editingCourse by remember { mutableStateOf<Course?>(null) }
    var pencilCenter by remember { mutableStateOf(Offset.Zero) }
    val editRipple = remember { androidx.compose.animation.core.Animatable(0f) }
    val editScope = androidx.compose.runtime.rememberCoroutineScope()
    var showSettings by remember { mutableStateOf(false) }
    var showCalendarPicker by remember { mutableStateOf(false) }
    var calendars by remember { mutableStateOf<List<CalendarAccount>>(emptyList()) }
    var syncPrefs by remember { mutableStateOf(SyncSettings.load(context)) }
    var syncing by remember { mutableStateOf(false) }
    var showSchoolPicker by remember { mutableStateOf(false) }
    var pendingSchool by remember { mutableStateOf(viewModel.importSchool) }
    var showFeedback by remember { mutableStateOf(false) }
    var showSchoolRequest by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var pendingUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var updateToInstall by remember { mutableStateOf<UpdateInfo?>(null) }

    // 启动时自动检查：有新版本就弹窗（版本号 + 更新内容 + 立即更新/下次再说）
    AutoUpdateCheck(context = context) { info ->
        pendingUpdate = info
    }
    pendingUpdate?.let { info ->
        UpdateAvailableDialog(
            info = info,
            onUpdate = {
                pendingUpdate = null
                updateToInstall = info          // 进对话框后直接开始下载，不用再点一次
                showUpdateDialog = true
            },
            onLater = {
                UpdateSettings.markSkipped(context, info.versionCode)
                pendingUpdate = null
            },
        )
    }

    // 选择课表 PDF 并导入
    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.startImport(uri, pendingSchool)
    }

    /**
     * 把当前课表写进系统日历。
     * 注意：这里始终用 `viewModel.data`（而不是组合时捕获的 data），
     * 否则「导入后自动同步」会把上一份课表写进日历。
     */
    val runSync: (CalendarAccount) -> Unit = remember(context, viewModel) {
        { account ->
            scope.launch {
                syncing = true
                val minutes = syncPrefs.reminderMinutes
                val result = withContext(Dispatchers.IO) {
                    runCatching { CalendarSync.sync(context, viewModel.data, account.id, minutes) }
                }
                syncing = false
                SyncSettings.saveCalendar(context, account.id, account.name)
                syncPrefs = SyncSettings.load(context)
                result.onSuccess { r ->
                    val text = buildString {
                        append("已写入 ").append(r.inserted).append(" 条日程")
                        if (r.reminders > 0) append("，").append(r.reminders).append(" 条带提醒")
                        if (r.reminderMinutes > 0) {
                            append("（提前 ").append(r.reminderMinutes).append(" 分钟）")
                        }
                        append(" → 「").append(account.name).append("」")
                        if (r.errors > 0) append("；失败 ").append(r.errors).append(" 条")
                        if (r.inserted > 0 && r.reminders == 0) {
                            append("。该日历不允许自定义提醒，已改为默认提醒")
                        }
                        if (r.firstDate != null) append("\n范围：").append(r.firstDate)
                            .append(" ~ ").append(r.lastDate)
                    }
                    val res = snackbar.showSnackbar(
                        message = text,
                        actionLabel = "换日历",
                        withDismissAction = true,
                        duration = SnackbarDuration.Long,
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        calendars = CalendarSync.listCalendars(context)
                        showCalendarPicker = true
                    }
                }.onFailure {
                    snackbar.showSnackbar(
                        "同步失败：${it.message ?: it.javaClass.simpleName}。" +
                            "请在系统设置里确认已允许「课程表」访问日历。",
                        duration = SnackbarDuration.Long,
                    )
                }
            }
        }
    }

    // 权限授予后继续
    LaunchedEffect(pendingCalendarAction) {
        when (pendingCalendarAction) {
            PendingCalendarAction.SYNC -> {
                calendars = CalendarSync.listCalendars(context)
                showCalendarPicker = true
            }
            PendingCalendarAction.EXPORT -> shareIcs(context, viewModel.data)
            null -> Unit
        }
        if (pendingCalendarAction != null) onCalendarActionFinished()
    }

    // 顶栏的同步按钮移到了设置里，这里保留同一套流程（权限 → 选日历 → 写入）
    val startCalendarSync: () -> Unit = {
        if (CalendarSync.hasPermission(context)) {
            val saved = syncPrefs
            if (saved.hasCalendar) {
                val account = CalendarSync.listCalendars(context)
                    .firstOrNull { it.id == saved.calendarId }
                if (account != null) {
                    runSync(account)
                } else {
                    calendars = CalendarSync.listCalendars(context)
                    showCalendarPicker = true
                }
            } else {
                calendars = CalendarSync.listCalendars(context)
                showCalendarPicker = true
            }
        } else {
            onCalendarPermissionNeeded(PendingCalendarAction.SYNC)
        }
    }

    // 进入编辑模式时，从铅笔按钮位置扩散一圈蓝色
    if (editRipple.value > 0f) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {},
        ) {
            val maxR = kotlin.math.hypot(size.width, size.height)
            drawCircle(
                color = Color(0x332C6BE4),
                radius = maxR * editRipple.value,
                center = pencilCenter,
            )
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                title = {
                    WeekIndicator(
                        week = viewModel.week,
                        isCurrentWeek = viewModel.week == viewModel.weekOfToday(),
                        compact = compactBar,
                        onPrevious = {
                            viewModel.previousWeek()
                            selectedDay = ScheduleCalc.dayIndexOf(today)
                        },
                        onNext = {
                            viewModel.nextWeek()
                            selectedDay = ScheduleCalc.dayIndexOf(today)
                        },
                        onBackToCurrentWeek = {
                            viewModel.goToToday()
                            selectedDay = ScheduleCalc.dayIndexOf(today)
                        },
                    )
                },
                actions = {
                    // 与左侧「下一周 ›」之间留出间距 + 一条竖分隔线，
                    // 让"翻周"和"功能按钮"在视觉与触控上分开，减少误点。
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp, end = 6.dp)
                            .width(1.dp)
                            .height(22.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    )
                    IconButton(onClick = {
                        dayMode = !dayMode
                    }) {
                        Icon(
                            if (dayMode) Icons.Filled.CalendarMonth else Icons.Filled.DateRange,
                            contentDescription = if (dayMode) "周视图" else "日视图",
                        )
                    }
                    // 窄屏时省掉「导入」（设置页里有同一入口），保证周次条不被挤
                    if (!compactBar) {
                        IconButton(onClick = { showSchoolPicker = true }) {
                            Icon(Icons.Filled.FileOpen, contentDescription = "导入课表")
                        }
                    }
                    IconButton(
                        onClick = {
                            if (editMode) {
                                editMode = false
                            } else {
                                editMode = true
                                editScope.launch {
                                    editRipple.snapTo(0f)
                                    editRipple.animateTo(
                                        1f,
                                        animationSpec = tween(460, easing = FastOutSlowInEasing),
                                    )
                                    editRipple.snapTo(0f)
                                }
                            }
                        },
                        modifier = Modifier.onGloballyPositioned { coords ->
                            val b = coords.boundsInRoot()
                            pencilCenter = Offset(
                                b.left + b.width / 2f,
                                b.top + b.height / 2f,
                            )
                        },
                    ) {
                        Icon(
                            if (editMode) Icons.Filled.Check else Icons.Filled.Edit,
                            contentDescription = if (editMode) "完成编辑" else "编辑课表",
                            tint = if (editMode) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Filled.Settings, contentDescription = "设置")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.systemBars),
        ) {
            // 「下一节」常驻在顶部：翻周、切日视图都不动
            if (viewModel.hasCourses) {
                // 与当前翻到第几周无关：永远显示最近的一节课
                NextClassBanner(
                    data = data,
                    today = today,
                )
            }

            // 没有课表时先引导导入（首次安装进入就是这里）
            if (!viewModel.hasCourses) {
                EmptyScheduleGuide(
                    onImport = { showSchoolPicker = true },
                    modifier = Modifier.weight(1f),
                )
            } else if (dayMode) {
                DayList(
                    data = data,
                    week = viewModel.week,
                    day = selectedDay,
                    date = ScheduleCalc.mondayOfWeek(data, viewModel.week)
                        .plusDays(selectedDay.toLong()),
                    onCourseClick = { detailCourse = it },
                    modifier = Modifier.weight(1f),
                )
            } else {
                val editScale by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (editMode) 0.985f else 1f,
                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                    label = "edit-scale",
                )
                WeekGrid(
                    data = data,
                    week = viewModel.week,
                    today = today,
                    selectedDay = selectedDay,
                    editMode = editMode,
                    onCourseClick = { course ->
                        if (editMode) editingCourse = course else detailCourse = course
                    },
                    onCourseChange = { updated ->
                        viewModel.upsertCourse(updated)
                    },
                    onMoveCourse = { id, day, from, to ->
                        viewModel.moveCourse(id, day, from, to)
                    },
                    onResizeCourse = { id, from, to ->
                        viewModel.resizeCourse(id, from, to)
                    },
                    onCreateDraft = { day, period ->
                        val draft = Course(
                            id = "draft-" + java.util.UUID.randomUUID(),
                            name = "",
                            day = day,
                            periodFrom = period,
                            periodTo = (period + 1).coerceAtMost(data.periods.size),
                            weeks = listOf(
                                viewModel.week.coerceIn(1, data.totalWeeks),
                            ),
                            weekSpec = "${viewModel.week.coerceIn(1, data.totalWeeks)}",
                            isDraft = true,
                        )
                        viewModel.upsertCourse(draft)
                        editingCourse = draft
                    },
                    onSelectDay = {
                        selectedDay = it
                        dayMode = true
                    },
                    onPreviousWeek = {
                        viewModel.previousWeek()
                        selectedDay = ScheduleCalc.dayIndexOf(today)
                    },
                    onNextWeek = {
                        viewModel.nextWeek()
                        selectedDay = ScheduleCalc.dayIndexOf(today)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = editScale
                            scaleY = editScale
                        },
                )
            }
        }
    }

    editingCourse?.let { course ->
        CourseEditorDialog(
            course = course,
            totalWeeks = data.totalWeeks,
            currentWeek = viewModel.week,
            onSave = { updated ->
                viewModel.upsertCourse(updated.copy(isDraft = false))
                editingCourse = null
            },
            onDelete = {
                viewModel.deleteCourse(course.id)
                editingCourse = null
            },
            onDismiss = {
                // 占位格没填内容就关掉 → 直接丢掉
                if (course.isDraft) viewModel.deleteCourse(course.id)
                editingCourse = null
            },
        )
    }

    detailCourse?.let { course ->
        CourseDetailDialog(
            course = course,
            data = data,
            onDismiss = { detailCourse = null },
            onSyncToCalendar = {
                detailCourse = null
                if (!CalendarSync.hasPermission(context)) {
                    onCalendarPermissionNeeded(PendingCalendarAction.SYNC)
                } else {
                    val saved = syncPrefs
                    val account = if (saved.hasCalendar) {
                        CalendarSync.listCalendars(context)
                            .firstOrNull { it.id == saved.calendarId }
                    } else {
                        null
                    }
                    if (account != null) {
                        runSync(account)
                    } else {
                        calendars = CalendarSync.listCalendars(context)
                        showCalendarPicker = true
                    }
                }
            },
            onShareIcs = {
                detailCourse = null
                if (CalendarSync.hasPermission(context)) {
                    shareIcs(context, data)
                } else {
                    onCalendarPermissionNeeded(PendingCalendarAction.EXPORT)
                }
            },
        )
    }

    if (showSettings) {
        SettingsDialog(
            data = data,
            currentWeek = viewModel.week,
            sync = syncPrefs,
            onDismiss = { showSettings = false },
            onTermStartChange = { viewModel.setTermStart(it) },
            onTotalWeeksChange = { viewModel.setTotalWeeks(it) },
            onPeriodChange = { index, start, end -> viewModel.setPeriodTime(index, start, end) },
            onClearTimetable = {
                viewModel.clearCourses()
                showSettings = false
            },
            onImportPdf = {
                showSettings = false
                showSchoolPicker = true
            },
            onGoToCurrentWeek = {
                viewModel.goToToday()
                selectedDay = ScheduleCalc.dayIndexOf(today)
                showSettings = false
            },
            onReminderMinutesChange = { minutes ->
                SyncSettings.saveReminderMinutes(context, minutes)
                syncPrefs = SyncSettings.load(context)
            },
            onAutoSyncChange = { enabled ->
                SyncSettings.setAutoSync(context, enabled)
                syncPrefs = SyncSettings.load(context)
            },
            onSyncCalendar = startCalendarSync,
            syncing = syncing,
            onClearCalendarEvents = {
                scope.launch {
                    val removed = withContext(Dispatchers.IO) {
                        runCatching { CalendarSync.clearEvents(context) }.getOrDefault(0)
                    }
                    snackbar.showSnackbar("已从日历删除 $removed 条本 App 写入的日程")
                }
            },
            onCheckUpdate = {
                showSettings = false
                showUpdateDialog = true
            },
            onOpenFeedback = {
                showSettings = false
                showFeedback = true
            },
            onOpenRepo = {
                val slug = UpdateChecker.repo(context)
                val url = if (slug.contains('/')) "https://github.com/$slug" else
                    "https://github.com"
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            },
        )
    }

    if (showSchoolPicker) {
        SchoolPickerDialog(
            current = viewModel.importSchool,
            onDismiss = { showSchoolPicker = false },
            onPick = { school ->
                showSchoolPicker = false
                pendingSchool = school
                pdfPicker.launch(school.sourceKind.mimeTypes)
            },
            onRequestSchool = {
                showSchoolPicker = false
                showSchoolRequest = true
            },
        )
    }

    if (showSchoolRequest) {
        SchoolRequestDialog(
            context = context,
            repo = UpdateChecker.repo(context),
            onDismiss = { showSchoolRequest = false },
        )
    }

    if (showFeedback) {
        FeedbackDialog(
            context = context,
            repo = UpdateChecker.repo(context),
            schoolName = School.fromId(data.schoolId).displayName,
            onDismiss = { showFeedback = false },
        )
    }

    if (showUpdateDialog) {
        UpdateDialog(
            context = context,
            autoStartInfo = updateToInstall,
            onDismiss = {
                showUpdateDialog = false
                updateToInstall = null
            },
        )
    }

    // 导入 PDF 的状态提示与预览
    viewModel.importResult?.let { parsed ->
        ImportPreviewDialog(
            parsed = parsed,
            onConfirm = {
                viewModel.confirmImport()
                // 默认「自动同步」：导入新课后立刻把日程补进日历，
                // 免得用户以为同步过就不用再点一次。
                val prefs = SyncSettings.load(context)
                val savedAccount = if (prefs.autoSync && prefs.hasCalendar &&
                    CalendarSync.hasPermission(context)
                ) {
                    CalendarSync.listCalendars(context)
                        .firstOrNull { it.id == prefs.calendarId }
                } else {
                    null
                }
                if (savedAccount != null) {
                    runSync(savedAccount)
                } else {
                    scope.launch {
                        snackbar.showSnackbar(
                            "已导入 ${parsed.courses.size} 门课程。" +
                                "记得核对开学第一周日期与作息时间。",
                        )
                    }
                }
            },
            onDismiss = viewModel::cancelImport,
        )
    }

    viewModel.importError?.let { message ->
        ImportErrorDialog(message = message, onDismiss = viewModel::dismissImportError)
    }

    if (viewModel.importing) {
        ImportProgressDialog()
    }

    if (showCalendarPicker) {
        CalendarPickerDialog(
            calendars = calendars,
            savedCalendarId = syncPrefs.calendarId,
            onDismiss = { showCalendarPicker = false },
            onOpenSystemCalendar = {
                showCalendarPicker = false
                openSystemCalendar(context)
            },
            onPick = { account -> runSync(account) },
        )
    }
}

/**
 * 顶栏左侧的周次切换：`‹ 第 N 周 ›`。
 *
 * 两点改动都是为了不误触：
 *  1. 「回到本周」不再是右端的一个日历图标（它紧挨着「下一周 ›」），
 *     而是**点周次文字本身**即可回到本周——不额外占位，也不与箭头相邻；
 *     不在本周时文字变成主题色，暗示可以点。
 *  2. 两个箭头各占 30dp 且与右侧图标之间有分隔条（见 actions），
 *     避免"想点下一周却点到别的按钮"。
 */
@Composable
private fun WeekIndicator(
    week: Int,
    isCurrentWeek: Boolean,
    compact: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackToCurrentWeek: () -> Unit,
) {
    val chevron = if (compact) 26.dp else 30.dp
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious, modifier = Modifier.size(chevron)) {
            Icon(
                Icons.Filled.ChevronLeft,
                contentDescription = "上一周",
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(3.dp))
        Text(
            text = if (compact) "第${week}周" else "第 $week 周",
            fontSize = if (compact) 13.sp else 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            color = if (isCurrentWeek) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.primary
            },
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .clickable(
                    enabled = !isCurrentWeek,
                    onClickLabel = "回到本周",
                    onClick = onBackToCurrentWeek,
                )
                .padding(horizontal = if (compact) 3.dp else 6.dp, vertical = 2.dp),
        )
        Spacer(Modifier.width(3.dp))
        IconButton(onClick = onNext, modifier = Modifier.size(chevron)) {
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "下一周",
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** 日视图：按节次列出当天的课程。 */
@Composable
private fun DayList(
    data: ScheduleData,
    week: Int,
    day: Int,
    date: LocalDate,
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier,
) {
    val courses = data.coursesOn(day, week)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        Text(
            text = "${date.monthValue} 月 ${date.dayOfMonth} 日 ${ScheduleCalc.weekdayShort(date)} · 第 $week 周",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        if (courses.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "今天没有课",
                    modifier = Modifier.padding(20.dp),
                    fontSize = 15.sp,
                )
            }
        }
        courses.forEach { course ->
            val accent = colorFor(course.colorKey)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clickable { onCourseClick(course) },
                color = accent.copy(alpha = 0.12f),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Column(
                        modifier = Modifier.width(64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "${course.periodFrom}-${course.periodTo}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                        )
                        Text(
                            text = data.periods.at(course.periodFrom).start,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = data.periods.at(course.periodTo).end,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(
                            text = course.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = listOfNotNull(
                                course.room.takeIf { it.isNotEmpty() },
                                course.teacher.takeIf { it.isNotEmpty() },
                            ).joinToString(" · "),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** 课程详情：完整信息 + 单双周标识 + 一键同步。 */

@Composable
private fun CourseEditorDialog(
    course: Course,
    totalWeeks: Int,
    currentWeek: Int,
    onSave: (Course) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(course.name) }
    var teacher by remember { mutableStateOf(course.teacher) }
    var room by remember { mutableStateOf(course.room) }
    var weeksText by remember {
        // 新建课程先填当前周，老课程用原来的写法
        mutableStateOf(
            course.weekSpec.ifBlank {
                if (course.isDraft) "$currentWeek" else "1-$totalWeeks"
            },
        )
    }
    var makeup by remember { mutableStateOf(course.isMakeup) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (course.isDraft) "新建课程" else "编辑课程",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(24); error = null },
                    label = { Text("课程名", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = teacher,
                        onValueChange = { teacher = it.take(20) },
                        label = { Text("教师", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = room,
                        onValueChange = { room = it.take(20) },
                        label = { Text("教室", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = weeksText,
                    onValueChange = { weeksText = it.take(24) },
                    label = { Text("上课周数（1-16 / 1-16单 / 1,3,5）", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("补课", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "课表上会带一个「补」标记",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = makeup, onCheckedChange = { makeup = it })
                }
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val weeks = parseWeeks(weeksText, totalWeeks)
                if (name.isBlank()) {
                    error = "先填一个课程名"
                    return@Button
                }
                if (weeks.isEmpty()) {
                    error = "周数看不懂，用 1-16 这种写法"
                    return@Button
                }
                onSave(
                    course.copy(
                        name = name.trim(),
                        teacher = teacher.trim(),
                        room = room.trim(),
                        weeks = weeks,
                        weekSpec = weeksText.trim(),
                        isMakeup = makeup,
                        isDraft = false,
                    ),
                )
            }) { Text("保存", fontSize = 13.sp) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) {
                    Text("删除", fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) { Text("关闭", fontSize = 13.sp) }
            }
        },
    )
}

/** 把「1-16」「1-16单」「1,3,5-9」解析成周次列表。 */
private fun parseWeeks(text: String, totalWeeks: Int): List<Int> {
    val raw = text.trim()
    if (raw.isEmpty()) return (1..totalWeeks).toList()
    val odd = raw.contains("单")
    val even = raw.contains("双")
    val cleaned = raw.replace("单", "").replace("双", "").replace("周", "")
        .replace("（", "").replace("）", "").replace("(", "").replace(")", "")
        .replace("，", ",").trim()

    val set = sortedSetOf<Int>()
    cleaned.split(",").filter { it.isNotBlank() }.forEach { part ->
        val piece = part.trim()
        if (piece.contains("-")) {
            val bounds = piece.split("-").filter { it.isNotBlank() }
            val a = bounds.getOrNull(0)?.toIntOrNull() ?: return@forEach
            val b = bounds.getOrNull(1)?.toIntOrNull() ?: a
            for (w in minOf(a, b)..maxOf(a, b)) set.add(w)
        } else {
            piece.toIntOrNull()?.let { set.add(it) }
        }
    }
    return set.filter { it in 1..totalWeeks }
        .filter { if (odd) it % 2 == 1 else if (even) it % 2 == 0 else true }
}

@Composable
private fun CourseDetailDialog(
    course: Course,
    data: ScheduleData,
    onDismiss: () -> Unit,
    onSyncToCalendar: () -> Unit,
    onShareIcs: () -> Unit,
) {
    val weeks = course.weeks
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(course.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = listOfNotNull(
                        course.kind.takeIf { it.isNotEmpty() },
                        course.credits.takeIf { it.isNotEmpty() }?.let { "$it 学分" },
                        course.hours.takeIf { it.isNotEmpty() }?.let { "$it 学时" },
                    ).joinToString(" · "),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column {
                if (course.isExtra) {
                    InfoLine("时间", "无固定节次（课表未安排具体时间）")
                } else {
                    InfoLine("时间", buildString {
                        append(ScheduleCalc.weekdayShortByIndex(course.day))
                        append("  ")
                        append(data.periods.at(course.periodFrom).start)
                        append("-")
                        append(data.periods.at(course.periodTo).end)
                        append("（")
                        append(course.timeLabel)
                        append("）")
                    })
                }
                InfoLine("周次", weeksLabel(weeks))
                if (course.room.isNotEmpty()) InfoLine("场地", course.campus + course.room)
                if (course.teacher.isNotEmpty()) InfoLine("教师", course.teacher)
                if (course.className.isNotEmpty()) InfoLine("教学班", course.className)

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "周次分布",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    for (w in 1..data.totalWeeks) {
                        val on = weeks.contains(w)
                        Box(
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .width(26.dp)
                                .height(24.dp)
                                .background(
                                    when {
                                        on -> colorFor(course.colorKey)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    MaterialTheme.shapes.extraSmall,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = w.toString(),
                                fontSize = 11.sp,
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("关闭") }
        },
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(52.dp),
        )
        Text(text = value, fontSize = 12.sp)
    }
}

/** 选择写入哪个日历（vivo 手机通常有 vivo 账号日历、本地日历）。 */
@Composable
private fun CalendarPickerDialog(
    calendars: List<CalendarAccount>,
    savedCalendarId: Long,
    onDismiss: () -> Unit,
    onOpenSystemCalendar: () -> Unit,
    onPick: (CalendarAccount) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择要写入的日历", fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "每节课会写成一条日程，并带上提前提醒；之后由系统日历负责到点通知。" +
                        "选一个你在日历 App 里能看到的日历。",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                if (calendars.isEmpty()) {
                    Text(
                        text = "没有找到任何日历。请先打开一次 vivo 日历（或登录账号）让它建立本地日历，" +
                            "再回来重试。",
                        fontSize = 12.sp,
                    )
                }
                calendars.forEach { account ->
                    val usable = account.writable && account.visible
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = account.writable) { onPick(account) },
                        color = if (usable) {
                            colorFor(account.name).copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account.label,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                val notes = buildList {
                                    if (account.id == savedCalendarId) add("上次使用")
                                    if (!account.writable) add("只读")
                                    if (account.writable && !account.visible) add("未在日历中显示")
                                }
                                if (notes.isNotEmpty()) {
                                    Text(
                                        text = notes.joinToString(" · "),
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (account.id == savedCalendarId) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenSystemCalendar) { Text("打开系统日历") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}

/** 设置：开学第一周周一、总周数、作息时间。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsDialog(
    data: ScheduleData,
    currentWeek: Int,
    sync: SyncPrefs,
    onDismiss: () -> Unit,
    onTermStartChange: (LocalDate) -> Unit,
    onTotalWeeksChange: (Int) -> Unit,
    onPeriodChange: (Int, String, String) -> Unit,
    onClearTimetable: () -> Unit,
    onImportPdf: () -> Unit,
    onGoToCurrentWeek: () -> Unit,
    onReminderMinutesChange: (Int) -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onClearCalendarEvents: () -> Unit,
    onSyncCalendar: () -> Unit,
    syncing: Boolean,
    onCheckUpdate: () -> Unit,
    onOpenRepo: () -> Unit,
    onOpenFeedback: () -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = ScheduleCalc.parseDate(data.termStartDate)
            .atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli(),
    )
    // 正在编辑哪个节次的哪个时间：(节次, 是否上课时间)
    var editing by remember { mutableStateOf<Pair<Int, Boolean>?>(null) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .widthIn(max = 360.dp),
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onTermStartChange(
                            Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate(),
                        )
                    }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    // 时间选择器：点时间弹出，不用手输
    editing?.let { (index, isStart) ->
        val period = data.periods.firstOrNull { it.index == index }
        if (period != null) {
            key(index, isStart) {
                val initial = if (isStart) period.start else period.end
                val timeState = rememberTimePickerState(
                    initialHour = ClockText.hourOf(initial),
                    initialMinute = ClockText.minuteOf(initial),
                    is24Hour = true,
                )
                AlertDialog(
                    onDismissRequest = { editing = null },
                    title = {
                        Text(
                            "第 $index 节 · " + if (isStart) "上课时间" else "下课时间",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    text = { TimePicker(state = timeState) },
                    confirmButton = {
                        TextButton(onClick = {
                            val picked = ClockText.format(timeState.hour, timeState.minute)
                            if (isStart) {
                                // 下课时间必须晚于上课时间；没设好就顺延 45 分钟
                                val end = if (ClockText.minutesOf(picked) <
                                    ClockText.minutesOf(period.end)
                                ) {
                                    period.end
                                } else {
                                    ClockText.addMinutes(picked, 45)
                                }
                                onPeriodChange(index, picked, end)
                            } else {
                                val start = if (ClockText.minutesOf(picked) >
                                    ClockText.minutesOf(period.start)
                                ) {
                                    period.start
                                } else {
                                    ClockText.addMinutes(picked, -45)
                                }
                                onPeriodChange(index, start, picked)
                            }
                            editing = null
                        }) { Text("确定") }
                    },
                    dismissButton = {
                        TextButton(onClick = { editing = null }) { Text("取消") }
                    },
                )
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("设置", fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    // 切分类时内容高度会变：弹窗高度补间 260ms，避免瞬间跳动
                    .animateContentSize(
                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                    ),
            ) {
                // 顶部分类：一排图标，点哪个就显示哪一类设置
                var section by remember { mutableStateOf(SettingsSection.SCHEDULE) }
                SettingsTabs(selected = section, onSelect = { section = it })
                Spacer(Modifier.height(14.dp))

                when (section) {
                    SettingsSection.SCHEDULE -> {
                        // 学期信息放在最上面：这两项决定了整个课表的时间轴
                        Text("开学第一周（周一）", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(onClick = { showDatePicker = true }) {
                            Text(data.termStartDate, fontSize = 15.sp)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("学期总周数", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Stepper(
                                value = data.totalWeeks,
                                suffix = " 周",
                                step = 1,
                                range = 8..30,
                                onChange = onTotalWeeksChange,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = onImportPdf,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("导入课表（替换当前课表）", fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onGoToCurrentWeek,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("回到本周（当前第 $currentWeek 周）", fontSize = 13.sp)
                        }
                    }

                    SettingsSection.PERIODS -> {
                        data.periods.sortedBy { it.index }.forEach { period ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(vertical = 2.dp),
                            ) {
                                Text(
                                    "第 ${period.index} 节",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(54.dp),
                                )
                                TimeChip(period.start) { editing = period.index to true }
                                Text("–", fontSize = 11.sp)
                                TimeChip(period.end) { editing = period.index to false }
                            }
                        }
                    }

                    SettingsSection.CALENDAR -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("提前提醒", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Stepper(
                                value = sync.reminderMinutes,
                                suffix = if (sync.reminderMinutes == 0) "不提醒" else "分钟前",
                                step = 5,
                                range = 0..60,
                                onChange = onReminderMinutesChange,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                        ) {
                            Text("导入课表后自动同步到日历", fontSize = 12.sp)
                            Spacer(Modifier.weight(1f))
                            Switch(checked = sync.autoSync, onCheckedChange = onAutoSyncChange)
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onSyncCalendar,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !syncing,
                        ) {
                            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (syncing) "正在同步…" else "同步到系统日历", fontSize = 13.sp)
                        }
                        TextButton(onClick = onClearCalendarEvents) {
                            Text("清空本 App 写入的日程", fontSize = 11.sp)
                        }
                    }

                    SettingsSection.ABOUT -> {
                        OutlinedButton(onClick = onCheckUpdate, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("检查更新", fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onOpenRepo, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("GitHub 仓库", fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onOpenFeedback, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("反馈问题", fontSize = 13.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("完成") }
        },
        dismissButton = {
            TextButton(onClick = onClearTimetable) { Text("清空课表") }
        },
    )
}

/** 可点的时间小按钮（点开时间选择器，不用手输）。 */
@Composable
private fun TimeChip(value: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        modifier = Modifier.height(32.dp),
    ) {
        Text(value, fontSize = 13.sp)
    }
}

/** "HH:mm" 的换算小工具。 */
private object ClockText {
    fun hourOf(text: String): Int = text.substringBefore(":").trim().toIntOrNull() ?: 8

    fun minuteOf(text: String): Int = text.substringAfter(":", "0").trim().toIntOrNull() ?: 0

    fun minutesOf(text: String): Int = hourOf(text) * 60 + minuteOf(text)

    fun format(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)

    fun addMinutes(text: String, delta: Int): String {
        val total = (minutesOf(text) + delta).coerceIn(0, 24 * 60 - 1)
        return format(total / 60, total % 60)
    }
}

internal fun weeksLabel(weeks: List<Int>): String {
    if (weeks.isEmpty()) return "未设置"
    val sorted = weeks.distinct().sorted()
    val parts = ArrayList<String>()
    var start = sorted.first()
    var prev = start
    for (w in sorted.drop(1)) {
        if (w == prev + 1) {
            prev = w
            continue
        }
        parts += if (start == prev) "$start" else "$start-$prev"
        start = w
        prev = w
    }
    parts += if (start == prev) "$start" else "$start-$prev"
    return "第 " + parts.joinToString("、") + " 周（共 ${sorted.size} 次）"
}

internal fun shareIcs(context: Context, data: ScheduleData) {
    runCatching {
        val intent = Intent.createChooser(IcsExport.exportIntent(context, data), "导出课表")
        context.startActivity(intent)
    }
}

internal fun openSystemCalendar(context: Context) {
    val millis = System.currentTimeMillis()
    val candidates = listOf(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(
                CalendarContract.CONTENT_URI.buildUpon()
                    .appendPath("time").appendPath(millis.toString()).build(),
                "vnd.android.cursor.item/event",
            )
            .putExtra("beginTime", millis),
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR),
        Intent(Intent.ACTION_VIEW).setData(CalendarContract.CONTENT_URI),
    )
    for (intent in candidates) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (context.packageManager.resolveActivity(intent, 0) != null) {
            runCatching { context.startActivity(intent) }
            return
        }
    }
}

/** 首次进入 / 清空课表后的引导：一句话说明 + 导入按钮。 */
@Composable
private fun EmptyScheduleGuide(onImport: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.CalendarMonth,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "还没有课表",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "导入你的课表文件，之后会自动同步到手机日历并在到点提醒。",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onImport) {
            Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("导入课表")
        }
    }
}

/**
 * 一个小步进器：− 值 + 。用于「学期总周数」「提前几分钟提醒」这类量值。
 * 到边界自动禁用对应按钮，点数字本身不弹键盘（避免输入法挡住弹窗）。
 */
@Composable
private fun Stepper(
    value: Int,
    suffix: String,
    step: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
            onClick = { onChange((value - step).coerceIn(range.first, range.last)) },
            enabled = value > range.first,
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            modifier = Modifier.height(32.dp),
        ) {
            Text("−", fontSize = 15.sp)
        }
        Text(
            text = if (suffix.startsWith("分钟")) "$value $suffix" else "$value$suffix",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .widthIn(min = 74.dp)
                .padding(horizontal = 8.dp),
            textAlign = TextAlign.Center,
        )
        OutlinedButton(
            onClick = { onChange((value + step).coerceIn(range.first, range.last)) },
            enabled = value < range.last,
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            modifier = Modifier.height(32.dp),
        ) {
            Text("+", fontSize = 15.sp)
        }
    }
}

/**
 * 设置里的折叠分区：标题一行，点一下展开/收起。
 * 细边框、无阴影，和表格的细线风格一致。
 */

/** 设置里的四个分类。 */
private enum class SettingsSection(val label: String) {
    SCHEDULE("课表"),
    PERIODS("作息"),
    CALENDAR("日历"),
    ABOUT("关于"),
}

/**
 * 顶部图标分类：图标下带一行小字，选中的用主色底 + 主色图标。
 * 一次只显示一类，设置项再多也不会拉成一长条。
 */
@Composable
private fun SettingsTabs(selected: SettingsSection, onSelect: (SettingsSection) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        SettingsSection.entries.forEach { section ->
            val isSelected = section == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onSelect(section) }
                    .padding(vertical = 8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when (section) {
                            SettingsSection.SCHEDULE -> Icons.Filled.DateRange
                            SettingsSection.PERIODS -> Icons.Filled.AccessTime
                            SettingsSection.CALENDAR -> Icons.Filled.Notifications
                            SettingsSection.ABOUT -> Icons.Filled.Info
                        },
                        contentDescription = section.label,
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = section.label,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
