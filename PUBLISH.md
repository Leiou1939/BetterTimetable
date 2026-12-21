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

维持发布签名的一致性，否则 Android 无法覆盖安装。当前工程采用既有项目调试签名用于项目分发；正式签名迁移需要单独规划。不要将私人发布密钥或访问令牌提交至仓库。

公开 APK 使用浏览器预填 GitHub Issue 的反馈方式，避免把 GitHub 写入令牌打包进安装包。用户可自行检查内容后完成提交。

## 排查

- 构建失败时，先检查 Actions 中失败步骤的日志、SDK 与 Gradle 配置。
- 下载失败时，可在 [Releases](https://github.com/Leiou1939/BetterTimetable/releases/latest) 手动获取完整安装包。
- 若本地测试版本的显示版本号高于正式版，应用内自动更新可能不提示；可手动安装内部版本号更高且签名一致的正式 APK。
