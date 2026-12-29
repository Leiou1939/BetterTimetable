package com.liangyuchen.timetable.update

import java.io.File
import androidx.compose.runtime.collectAsState
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import com.liangyuchen.timetable.ui.PressButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.liangyuchen.timetable.ui.PressOutlinedButton
import androidx.compose.material3.Text
import com.liangyuchen.timetable.ui.PressTextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun UpdateInfo.sizeHint(): String = " · %.1f MB".format(apkSize / 1048576.0)

/** 更新流程的状态机。 */
private sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class Latest(val version: String) : UpdateState
    data class Found(val info: UpdateInfo) : UpdateState
    /** 已交给前台服务在后台下载，进度看通知栏。 */
    data object InBackground : UpdateState
    data class Failed(val message: String) : UpdateState
}

/** 仅由用户在关于页手动打开：查询官网发布清单并下载 APK。 */
@Composable
fun UpdateDialog(
    context: Context,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }

    fun startDownload(info: UpdateInfo) {
        runCatching { UpdateDownloadService.start(context, info) }
            .onSuccess { state = UpdateState.InBackground }
            .onFailure {
                state = UpdateState.Failed(
                    "无法启动后台下载：${it.message ?: it.javaClass.simpleName}",
                )
            }
    }

    fun startCheck() {
        state = UpdateState.Checking
        scope.launch {
            state = try {
                val info = withContext(Dispatchers.IO) {
                    UpdateChecker.checkForUpdate(context)
                }
                if (info == null) {
                    UpdateState.Latest(UpdateChecker.localVersionName())
                } else {
                    UpdateState.Found(info)
                }
            } catch (t: Throwable) {
                UpdateState.Failed(t.message ?: t.javaClass.simpleName)
            }
        }
    }

    // 只有手动打开此对话框才检查更新。
    LaunchedEffect(Unit) { startCheck() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("软件更新", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    "当前版本 ${UpdateChecker.localVersionName()}" +
                        "（${UpdateChecker.localVersionCode()}）",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "更新源：星启课表官网",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                )

                when (val s = state) {
                    is UpdateState.Idle, is UpdateState.Checking ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("正在检查更新…", fontSize = 12.sp)
                        }

                    is UpdateState.Latest -> Text(
                        text = "已是最新版本（${s.version}）。",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    is UpdateState.Failed -> {
                        Text(
                            text = s.message,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(Modifier.height(8.dp))
                        PressOutlinedButton(
                            onClick = {
                                val url = UpdateChecker.WEBSITE
                                runCatching {
                                    context.startActivity(
                                        android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse(url),
                                        ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("打开官方网站", fontSize = 12.sp) }
                    }

                    is UpdateState.Found -> {
                        Text(
                            text = "${s.info.title.ifBlank { s.info.tag }}（${s.info.tag}）" +
                                s.info.sizeHint(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (s.info.publishedAt.isNotEmpty()) {
                            Text(
                                text = "发布于 " + s.info.publishedAt.replace("T", " ").take(16),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("更新内容", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = s.info.notes.ifBlank { "本次没有填写更新说明。" },
                            fontSize = 11.sp,
                            lineHeight = 17.sp,
                            maxLines = 16,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    is UpdateState.InBackground -> {
                        val pct by UpdateProgress.percent.collectAsState()
                        val apkPath by UpdateProgress.apkPath.collectAsState()
                        val failure by UpdateProgress.error.collectAsState()
                        val apkFile = apkPath?.let { File(it) }

                        if (failure != null) {
                            Text("下载失败：$failure", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                        }

                        if (apkFile != null && apkFile.exists()) {
                            // ---- 下载完成：直接在这个窗口里装
                            Text("下载完成", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            if (!ApkInstaller.canInstall(context)) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "系统需要你允许「星启课表」安装应用。点下面的按钮，会直接打开这个开关。",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                Spacer(Modifier.height(6.dp))
                                PressOutlinedButton(
                                    onClick = { ApkInstaller.openInstallPermission(context) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text("去允许安装") }
                            }
                        } else {
                            // ---- 下载中
                            val progress = (pct.coerceAtLeast(0)) / 100f
                            LinearProgressIndicator(
                                progress = progress,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                if (pct < 0) "正在准备下载…" else "正在下载 $pct%",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val s = state
            when (s) {
                is UpdateState.Found -> PressButton(onClick = { startDownload(s.info) }) {
                    Text("下载并安装")
                }

                is UpdateState.Checking -> PressButton(
                    onClick = {},
                    enabled = false,
                ) { Text("请稍候") }

                is UpdateState.InBackground -> {
                    val apkPath by UpdateProgress.apkPath.collectAsState()
                    val apkFile = apkPath?.let { File(it) }
                    if (apkFile != null && apkFile.exists()) {
                        PressButton(onClick = {
                            if (ApkInstaller.canInstall(context)) {
                                ApkInstaller.install(context, apkFile)
                            } else {
                                ApkInstaller.openInstallPermission(context)
                            }
                        }) { Text("立即安装") }
                    } else {
                        PressButton(onClick = onDismiss) { Text("收起") }
                    }
                }

                is UpdateState.Failed -> PressButton(onClick = { startCheck() }) { Text("重试") }

                else -> PressButton(onClick = { startCheck() }) { Text("检查更新") }
            }
        },
        dismissButton = {
            PressTextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}
