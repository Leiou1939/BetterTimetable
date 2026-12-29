<div align="center">

# 星启课表 · BetterTimetable

**课表，本该如此简单。**

把教务系统的课表导入 Android 手机，离线查课、拖动调课、上课前收到提醒。

[![最新正式版](https://img.shields.io/github/v/release/Leiou1939/BetterTimetable?label=Release&color=3578bd)](https://github.com/Leiou1939/BetterTimetable/releases/latest)
[![发布附件累计下载量](https://img.shields.io/github/downloads/Leiou1939/BetterTimetable/total?label=Downloads&color=087f73)](https://github.com/Leiou1939/BetterTimetable/releases)
![Android 8.0 及以上](https://img.shields.io/badge/Android-8.0%2B-267451?logo=android&logoColor=white)
[![MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-67539b)](LICENSE)

**[下载最新版 APK](https://github.com/Leiou1939/BetterTimetable/releases/latest)** · [支持的学校与文件](#支持的学校与文件) · [版本记录](https://github.com/Leiou1939/BetterTimetable/releases) · [提交反馈](https://github.com/Leiou1939/BetterTimetable/issues/new/choose)

<img src="docs/timetable.svg" width="760" alt="星启课表（BetterTimetable）应用图标与三项功能：课表导入、离线查课、日历提醒">

</div>

## 快速开始

1. 在 [最新发布页](https://github.com/Leiou1939/BetterTimetable/releases/latest) 的 **Assets** 中下载 `timetable-版本号.apk` 并安装。首次安装无需下载补丁或 JSON 文件。
2. 打开「导入课表」，选择学校并导入教务系统导出的原始文件。预览时核对周次、单双周、教师和教室。
3. 在设置中确认开学第一周、学期总周数和每节课的起止时间。如需提醒，授权访问系统日历并同步课程。

## 支持的学校与文件

| 学校 | 支持格式 | 说明 |
| --- | --- | --- |
| 沈阳师范大学 | PDF | 支持文字层课表及跨页课程 |
| 沈阳航空航天大学 | PDF | 与沈阳师范大学共用解析器 |
| 大连工业大学 | Word（.docx） | 支持表格合并和一格多课 |
| 辽宁石油化工大学 | Excel（.xls） | 支持合并单元格和一格多课 |
| 沈阳工程学院 | Excel（.xls） | 识别文件中的大节作息时间 |

请选择学校对应的教务原始导出文件。目前不支持截图式 PDF、旧版 Word .doc 或 Excel .xlsx。不同年份的教务版式可能有所变化。

如果你的学校不在列表中，可在导入页面选择「没有你的学校？」或提交 [高校适配申请](https://github.com/Leiou1939/BetterTimetable/issues/new?template=03-school.yml)，附上脱敏的课表示例与学校名称。

## 日常使用

| 想做什么 | 操作 |
| --- | --- |
| 查看下一节课 | 在日视图和周视图间切换，左右滑动翻周。时间线标出当前进度，也能查看下课倒计时。 |
| 临时调课或补课 | 开启编辑模式，长按课程块移动，拖动上下边缘调整节次。支持新增和删除课程，保存时检查冲突。 |
| 设置上课提醒 | 在日历设置中选择提前 0–60 分钟提醒，可开启导入后自动同步，也可清理应用创建的日程。 |
| 更新应用 | 仅在「关于 → 检查更新」手动检查。通过官网 HTTPS 后台下载完整安装包，不在启动时主动提示。 |

Android 可能会提示允许从当前来源安装应用。同一签名的新版可直接覆盖安装。

## 隐私与数据

课表与个人设置在本机存储，日常查看和编辑可离线完成。系统日历同步会在授权后写入选定的日历账户。若该账户启用了云同步，日程将按账户自身的规则同步。

检查更新只访问 https://bettertimetable.top 的发布清单与下载目录，不直接访问 GitHub。发送反馈或申请适配新学校时，请先检查将提交的信息，并删除学号、姓名等个人信息。公开 Issue 中不应上传未经脱敏的真实课表。

## 反馈与贡献

欢迎通过 [反馈入口](https://github.com/Leiou1939/BetterTimetable/issues/new/choose) 选择 Bug 反馈、功能建议或高校适配申请。提交前请先搜索 [已有 Issues](https://github.com/Leiou1939/BetterTimetable/issues)。反馈导入问题时，建议注明学校、文件格式、应用版本、预期结果和实际表现，并附上脱敏示例。

感谢每一位参与测试和提供课表版式反馈的同学。

## 开发与构建

<details>
<summary>查看构建环境、命令与项目结构</summary>

项目采用 Kotlin、Jetpack Compose 和 Material 3。PDF、BIFF8 Excel 以及 DOCX 的课表解析逻辑由项目自行实现，无需额外引入文档解析框架。

构建环境为 JDK 17、Android SDK 34、Gradle 8.9。

```bash
./gradlew assembleDebug

./gradlew assembleRelease \
  -PappVersionName="$(cat VERSION)" \
  -PappVersionCode="$(cat VERSION_CODE)" \
  -PupdateRepo=Leiou1939/BetterTimetable
```

正式 release 构建须先按 [PUBLISH.md](PUBLISH.md) 配置独立签名密钥；缺少签名时构建失败，调试签名只用于本地测试。

发布构建产物位于 `app/build/outputs/apk/release/app-release.apk`。Windows 下可将 `./gradlew` 替换为 `gradlew.bat`，并将版本参数替换为文件中的实际值。

### 项目结构

| 路径（相对于 `app/src/main/java/com/liangyuchen/timetable/`） | 职责 |
| --- | --- |
| `MainActivity.kt`、`AppViewModel.kt` | 应用入口、课表状态与业务逻辑 |
| `data/` | 课程数据、持久化、日历同步、周次计算 |
| `pdf/`、`xls/` | PDF 与 Excel 文件解析 |
| `school/` | 学校列表与各类课表导入方案 |
| `ui/` | 课表网格、课程编辑、设置、导入界面 |
| `update/` | 版本检查、差分补丁、后台下载、反馈 |

`tools/` 包含补丁生成、更新清单与回归测试工具。GitHub Actions 根据根目录的 `VERSION` 和 `VERSION_CODE` 构建发布包，生成 SHA-256 校验信息，并上传至 Releases。有关发布流程请见 [PUBLISH.md](PUBLISH.md)。

</details>

## 许可证

本项目自有代码采用 [MIT + NO CLAUDE License（MITNC-1.0）](LICENSE)，允许符合许可证条件的使用、修改、再分发及商业使用，但排除 Anthropic 及许可证定义的相关主体和用途。第三方依赖仍遵循各自的许可证。具体授权条件以 [LICENSE](LICENSE) 原文为准。
