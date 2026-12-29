package com.liangyuchen.timetable.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.liangyuchen.timetable.BuildConfig
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** 仅使用星启课表官网发布的正式版本。 */
data class UpdateInfo(
    val tag: String,
    val versionCode: Int,
    val title: String,
    val notes: String,
    val apkUrl: String,
    val apkSize: Long,
    val publishedAt: String,
    val apkSha256: String,
)

object UpdateChecker {
    const val WEBSITE = "https://bettertimetable.top"
    private const val MANIFEST = "$WEBSITE/release.json"
    private const val MAX_MANIFEST = 64 * 1024
    private const val MAX_APK = 200L * 1024 * 1024
    private const val MIN_APK = 100_000L
    private const val USER_AGENT = "BetterTimetable-Updater"
    private val stableVersion = Regex("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}")
    private val digest = Regex("[0-9a-f]{64}")

    /** 仅用于独立的开源仓库/反馈入口，不参与更新。 */
    fun repo(context: Context): String =
        UpdateSettings.repo(context).trim().ifBlank { BuildConfig.UPDATE_REPO.trim() }

    fun localVersionName(): String = BuildConfig.VERSION_NAME
    fun localVersionCode(): Int = BuildConfig.VERSION_CODE

    // 本机版本和服务器版本均使用真实 Android versionCode，避免从 tag 推算。
    fun checkForUpdate(context: Context): UpdateInfo? {
        val conn = connection(MANIFEST, "application/json")
        val obj = try {
            requireSuccess(conn)
            val bytes = conn.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    check(out.size() + count <= MAX_MANIFEST) { "更新清单过大" }
                    out.write(buffer, 0, count)
                }
                out.toByteArray()
            }
            JSONObject(bytes.toString(Charsets.UTF_8))
        } finally {
            conn.disconnect()
        }
        val name = obj.getString("name")
        val tag = obj.getString("tag")
        val code = obj.getInt("code")
        val filename = obj.getString("filename")
        val hash = obj.getString("sha256").lowercase()
        val size = obj.getLong("size")
        check(stableVersion.matches(name) && tag == "v$name") { "服务器版本格式无效" }
        check(code > 0 && obj.getString("package") == context.packageName) { "发布包名或版本代码无效" }
        check(filename == "timetable-$name.apk" && digest.matches(hash) && size in MIN_APK..MAX_APK) {
            "服务器安装包信息无效"
        }
        val local = localVersionCode()
        if (code <= local || !isNewer(name, localVersionName())) return null

        // 服务端历史清单的 url 字段可能仍指向上游仓库。故意忽略它，
        // 仅由经验证的文件名拼接官网固定路径，不允许第三方地址。
        return UpdateInfo(
            tag = tag,
            versionCode = code,
            title = "星启课表 $name",
            notes = obj.optString("notes", "").take(4000),
            apkUrl = "$WEBSITE/downloads/$filename",
            apkSize = size,
            publishedAt = obj.optString("publishedAt", ""),
            apkSha256 = hash,
        )
    }

    private fun isNewer(remote: String, local: String): Boolean {
        fun parts(s: String) = s.split('.').map { it.toIntOrNull() ?: 0 }
        val a = parts(remote)
        val b = parts(local)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    fun downloadApk(
        context: Context,
        info: UpdateInfo,
        onProgress: (downloaded: Long, total: Long) -> Unit,
    ): File {
        val name = info.tag.removePrefix("v")
        check(stableVersion.matches(name) && info.tag == "v$name" &&
            info.apkUrl == "$WEBSITE/downloads/timetable-$name.apk" &&
            info.apkSize in MIN_APK..MAX_APK && digest.matches(info.apkSha256) &&
            info.versionCode > localVersionCode() && isNewer(name, localVersionName())) {
            "更新地址或版本信息无效"
        }
        val dir = File(context.cacheDir, "update").apply { mkdirs() }
        val target = File(dir, "timetable-${info.tag}.apk")
        val part = File(dir, "timetable-${info.tag}.part.apk")
        fun valid(file: File): Boolean = file.isFile && file.length() == info.apkSize &&
            BsPatch.sha256(file) == info.apkSha256 && verifyPackage(context, file, info)
        if (runCatching { valid(target) }.getOrDefault(false)) {
            onProgress(target.length(), info.apkSize)
            return target
        }
        target.delete()
        part.delete()
        val conn = connection(info.apkUrl, "application/octet-stream")
        try {
            requireSuccess(conn)
            val declared = conn.contentLengthLong
            check(declared < 0 || declared == info.apkSize) { "安装包大小与清单不一致" }
            conn.inputStream.use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var downloaded = 0L
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        downloaded += count
                        check(downloaded <= info.apkSize) { "安装包超过清单大小" }
                        output.write(buffer, 0, count)
                        onProgress(downloaded, info.apkSize)
                    }
                }
            }
            check(valid(part)) { "安装包完整性、包名、版本或签名校验失败" }
            check(part.renameTo(target)) { "无法保存安装包" }
            return target
        } finally {
            conn.disconnect()
            part.delete()
        }
    }

    @Suppress("DEPRECATION")
    private fun verifyPackage(context: Context, apk: File, info: UpdateInfo): Boolean {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
            else PackageManager.GET_SIGNATURES
        val candidate = pm.getPackageArchiveInfo(apk.absolutePath, flags) ?: return false
        val installed = pm.getPackageInfo(context.packageName, flags)
        if (candidate.packageName != context.packageName ||
            PackageInfoCompat.getLongVersionCode(candidate) != info.versionCode.toLong() ||
            candidate.versionName != info.tag.removePrefix("v")) return false
        // 正式轮换后的常规更新必须继续使用设备当前的正式签名。
        // 不相信服务器传来的证书声明；系统安装器还会独立执行签名验证。
        fun signers(p: PackageInfo): Set<String> {
            val certs = if (Build.VERSION.SDK_INT >= 28) p.signingInfo?.apkContentsSigners
                else p.signatures
            return certs.orEmpty().map { cert ->
                MessageDigest.getInstance("SHA-256").digest(cert.toByteArray())
                    .joinToString("") { "%02x".format(it.toInt() and 0xff) }
            }.toSet()
        }
        val current = signers(installed)
        return current.isNotEmpty() && signers(candidate) == current
    }

    private fun connection(url: String, accept: String): HttpURLConnection {
        check(url == MANIFEST || url.startsWith("$WEBSITE/downloads/timetable-")) { "不可信的更新地址" }
        return (URL(url).openConnection() as HttpURLConnection).apply {
            // 官网 HTTPS 强制同源；任何重定向均不跟随。
            instanceFollowRedirects = false
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", accept)
            useCaches = false
        }
    }

    private fun requireSuccess(conn: HttpURLConnection) {
        val code = conn.responseCode
        check(code == 200) { "官网更新服务暂不可用（HTTP $code），请稍后重试" }
    }
}
