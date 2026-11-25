package com.liangyuchen.timetable.update

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * 下载进度：前台服务写，更新弹窗读（同一进程，不需要 IPC）。
 *
 * percent = -1 表示没在下载；100 表示下载完成、[apkPath] 可用。
 */
object UpdateProgress {
    val percent = MutableStateFlow(-1)
    val apkPath = MutableStateFlow<String?>(null)
    val error = MutableStateFlow<String?>(null)

    fun start() {
        percent.value = 0
        apkPath.value = null
        error.value = null
    }

    fun update(p: Int) {
        if (apkPath.value == null) percent.value = p.coerceIn(0, 99)
    }

    fun done(path: String) {
        percent.value = 100
        apkPath.value = path
    }

    fun fail(message: String) {
        percent.value = -1
        error.value = message
    }

    fun reset() {
        percent.value = -1
        apkPath.value = null
        error.value = null
    }
}
