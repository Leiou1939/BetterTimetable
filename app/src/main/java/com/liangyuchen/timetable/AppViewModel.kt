package com.liangyuchen.timetable

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liangyuchen.timetable.data.Course
import com.liangyuchen.timetable.data.CourseRepository
import com.liangyuchen.timetable.data.Period
import com.liangyuchen.timetable.data.ScheduleCalc
import com.liangyuchen.timetable.data.ScheduleData
import com.liangyuchen.timetable.pdf.ParsedTimetable
import com.liangyuchen.timetable.school.School
import com.liangyuchen.timetable.school.SchoolImport
import com.liangyuchen.timetable.pdf.PdfImport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = CourseRepository(app)
    private val appContext = app.applicationContext

    var data: ScheduleData by mutableStateOf(repository.load())
        private set

    /** 当前显示的周次 */
    var week: Int by mutableStateOf(ScheduleCalc.currentWeek(data))
        private set

    /** 导入 PDF 的状态 */
    var importing: Boolean by mutableStateOf(false)
        private set
    var importResult: ParsedTimetable? by mutableStateOf(null)
        private set
    var importError: String? by mutableStateOf(null)
        private set
    /** 这次导入选的是哪所学校。 */
    var importSchool: School by mutableStateOf(School.fromId(data.schoolId))
        private set

    val today: LocalDate = LocalDate.now()

    fun weekOfToday(): Int = ScheduleCalc.currentWeek(data, today)

    fun goToWeek(target: Int) {
        week = target.coerceIn(1, data.totalWeeks.coerceAtLeast(1))
    }

    fun previousWeek() = goToWeek(week - 1)

    fun nextWeek() = goToWeek(week + 1)

    fun goToToday() = goToWeek(weekOfToday())

    // ------------------------------------------------------------ PDF 导入

    /** 解析所选文件（按学校分派解析方案）；结果放进 [importResult] 供界面预览确认。 */
    fun startImport(uri: Uri, school: School = School.fromId(data.schoolId)) {
        importing = true
        importError = null
        importResult = null
        importSchool = school
        viewModelScope.launch {
            val parsed = withContext(Dispatchers.IO) {
                SchoolImport.parse(appContext, uri, school)
            }
            importing = false
            if (parsed.courses.isEmpty()) {
                importError = parsed.warnings.firstOrNull()
                    ?: "这个文件里没有解析出课程（学校选对了吗？）"
            } else {
                importResult = parsed
            }
        }
    }

    fun cancelImport() {
        importResult = null
        importError = null
    }

    fun dismissImportError() {
        importError = null
    }

    /** 确认导入：用解析结果替换课表；开学日期保留，作息按文件自带的时间同步。 */
    fun confirmImport() {
        val parsed = importResult ?: return
        update(PdfImport.toScheduleData(parsed, data, importSchool.id))
        importResult = null
        week = weekOfToday()
    }

    // -------------------------------------------------------------- 设置

    /** 修改开学日期（第 1 周周一）。 */
    fun setTermStart(date: LocalDate) {
        update(data.copy(termStartDate = ScheduleCalc.format(date)))
    }

    fun setTotalWeeks(weeks: Int) {
        update(data.copy(totalWeeks = weeks.coerceIn(1, 30)))
    }

    /** 修改某个节次的上下课时间。 */
    fun setPeriodTime(index: Int, start: String, end: String) {
        val periods: List<Period> = data.periods.map { p ->
            if (p.index == index) p.copy(start = start.trim(), end = end.trim()) else p
        }
        update(data.copy(periods = periods))
    }

    /** 清空课表：课程清掉，开学日期与作息时间保留。 */
    /** 新增或覆盖一门课（编辑模式用）。 */
    fun upsertCourse(course: Course) {
        val list = data.courses.filterNot { it.id == course.id } + course
        update(data.copy(courses = list))
    }

    /** 只改位置：始终从当前数据里取那门课，避免拿到旧对象。 */
    fun moveCourse(id: String, day: Int, periodFrom: Int, periodTo: Int) {
        val course = data.courses.firstOrNull { it.id == id } ?: return
        update(
            data.copy(
                courses = data.courses.map {
                    if (it.id == course.id) {
                        it.copy(day = day, periodFrom = periodFrom, periodTo = periodTo)
                    } else {
                        it
                    }
                },
            ),
        )
    }

    /** 只改节次长度，同样从当前数据取。 */
    fun resizeCourse(id: String, periodFrom: Int, periodTo: Int) {
        val course = data.courses.firstOrNull { it.id == id } ?: return
        update(
            data.copy(
                courses = data.courses.map {
                    if (it.id == course.id) it.copy(periodFrom = periodFrom, periodTo = periodTo) else it
                },
            ),
        )
    }

    /** 删除一门课。 */
    fun deleteCourse(id: String) {
        update(data.copy(courses = data.courses.filterNot { it.id == id }))
    }

    fun clearCourses() {
        update(data.copy(courses = emptyList()))
        week = 1
    }

    /** 课表是否为空（用来显示首次导入引导）。 */
    val hasCourses: Boolean get() = data.courses.isNotEmpty()

    private fun update(next: ScheduleData) {
        data = next
        repository.save(next)
        if (week > next.totalWeeks) week = next.totalWeeks
    }
}
