package com.liangyuchen.timetable.ui

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Edit
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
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
import androidx.compose.foundation.layout.consumeWindowInsets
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
import com.liangyuchen.timetable.ui.PressButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.liangyuchen.timetable.ui.PressIconButton
import androidx.compose.material3.MaterialTheme
import com.liangyuchen.timetable.ui.PressOutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.liangyuchen.timetable.ui.PressTextButton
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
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
    val compactBar = LocalConfiguration.current.screenWidthDp < 380

    var selectedDay by remember { mutableStateOf(ScheduleCalc.dayIndexOf(today)) }
    var dayMode by remember { mutableStateOf(false) }
    var detailCourse by remember { mutableStateOf<Course?>(null) }
    var editMode by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var draftDay by rememberSaveable { mutableStateOf(0) }
    var draftPeriod by rememberSaveable { mutableStateOf(1) }
    var draftWeek by rememberSaveable { mutableStateOf(1) }
    fun startDraft(day: Int, period: Int) {
        draftDay = day.coerceIn(0, data.dayCount - 1)
        draftPeriod = period
        draftWeek = viewModel.week.coerceIn(1, data.totalWeeks)
        editingId = "draft-" + java.util.UUID.randomUUID()
    }
    androidx.activity.compose.BackHandler(enabled = editMode && editingId == null) {
        editMode = false
    }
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
                    PressIconButton(onClick = {
                        dayMode = !dayMode
                        editMode = false
                    }, selected = dayMode) {
                        Icon(
                            if (dayMode) Icons.Filled.CalendarMonth else Icons.Filled.DateRange,
                            contentDescription = if (dayMode) "周视图" else "日视图",
                        )
                    }
                    // 窄屏时省掉「导入」（设置页里有同一入口），保证周次条不被挤
                    if (!compactBar) {
                        PressIconButton(onClick = { showSchoolPicker = true }) {
                            Icon(Icons.Filled.FileOpen, contentDescription = "导入课表")
                        }
                    }
                    PressIconButton(
                        onClick = {
                            if (editMode) {
                                editMode = false
                            } else {
                                dayMode = false
                                editMode = true
                            }
                        },
                        selected = editMode,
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
                    PressIconButton(onClick = { showSettings = true }) {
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
                .consumeWindowInsets(innerPadding)
                .windowInsetsPadding(WindowInsets.systemBars),
        ) {
            if (editMode) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium)
                    .padding(start = 10.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("点空格新建，点课程修改", Modifier.weight(1f), fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    PressTextButton(onClick = { startDraft(selectedDay, 1) }) { Text("＋ 添加课程") }
                }
            } else if (viewModel.hasCourses) {
                // 与当前翻到第几周无关：永远显示最近的一节课
                NextClassBanner(
                    data = data,
                    today = today,
                )
            }

            // 没有课表时先引导导入（首次安装进入就是这里）
            if (!viewModel.hasCourses && !editMode) {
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
                        if (editMode) editingId = course.id else detailCourse = course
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
                    onCreateDraft = ::startDraft,
                    onBlocked = { other ->
                        scope.launch {
                            snackbar.currentSnackbarData?.dismiss()
                            snackbar.showSnackbar("与《${other.name}》时间重叠，已保留原位置")
                        }
                    },
                    onSelectDay = {
                        selectedDay = it
                        if (!editMode) dayMode = true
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
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surface)
                        .graphicsLayer {
                            scaleX = editScale
                            scaleY = editScale
                        },
                )
            }
        }
    }

    editingId?.let { id ->
        val course = data.course(id) ?: Course(
            id = id, name = "", day = draftDay, periodFrom = draftPeriod,
            periodTo = (draftPeriod + 1).coerceAtMost(data.periods.size),
            weeks = listOf(draftWeek), weekSpec = draftWeek.toString(), isDraft = true,
        )
        androidx.compose.runtime.key(id) {
            CourseEditorDialog(
                course = course,
                data = data,
                currentWeek = viewModel.week,
                onSave = { updated ->
                    viewModel.upsertCourse(updated)
                    editingId = null
                    selectedDay = updated.day
                    if (viewModel.week !in updated.weeks) {
                        updated.weeks.firstOrNull { it in 1..data.totalWeeks }?.let(viewModel::goToWeek)
                    }
                },
                onDelete = {
                    viewModel.deleteCourse(id)
                    editingId = null
                    val afterDelete = viewModel.data
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        val result = snackbar.showSnackbar("已删除《${course.name}》", actionLabel = "撤销",
                            duration = androidx.compose.material3.SnackbarDuration.Long)
                        if (result == SnackbarResult.ActionPerformed) {
                            if (viewModel.data === afterDelete) viewModel.upsertCourse(course)
                            else snackbar.showSnackbar("课表已更改，无法撤销")
                        }
                    }
                },
                onDismiss = { editingId = null },
            )
        }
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
                            "已导入 ${parsed.courses.size} 条课程安排。" +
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
    Row(
        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .padding(horizontal = 3.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PressIconButton(onClick = onPrevious, modifier = Modifier.size(chevron)) {
            Icon(
                Icons.Filled.ChevronLeft,
                contentDescription = "上一周",
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(3.dp))
        Text(
            text = if (compact) "第${week}周" else "第 $week 周",
            fontSize = if (compact) 14.sp else 15.sp,
            fontWeight = FontWeight.Bold,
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
        PressIconButton(onClick = onNext, modifier = Modifier.size(chevron)) {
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
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(12.dp))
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
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onCourseClick(course) },
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        modifier = Modifier.width(64.dp)
                            .background(accent.copy(alpha = 0.12f), MaterialTheme.shapes.small)
                            .padding(vertical = 8.dp),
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
                    Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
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
                Text(course.name, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = colorFor(course.colorKey))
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
            PressButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = colorFor(course.colorKey),
                    contentColor = Color.White,
                ),
            ) { Text("关闭") }
        },
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(52.dp),
        )
        Text(text = value, fontSize = 13.sp, modifier = Modifier.weight(1f))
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
            PressTextButton(onClick = onOpenSystemCalendar) { Text("打开系统日历") }
        },
        dismissButton = { PressTextButton(onClick = onDismiss) { Text("取消") } },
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
                PressTextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onTermStartChange(
                            Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate(),
                        )
                    }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                PressTextButton(onClick = { showDatePicker = false }) { Text("取消") }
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
                        PressTextButton(onClick = {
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
                        PressTextButton(onClick = { editing = null }) { Text("取消") }
                    },
                )
            }
        }
    }

    var section by rememberSaveable { mutableStateOf(SettingsSection.SCHEDULE) }
    val scrollStates = rememberSaveableStateHolder()
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val preferredPanelHeight = (screenHeight * 0.35f).coerceIn(224.dp, 300.dp)
    val slideDistance = with(LocalDensity.current) { 20.dp.roundToPx() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("设置", fontSize = 22.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // 根据屏幕实际高度限制内容区，四个分类共用同一高度。
                val available = if (maxHeight == Dp.Infinity) preferredPanelHeight
                    else (maxHeight - 72.dp).coerceAtLeast(0.dp)
                val panelHeight = minOf(preferredPanelHeight, available)
                Column(Modifier.fillMaxWidth()) {
                    SettingsTabs(selected = section, onSelect = { section = it })
                    Spacer(Modifier.height(12.dp))
                    AnimatedContent(
                        targetState = section,
                        modifier = Modifier.fillMaxWidth().height(panelHeight).clipToBounds(),
                        transitionSpec = {
                            val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                            (slideInHorizontally(
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                            ) { direction * minOf(it, slideDistance) } +
                                fadeIn(tween(165, delayMillis = 30))) togetherWith
                                (slideOutHorizontally(
                                    animationSpec = tween(170, easing = FastOutSlowInEasing),
                                ) { -direction * minOf(it, slideDistance) } + fadeOut(tween(110)))
                        },
                        label = "settingsSection",
                    ) { shownSection ->
                        scrollStates.SaveableStateProvider(shownSection.name) {
                            Column(
                                modifier = Modifier.fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 2.dp),
                            ) {
                                when (shownSection) {
                                    SettingsSection.SCHEDULE -> {
                                        // 学期信息放在最上面：这两项决定了整个课表的时间轴
                                        Text("开学第一周（周一）", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.height(6.dp))
                                        PressOutlinedButton(onClick = { showDatePicker = true }) {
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
                                        PressOutlinedButton(
                                            onClick = onImportPdf,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("导入课表（替换当前课表）", fontSize = 13.sp)
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        PressOutlinedButton(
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
                                        PressOutlinedButton(
                                            onClick = onSyncCalendar,
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !syncing,
                                        ) {
                                            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (syncing) "正在同步…" else "同步到系统日历", fontSize = 13.sp)
                                        }
                                        PressTextButton(onClick = onClearCalendarEvents) {
                                            Text("清空本 App 写入的日程", fontSize = 11.sp)
                                        }
                                    }

                                    SettingsSection.ABOUT -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Image(
                                                painter = painterResource(id = com.liangyuchen.timetable.R.drawable.ic_about_logo),
                                                contentDescription = stringResource(com.liangyuchen.timetable.R.string.app_name),
                                                modifier = Modifier.size(76.dp),
                                            )
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                stringResource(com.liangyuchen.timetable.R.string.app_name),
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                stringResource(com.liangyuchen.timetable.R.string.brand_subtitle),
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        PressOutlinedButton(onClick = onCheckUpdate, modifier = Modifier.fillMaxWidth()) {
                                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("检查更新", fontSize = 13.sp)
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        PressOutlinedButton(onClick = onOpenRepo, modifier = Modifier.fillMaxWidth()) {
                                            Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("GitHub 仓库", fontSize = 13.sp)
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        PressOutlinedButton(onClick = onOpenFeedback, modifier = Modifier.fillMaxWidth()) {
                                            Icon(Icons.Filled.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("反馈问题", fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            PressButton(onClick = onDismiss) { Text("完成") }
        },
        dismissButton = {
            PressTextButton(onClick = onClearTimetable) { Text("清空课表") }
        },
    )
}

/** 可点的时间小按钮（点开时间选择器，不用手输）。 */
@Composable
private fun TimeChip(value: String, onClick: () -> Unit) {
    PressOutlinedButton(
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
        Box(Modifier.size(100.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.extraLarge),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.CalendarMonth, contentDescription = null,
                modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "还没有课表",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "导入教务课表，即可查看每周课程、教室和上课时间。",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        PressButton(onClick = onImport) {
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
        PressOutlinedButton(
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
        PressOutlinedButton(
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

/** 设置里的四个分类。 */
private enum class SettingsSection(val label: String) {
    SCHEDULE("课表"),
    PERIODS("作息"),
    CALENDAR("日历"),
    ABOUT("关于"),
}

/** 四个等宽分类共用一个移动的高亮色块，避免嵌套背景重叠。 */
@Composable
private fun SettingsTabs(selected: SettingsSection, onSelect: (SettingsSection) -> Unit) {
    val gap = 6.dp
    val tabHeight = 60.dp
    val shape = MaterialTheme.shapes.medium
    val count = SettingsSection.entries.size
    BoxWithConstraints(Modifier.fillMaxWidth().height(tabHeight)) {
        val tabWidth = ((maxWidth - gap * (count - 1)) / count).coerceAtLeast(0.dp)
        val highlightX by animateDpAsState(
            targetValue = (tabWidth + gap) * selected.ordinal,
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            label = "settingsTabHighlight",
        )
        Box(
            Modifier.offset(x = highlightX)
                .width(tabWidth)
                .height(tabHeight)
                .background(MaterialTheme.colorScheme.primaryContainer, shape),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.fillMaxWidth().selectableGroup(),
        ) {
            SettingsSection.entries.forEach { section ->
                val isSelected = section == selected
                val foreground by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "settingsTabColor",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(tabHeight)
                        .clip(shape)
                        .selectable(
                            selected = isSelected,
                            onClick = { onSelect(section) },
                            role = Role.Tab,
                        ),
                ) {
                    Icon(
                        imageVector = when (section) {
                            SettingsSection.SCHEDULE -> Icons.Filled.DateRange
                            SettingsSection.PERIODS -> Icons.Filled.AccessTime
                            SettingsSection.CALENDAR -> Icons.Filled.Notifications
                            SettingsSection.ABOUT -> Icons.Filled.Info
                        },
                        contentDescription = null,
                        tint = foreground,
                        modifier = Modifier.size(21.dp),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = section.label,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 1,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = foreground,
                    )
                }
            }
        }
    }
}
