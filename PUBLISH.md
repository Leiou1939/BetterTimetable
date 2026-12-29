# 发布指南

BetterTimetable 使用 GitHub Actions 自动构建及发布 Android 安装包，官网服务器验证并同步 GitHub 的正式 Release；应用内更新只读取官网发布清单 `https://bettertimetable.top/release.json` 并下载同域名 `/downloads/` 下的 APK。启动时不自动检查。

## 发布新版本

1. 修改根目录的 `VERSION`（显示版本，例如 `1.7.5`）和 `VERSION_CODE`（Android 安装版本号，必须大于此前已发放的安装包）。
2. 编写 `.github/release-notes/<版本号>.md`，整理面向用户的更新说明。
3. 提交改动并推送至默认分支。GitHub Actions 会编译 APK、生成更新清单和可用的差分补丁，然后创建对应 Release。
4. 在 Actions 确认构建成功，在 Releases 检查版本、发布说明和附件。

验收构建：在 Actions 手动运行 Build & Release，保持 preview=true，并填写验收版本和内部版本号。该运行只上传短期 Actions artifact，不创建 Release、不修改 VERSION，也不触发应用内更新。公开仓库的 Actions 附件可能被有仓库读取权限的人下载；如需完全私下验收，应在本机签名构建。

同一版本已正式发布时不应重新覆盖附件。后续修改请提升版本号，以免影响差分更新和已安装用户。

## 发布附件

| 文件 | 用途 |
| --- | --- |
| `timetable-<版本号>.apk` | 完整 Android 安装包 |
| `patch-<版本号>.ttpatch` | 基于指定旧安装包生成的差分补丁（可选） |
| `update.json` | 安装包哈希、补丁大小及来源哈希 |

现阶段官网更新仅提供完整 APK；旧版 GitHub Releases 保留既有差分附件机制。新版 App 校验官网清单中的大小、SHA-256、包名、版本代码，并验证 APK 签名与已安装的新正式签名一致。官网不可用时不回退 GitHub。

## 签名与反馈

正式发行必须使用独立、保密的应用签名密钥；调试签名仅供本机测试。构建缺少正式签名时直接失败，不允许回退为调试签名。旧发行签名已不再适用于后续正式发布。保留原应用包名，使用 Android APK v3 签名轮换链保留符合条件的旧版用户数据。轮换后的正式更新要求 Android 9（API 28）及以上；Android 8 无法用此机制无损覆盖升级。在 Android 9–12L 和 13+ 设备完成真实覆盖安装、数据及提醒回归验证前，不提升 VERSION 或发布新签名版本。

### 配置签名

在你自己控制的安全设备上生成正式 keystore，设置强密码，并离线加密备份。不要将 keystore、密码或访问令牌发送到聊天、提交到仓库或保存到服务器。

在 GitHub 仓库 Settings → Secrets and variables → Actions 中配置以下 Repository secrets：

- `ANDROID_RELEASE_KEYSTORE_BASE64`：正式 keystore 的 Base64 内容（不是加密）。
- `ANDROID_RELEASE_STORE_PASSWORD`：keystore 密码。
- `ANDROID_RELEASE_KEY_ALIAS`：正式密钥别名。
- `ANDROID_RELEASE_KEY_PASSWORD`：正式密钥密码。
- `ANDROID_RELEASE_CERT_SHA256`：预期签名证书 SHA-256 指纹。
- `ANDROID_RELEASE_LINEAGE_BASE64`：由旧签名证书与新正式签名证书建立的 APK v3 轮换证明文件（不是私钥）。

本地 release 构建使用同等的 Gradle properties 或环境变量：`TIMETABLE_STORE_FILE`、`TIMETABLE_STORE_PASSWORD`、`TIMETABLE_KEY_ALIAS`、`TIMETABLE_KEY_PASSWORD`、`TIMETABLE_CERT_SHA256`。禁止将这些值提交到 Git。CI 发布前必须验证 APK 签名证书与预期指纹一致，并验证轮换链的起点、终点及旧证书权限；缺少任何配置时不发布。

轮换链仅为旧证书保留 installed-data 权限（允许覆盖安装后继承数据），禁止旧证书的 rollback、shared UID、signature permission 和 auth 权限。旧签名私钥不得上传到 CI；只在受控设备上生成一次轮换证明。后续正式版始终使用新私钥和同一轮换链。调试、本地签名产物均不得作为正式轮换更新分发。

验收时保留 1.7.8，先录入样例课表并设置提醒，分别在 Android 9、12/12L、13 及更高版本上覆盖安装测试包；确认原数据、设置、日历提醒及应用内下载更新正常。签名轮换尚未完成前，不能将旧密钥视为安全。官网同步服务目前固定信任 1.7.8 的旧证书；发布轮换版本前必须在服务器端独立配置新正式证书指纹，不能仅信任旧证书签出的任意轮换证明，并验证新版 APK 已同步及官网清单一致。

公开 APK 使用浏览器预填 GitHub Issue 的反馈方式，避免把 GitHub 写入令牌打包进安装包。用户可自行检查内容后完成提交。

## 排查

- 构建失败时，先检查 Actions 中失败步骤的日志、SDK 与 Gradle 配置。
- 下载失败时，可在 [官方网站](https://bettertimetable.top) 手动获取完整安装包。
- 若本地测试版本的显示版本号高于正式版，应用内自动更新可能不提示；可手动安装内部版本号更高且签名一致的正式 APK。
