# 课程表 · BetterTimetable

把教务系统导出的课表文件，变成一个**离线可用、能写进手机日历**的原生安卓课表 App。

Kotlin + Jetpack Compose 手写实现，**零第三方解析库**：PDF、Excel（BIFF8）、Word（.docx）三种格式都是自己读的，所以 APK 只有 10 MB 左右。

- 当前版本：**1.6**
- 下载：[Releases](https://github.com/Leiou1939/BetterTimetable/releases/latest)
- 最低系统：Android 8.0（API 26），targetSdk 34

---

## 一、能做什么

### 课表本身

- **周视图**：左列节次与上下课时间，右侧周一到周日 7 列网格。
  - 列宽按屏幕宽度自适应（时间列 26–40dp，其余均分），320–430dp 的手机都能**一屏看全一周**；
  - 行高按可用高度均分，**整张表正好铺满一屏**，不上下滚动；
  - 表头显示日期、以及当天有几门课。
- **日视图**：点表头或顶栏图标切换，按节次列出当天课程。
- **左右滑动翻周**（也可用顶栏 `‹ 第 N 周 ›`），点周次文字回到本周。
- **「现在」红线**只画在今天那一列；上课时线在行内推进，课间停在两节课的接缝上。
- **单双周**正确展开：「7-15周(单)」只在第 7、9、11、13、15 周出现。

### 顶部提示条

周视图上方固定一条提示：

| 状态 | 显示 |
| --- | --- |
| 今天还有课 | `下一节  高等数学Ⅰ @综A227   12 分钟后` |
| 正在上课 | `正在上  高等数学Ⅰ @综A227   32 分钟后下课` |
| 今天没课了 | `明天  08:00` / `周三  10:05` |

- 显示的是**最近的一节课**，和当前翻到第几周无关，翻页时内容不动；
- 每 30 秒自动刷新；
- 没课时也常驻（不跳动布局）。

### 和手机日历联动

- 一键把整学期每节课写进系统日历，并挂上**提前 0–60 分钟**的提醒；
- 到点由系统日历弹通知、锁屏显示，**App 不需要常驻后台**；
- 可以设成「导入课表后自动同步」；
- 也可以清空本 App 写入的全部日程（不会动你自己建的日程）。

### 同学

一个轻量的「谁在上课、谁有空」：

- 添加：填昵称 → 选学校 → 选对方的课表文件，解析后存本地；
- 列表里每个人显示**头像色 + 名字 + 学校 + 状态**：
  - `上课中`：课程名 + 还有多久下课
  - `空闲`
- **长按任意一行**可以编辑：名字、头像色、学校、换一份课表；同学的还能**删除**；
- 数据只存在本机（SharedPreferences），不联网、不上传。

### 设置

顶部分成四类，用图标切换，切换时窗口高度平滑过渡：

| 分类 | 内容 |
| --- | --- |
| 课表 | 开学第一周、学期总周数、导入课表、回到本周 |
| 作息 | 每节课的上下课时间（点时间选，不用手输） |
| 日历 | 提前提醒、自动同步开关、同步到系统日历、清空日程 |
| 关于 | 检查更新、GitHub 仓库、反馈问题 |

### 更新与反馈

- **启动自动检查更新**：弹窗显示版本号与更新内容，可「立即更新」或「下次再说」；
- **后台下载**：前台服务 + 通知栏进度，可退出 App，下完点通知直接安装；
- **差量更新**：只下载变化的字节（整包 9.9 MB → 补丁约 2.5 MB），本地还原后再安装；对不上自动整包下载；
- **问题反馈**：填完自动校验（空白、太短、纯符号、重复内容）并限流，通过后直接建 GitHub Issue。

---

## 二、支持的学校

导入时先选学校，再选文件；每所学校有各自的读表方案。

| 学校 | 文件格式 | 读表方式 |
| --- | --- | --- |
| 沈阳师范大学 | 教务 PDF | 手写 PDF 解析：按字体编码解码文字、按行距切块、续表自动合并 |
| 沈阳航空航天大学 | 教务 PDF | 版式与沈师大一致，共用同一套解析 |
| 大连工业大学 | 教务 .docx | 读 Word 表格：处理纵向合并（一门课连上两节）与一格多课，作息时间直接取自表内 |
| 辽宁石油化工大学 | 教务 .xls | 自带 BIFF8 读取器（OLE2 + 共享字符串 + 合并单元格），一格多课会拆开 |
| 沈阳工程学院 | 教务 .xls | 同上；每行的「第 X 大节 08:20-10:00」会同步成作息时间；大节展开成两个小节 |

> 没有你的学校？设置 → 关于 → 反馈问题，把学校名和一份课表文件发过来就能加。

---

## 三、安装

从 [Releases](https://github.com/Leiou1939/BetterTimetable/releases/latest) 下载 `timetable-x.y.apk` 安装即可。

- 首次打开是**空课表**，点「导入课表」选学校、选文件；
- 平时完全离线，只有「检查更新」和「反馈问题」会访问 GitHub；
- 仓库与 APK 内**不含任何个人课表数据**。

---

## 四、自己构建

环境：**JDK 17 + Android SDK 34 + Gradle 8.9**（`gradlew` 已带 wrapper）。

```bash
# 调试包
./gradlew assembleDebug

# 正式包（版本号通过参数注入）
./gradlew assembleRelease \
  -PappVersionCode=16000 \
  -PappVersionName=1.6 \
  -PupdateRepo=Leiou1939/BetterTimetable
```

产物在 `app/build/outputs/apk/release/app-release.apk`。

签名用工程内的 `keystore/debug.keystore`（仅用于自用分发，见 `app/build.gradle.kts`）。

版本号约定：

- 仓库根目录的 `VERSION` 文件写 `1.6`；
- `versionCode` 由 CI 计算，也可用 `VERSION_CODE` 文件覆盖（保证能覆盖安装手机上更高的版本号）；
- 发布 tag 为 `v1.6`。

---

## 五、发版流程（GitHub Actions）

`.github/workflows/release.yml`：

1. 读 `VERSION`（自动去 BOM）算出 `versionCode`；
2. `assembleRelease` 编译；
3. 生成**差量补丁**（下载上一个 Release 的 APK 做基准，用 `tools/make_patch.py`）；
4. 写 `update.json`（新旧 APK 的 sha256、补丁大小）；
5. 创建 tag `vX.Y` 并上传三个附件：`timetable-X.Y.apk`、`patch-X.Y.ttpatch`、`update.json`。

App 端 `UpdateChecker` 先读 `update.json` 判断本机包能不能打补丁，不能就整包下载。

补丁格式（`tools/make_patch.py` 生成、`BsPatch.kt` 应用）：

```
magic "TTPATCH1" | fromSha256(32) | toSha256(32) | toSize(u64) | ops
COPY offset(u64) length(u32) | ADD length(u32) bytes
```

---

## 六、项目结构

```
app/src/main/java/com/liangyuchen/timetable/
├── MainActivity.kt              入口
├── TimetableApp.kt              Application
├── AppViewModel.kt              课表状态、导入、设置
├── data/                        ScheduleData / 仓库 / 好友存储 / 日历同步 / 周次计算
├── pdf/                         手写 PDF 解析（对象表、Flate、CID 字体解码）
├── xls/                         手写 BIFF8 读取器（OLE2 + 共享字符串）
├── school/                      按学校分派：PDF / Excel / Word 的统一入口
│   ├── School.kt                学校清单与路由
│   ├── SieImport.kt             .xls 课表
│   └── DocxTimetable.kt         .docx 表格
├── ui/                          Compose 界面
│   ├── TimetableScreen.kt       主界面、设置弹窗
│   ├── WeekGrid.kt              周视图网格
│   ├── NextClass.kt             顶部「下一节」提示条
│   ├── FriendsUi.kt             同学列表 / 添加 / 编辑
│   ├── ImportUi.kt              导入预览
│   └── theme/                   配色、字体、按压反馈
└── update/                      检查更新、差量补丁、后台下载、反馈
```

`tools/` 里有三个与发版相关的脚本：`make_patch.py`、`make_update_json.py`、`publish-github.ps1`。

---

## 七、隐私

- 课表、同学资料、设置项**全部只存在本机**；
- 除「检查更新」和「问题反馈」外，不做任何网络请求；
- 反馈内容是用户自己填写的文字 + 版本/机型，只有点提交时才发到 GitHub Issues；
- 本仓库不包含任何真实课表、学号或姓名。

---

## 八、已知限制

- 截图型 PDF（课表是图片）无法解析 —— 需要能选中文字的 PDF；
- 各校教务系统导出的格式经常改版，导入失败时请把文件发到 Issues；
- 同学的「谁在上课」是按各自的课表算的，需要先导入对方的课表文件。
