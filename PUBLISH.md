# 星启课表发布指南

GitHub Actions 仅构建未签名 APK；正式签名私钥、密码始终留在离线受控设备。官网同步正式 GitHub Release；App 仅访问官网 `https://bettertimetable.top/release.json`，不主动弹更新，不回退 GitHub。

1. 更新 VERSION、VERSION_CODE 和 .github/release-notes/<版本>.md，推送默认分支。
2. 在 Actions 检查 Build unsigned release 成功，下载 timetable-unsigned artifact，核对提交 SHA、版本及包名。不要向用户分发 unsigned APK。
3. 在受控设备使用 Android SDK apksigner 对 APK 应用正式私钥及原有签名轮换链（API 28+），签名后验证证书及轮换权限。正式证书 SHA-256：`142b2785c8c1bc9099521436e106109868a4df642c79fd3154c464bfda923c5d`。
4. 在 Android 9–12L 和 13+ 测试覆盖安装、课表数据、提醒及手动检查更新。确保官网独立配置正式证书指纹。未通过验收不得分发。
5. 使用 tools/make_update_json.py 生成 update.json，创建正式 Release，上传 timetable-<版本>.apk 和 update.json。官网提供完整 APK。确认下载文件和官网清单的哈希、版本与签名一致。

禁止旧调试签名、禁止将私钥、密码上传仓库或服务器；不得覆盖已正式发布的版本附件。密钥及密码分别离线备份。轮换链仅为旧证书保留 installed-data 权限，禁用 rollback、shared UID、signature permission 和 auth 权限。Android 8 不支持本次签名轮换覆盖安装，Android 9+ 需实际验证。公开 APK 使用浏览器预填反馈方式，不内置 GitHub 写入令牌。

本机正式签名构建仍需 TIMETABLE_STORE_FILE、TIMETABLE_STORE_PASSWORD、TIMETABLE_KEY_ALIAS、TIMETABLE_KEY_PASSWORD、TIMETABLE_CERT_SHA256，缺失即失败。显式 -PofflineUnsignedRelease=true 只生成待离线签名产物，不允许发布。CI 权限仅 contents:read，第三方 Actions 固定提交 SHA。
