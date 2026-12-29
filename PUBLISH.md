# 发布指南

BetterTimetable 使用 GitHub Actions 自动构建及发布 Android 安装包，应用内更新读取仓库的 GitHub Releases。

## 发布新版本

1. 修改根目录的 `VERSION`（显示版本，例如 `1.7.5`）和 `VERSION_CODE`（Android 安装版本号，必须大于此前已发放的安装包）。
2. 编写 `.github/release-notes/<版本号>.md`，整理面向用户的更新说明。
3. 提交改动并推送至默认分支。GitHub Actions 会编译 APK、生成更新清单和可用的差分补丁，然后创建对应 Release。
4. 在 Actions 确认构建成功，在 Releases 检查版本、发布说明和附件。

同一版本已正式发布时不应重新覆盖附件。后续修改请提升版本号，以免影响差分更新和已安装用户。

## 发布附件

| 文件 | 用途 |
| --- | --- |
| `timetable-<版本号>.apk` | 完整 Android 安装包 |
| `patch-<版本号>.ttpatch` | 基于指定旧安装包生成的差分补丁（可选） |
| `update.json` | 安装包哈希、补丁大小及来源哈希 |

差分更新仅在安装包哈希匹配时使用；应用在本机还原完整 APK 并验证哈希。补丁不适用时自动回退整包下载。

## 签名与反馈

正式发行必须使用独立、保密的应用签名密钥；调试签名仅供本机测试。构建缺少正式签名时直接失败，不允许回退为调试签名。旧发行签名已不再适用于后续正式发布。保留现有版本并单独规划用户数据迁移；未经验证不得发布新签名版本。

### 配置签名

在你自己控制的安全设备上生成正式 keystore，设置强密码，并离线加密备份。不要将 keystore、密码或访问令牌发送到聊天、提交到仓库或保存到服务器。

在 GitHub 仓库 Settings → Secrets and variables → Actions 中配置以下 Repository secrets：

- `ANDROID_RELEASE_KEYSTORE_BASE64`：正式 keystore 的 Base64 内容（不是加密）。
- `ANDROID_RELEASE_STORE_PASSWORD`：keystore 密码。
- `ANDROID_RELEASE_KEY_ALIAS`：正式密钥别名。
- `ANDROID_RELEASE_KEY_PASSWORD`：正式密钥密码。
- `ANDROID_RELEASE_CERT_SHA256`：预期签名证书 SHA-256 指纹。

本地 release 构建使用同等的 Gradle properties 或环境变量：`TIMETABLE_STORE_FILE`、`TIMETABLE_STORE_PASSWORD`、`TIMETABLE_KEY_ALIAS`、`TIMETABLE_KEY_PASSWORD`、`TIMETABLE_CERT_SHA256`。禁止将这些值提交到 Git。CI 发布前必须验证 APK 签名证书与预期指纹一致；缺少任何配置时不发布。

公开 APK 使用浏览器预填 GitHub Issue 的反馈方式，避免把 GitHub 写入令牌打包进安装包。用户可自行检查内容后完成提交。

## 排查

- 构建失败时，先检查 Actions 中失败步骤的日志、SDK 与 Gradle 配置。
- 下载失败时，可在 [Releases](https://github.com/Leiou1939/BetterTimetable/releases/latest) 手动获取完整安装包。
- 若本地测试版本的显示版本号高于正式版，应用内自动更新可能不提示；可手动安装内部版本号更高且签名一致的正式 APK。
