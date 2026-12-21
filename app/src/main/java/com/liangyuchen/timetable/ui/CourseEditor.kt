package com.liangyuchen.timetable.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.liangyuchen.timetable.data.Course
import com.liangyuchen.timetable.data.ScheduleData

internal fun ScheduleData.conflict(candidate: Course): Course? = courses.firstOrNull { other ->
    other.id != candidate.id && !other.isExtra && other.day == candidate.day &&
        other.periodFrom <= candidate.periodTo && other.periodTo >= candidate.periodFrom &&
        other.weeks.any { it in candidate.weeks }
}

internal fun weekRanges(weeks: List<Int>): String {
    val ranges = mutableListOf<String>()
    var i = 0
    while (i < weeks.size) {
        val first = weeks[i]
        while (i < weeks.lastIndex && weeks[i + 1] == weeks[i] + 1) i++
        ranges += if (first == weeks[i]) "$first" else "$first-${weeks[i]}"
        i++
    }
    return ranges.joinToString(",")
}

@Composable
private fun TimeChoice(label: String, choices: List<Int>, format: (Int) -> String, select: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        PressOutlinedButton(onClick = { open = true }, contentPadding = PaddingValues(horizontal = 10.dp)) {
            Text("$label ▾")
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            choices.forEach { n ->
                DropdownMenuItem(text = { Text(format(n)) }, onClick = {
                    select(n)
                    open = false
                })
            }
        }
    }
}

@Composable
internal fun CourseEditorDialog(
    course: Course,
    data: ScheduleData,
    currentWeek: Int,
    onSave: (Course) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(course.name) }
    var teacher by rememberSaveable { mutableStateOf(course.teacher) }
    var room by rememberSaveable { mutableStateOf(course.room) }
    var makeup by rememberSaveable { mutableStateOf(course.isMakeup) }
    var day by rememberSaveable { mutableIntStateOf(course.day) }
    var first by rememberSaveable { mutableIntStateOf(course.periodFrom) }
    var last by rememberSaveable { mutableIntStateOf(course.periodTo) }
    var weeks by rememberSaveable { mutableStateOf(ArrayList(course.weeks.distinct().sorted())) }
    var prompt by rememberSaveable { mutableStateOf("") }
    val all = (1..data.totalWeeks).toList()
    val days = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
    val periods = data.periods.map { it.index }.sorted()
    val candidate = course.copy(
        name = name.trim(), teacher = teacher.trim(), room = room.trim(), isMakeup = makeup,
        day = day, periodFrom = first, periodTo = last, weeks = weeks,
        weekSpec = if (weeks == course.weeks) course.weekSpec else weekRanges(weeks),
        isDraft = false,
    )
    val changed = candidate != course.copy(isDraft = false)
    val conflict = data.conflict(candidate)
    val cancel = { if (changed) prompt = "discard" else onDismiss() }
    val valid = name.isNotBlank() && weeks.isNotEmpty() && first <= last &&
        first in periods && last in periods && day in 0 until data.dayCount

    AlertDialog(
        onDismissRequest = cancel,
        title = { Text(if (course.isDraft) "新建课程" else "编辑课程") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("课程名（必填）") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(teacher, { teacher = it }, label = { Text("教师") },
                        singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(room, { room = it }, label = { Text("教室") },
                        singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    TimeChoice(days[day], days.indices.take(data.dayCount), { days[it] }) { day = it }
                    TimeChoice("第${first}节", periods, { "第 $it 节开始" }) {
                        last = (it + last - first).coerceAtMost(periods.last())
                        first = it
                    }
                    Text("至")
                    TimeChoice("第${last}节", periods.filter { it >= first }, { "第 $it 节结束" }) { last = it }
                }
                val start = data.periods.find { it.index == first }?.start
                val end = data.periods.find { it.index == last }?.end
                if (start != null && end != null) Text("$start – $end  ·  共 ${last-first+1} 节")
                Text("上课周次  ·  已选 ${weeks.size} 周", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("本周" to listOf(currentWeek), "每周" to all,
                        "单周" to all.filter { it % 2 == 1 }, "双周" to all.filter { it % 2 == 0 },
                        "清空" to emptyList<Int>()).forEach { (label, selection) ->
                        FilterChip(selected = weeks == selection, onClick = { weeks = ArrayList(selection) },
                            label = { Text(label) })
                    }
                }
                (all + weeks).distinct().sorted().chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { w ->
                            val checked = w in weeks
                            Surface(selected = checked, onClick = {
                                weeks = ArrayList(if (checked) weeks - w else (weeks + w).sorted())
                            }, modifier = Modifier.weight(1f).height(48.dp), shape = MaterialTheme.shapes.small,
                                color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
                                Box(contentAlignment = Alignment.Center) { Text("$w") }
                            }
                        }
                        repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (weeks.isEmpty()) Text("请至少选择一周", color = MaterialTheme.colorScheme.error)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("标记为补课", Modifier.weight(1f))
                    Switch(checked = makeup, onCheckedChange = { makeup = it })
                }
                if (conflict != null) Text("第 ${weekRanges(weeks.filter { it in conflict.weeks })} 周与《${conflict.name}》重叠",
                    color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            PressButton(enabled = valid, onClick = {
                if (conflict != null && changed) prompt = "overlap" else onSave(candidate)
            }) { Text("保存") }
        },
        dismissButton = {
            Row {
                if (!course.isDraft) PressTextButton(onClick = { prompt = "delete" }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
                PressTextButton(onClick = cancel) { Text("取消") }
            }
        },
    )
    if (prompt.isNotEmpty()) {
        val (title, message, action) = when (prompt) {
            "delete" -> Triple("删除课程？", "将删除《${course.name}》全部 ${course.weeks.size} 周的安排。", "删除")
            "overlap" -> Triple("上课时间重叠", "与《${conflict?.name}》时间重叠，仍要保留两门课吗？", "仍然保存")
            else -> Triple("放弃修改？", "本次填写的内容还没有保存。", "放弃")
        }
        AlertDialog(onDismissRequest = { prompt = "" }, title = { Text(title) }, text = { Text(message) },
            confirmButton = {
                PressTextButton(onClick = {
                    when (prompt) {
                        "delete" -> onDelete()
                        "overlap" -> onSave(candidate)
                        else -> onDismiss()
                    }
                }) { Text(action) }
            },
            dismissButton = { PressTextButton(onClick = { prompt = "" }) { Text("继续编辑") } })
    }
}
