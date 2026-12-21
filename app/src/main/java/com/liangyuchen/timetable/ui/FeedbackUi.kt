package com.liangyuchen.timetable.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import com.liangyuchen.timetable.ui.PressButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.liangyuchen.timetable.ui.PressTextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liangyuchen.timetable.update.Feedback
import com.liangyuchen.timetable.update.UpdateChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 反馈类型：决定 GitHub Issue 的 label。 */
private enum class Kind(val label: String, val title: String, val ghLabel: String) {
    BUG("bug 反馈", "Bug 反馈", "bug"),
    IDEA("新功能建议", "新功能建议", "enhancement"),
}

/**
 * 问题反馈：选类型 → 写问题 → 直接建对应类型的 GitHub Issue。
 */
@Composable
fun FeedbackDialog(
    context: Context,
    repo: String,
    @Suppress("UNUSED_PARAMETER") schoolName: String,
    onDismiss: () -> Unit,
) {
    var description by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(Kind.BUG) }
    var error by remember { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }
    var doneUrl by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val body = Feedback.buildBody(
        description = description,
        contact = "",
        appVersion = UpdateChecker.localVersionName(),
        versionCode = UpdateChecker.localVersionCode(),
        school = schoolName,
    )

    fun openInBrowser() {
        runCatching {
            val uri = Feedback.issueUri(repo, "${kind.title}：${Feedback.buildTitle(description)}", body, kind.ghLabel)
            context.startActivity(
                android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            Feedback.remember(context, description)
            onDismiss()
        }.onFailure {
            error = "打不开浏览器：${it.message ?: it.javaClass.simpleName}"
        }
    }

    fun submit() {
        val problem = Feedback.validate(context, description)
        error = problem
        if (problem != null) return
        if (!Feedback.canSubmitDirectly()) {
            openInBrowser()
            return
        }
        sending = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    Feedback.submitDirectly(
                        repo,
                        "${kind.title}：${Feedback.buildTitle(description)}",
                        body,
                        kind.ghLabel,
                    )
                }
            }
            sending = false
            result.onSuccess { url ->
                Feedback.remember(context, description)
                doneUrl = url
            }.onFailure {
                error = "自动提交失败（${it.message ?: "未知原因"}），改用浏览器提交"
                openInBrowser()
            }
        }
    }

    doneUrl?.let { url ->
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("已提交", fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    Text("已经创建 GitHub Issue", fontSize = 13.sp)
                    if (url.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(url, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = { PressButton(onClick = onDismiss) { Text("好") } },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("反馈问题", fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                // 类型：决定 Issue 打 bug 还是 enhancement
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Kind.entries.forEach { k ->
                        val on = k == kind
                        Text(
                            k.label,
                            fontSize = 13.sp,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (on) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .background(
                                    if (on) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                )
                                .clickable {
                                    kind = k
                                    error = null
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it.take(Feedback.MAX_LENGTH)
                        error = null
                    },
                    label = { Text("遇到的问题", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 8,
                )
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            PressButton(onClick = { submit() }, enabled = !sending) {
                Text(if (sending) "提交中…" else "提交")
            }
        },
        dismissButton = { PressTextButton(onClick = onDismiss) { Text("取消") } },
    )
}
