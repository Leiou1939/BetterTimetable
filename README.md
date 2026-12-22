# BetterTimetable · 课程表

面向高校学生的轻量 Android 课表应用。导入教务系统导出的文件，即可在手机上查看每周课程、编辑课程安排，并将上课提醒同步至系统日历。

**当前正式版 1.7.5** · Android 8.0 及以上 · Kotlin / Jetpack Compose

[下载最新版](https://github.com/Leiou1939/BetterTimetable/releases/latest) · [版本记录](https://github.com/Leiou1939/BetterTimetable/releases) · [问题反馈](https://github.com/Leiou1939/BetterTimetable/issues)

## 功能

- **课表浏览** — 支持周视图与日视图、左右滑动翻周、当前时间线、下一节课及下课倒计时。根据屏幕尺寸调整布局，小屏可滚动查看完整课表。
- **课程编辑** — 支持新建、修改、删除和补课安排。长按课程块可移动，拖动上下端可调整节次，保存时检查时间冲突。
- **教务导入** — 支持指定学校导出的 PDF、Word 和 Excel 课表，识别周次、单双周、教师、教室等信息，并在导入前预览。
- **系统日历** — 将整学期课程同步到手机日历，支持提前 0–60 分钟提醒、导入后自动同步，以及清理本应用创建的日程。
- **应用内更新** — 启动时检查 GitHub Releases，支持后台下载、安装及匹配安装包时的差分更新。

## 支持的学校与文件

| 学校 | 支持格式 | 说明 |
| --- | --- | --- |
| 沈阳师范大学 | PDF | 支持文字层课表及跨页课程 |
| 沈阳航空航天大学 | PDF | 与沈阳师范大学共用解析器 |
| 大连工业大学 | Word（.docx） | 支持表格合并和一格多课 |
| 辽宁石油化工大学 | Excel（.xls） | 支持合并单元格和一格多课 |
| 沈阳工程学院 | Excel（.xls） | 识别文件中的大节作息时间 |

请选择学校对应的教务原始导出文件。目前不支持截图式 PDF、旧版 Word .doc 或 Excel .xlsx。不同年份的教务版式可能有所变化。

如果你的学校不在列表中，可在导入页面选择「没有你的学校？」或提交 [Issue](https://github.com/Leiou1939/BetterTimetable/issues/new)，附上脱敏的课表示例与学校名称。

## 快速开始

1. 前往 [Releases](https://github.com/Leiou1939/BetterTimetable/releases/latest)，下载 `timetable-版本号.apk`。
2. 安装并打开应用，选择「导入课表」，按学校和文件格式导入。
3. 核对导入预览，在设置中确认开学日期、总周数及作息时间。
4. 通过课表顶部查看周次，点击课程查看详情，开启编辑模式调整安排。

如需系统通知，请允许日历相关权限并在设置中同步日历。应用更新时，Android 可能要求允许从该来源安装应用。已使用同一签名安装的版本可直接覆盖更新。

## 设置

| 分类 | 功能 |
| --- | --- |
| 课表 | 开学第一周、学期总周数、导入与回到本周 |
| 作息 | 编辑每节课的起止时间 |
| 日历 | 提前提醒、自动同步、清理应用创建的日程 |
| 关于 | 检查更新、访问项目仓库、反馈问题 |

## 隐私与数据

课表与个人设置在本机存储，日常查看和编辑可离线完成。系统日历同步会在授权后写入选定的日历账户。若该账户启用了云同步，日程将按账户自身的规则同步。

检查更新会访问 GitHub。发送反馈或申请适配新学校时，请先检查将提交的信息，并删除学号、姓名等个人信息。公开 Issue 中不应上传未经脱敏的真实课表。

## 开发与构建

项目采用 Kotlin、Jetpack Compose 和 Material 3。PDF、BIFF8 Excel 以及 DOCX 的课表解析逻辑由项目自行实现，无需额外引入文档解析框架。

构建环境为 JDK 17、Android SDK 34、Gradle 8.9。

```bash
./gradlew assembleDebug

./gradlew assembleRelease \
  -PappVersionName="$(cat VERSION)" \
  -PappVersionCode="$(cat VERSION_CODE)" \
  -PupdateRepo=Leiou1939/BetterTimetable
```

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

## 反馈与贡献

欢迎通过 [Issues](https://github.com/Leiou1939/BetterTimetable/issues) 提交问题、功能建议与新的学校课表适配需求。反馈导入问题时，建议注明学校、文件格式、应用版本、预期结果和实际表现，并附上脱敏示例。

感谢每一位参与测试和提供课表版式反馈的同学。

## 许可证

本项目自有代码采用 [MIT + NO CLAUDE License（MITNC-1.0）](LICENSE)，允许符合许可证条件的使用、修改、再分发及商业使用，但排除 Anthropic 及许可证定义的相关主体和用途。第三方依赖仍遵循各自的许可证。具体授权条件以 [LICENSE](LICENSE) 原文为准。
