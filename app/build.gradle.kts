import java.security.KeyStore
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// 版本号可由 CI 注入（GitHub Actions 每次构建自增），本地构建用默认值。
val appVersionCode = (project.findProperty("appVersionCode") as String?)?.toIntOrNull() ?: 4
val appVersionName = (project.findProperty("appVersionName") as String?) ?: "1.2.0"
// Keep local compatibility builds at API 26. The rotated release uses API 28+.
val appMinSdk = (project.findProperty("appMinSdk") as String?)?.toIntOrNull() ?: 26
// 仓库地址（owner/repo）：CI 里自动取 github.repository，本地可 -PupdateRepo=xxx 覆盖。
// App 内若为空，还可以在「设置 → 检查更新」里手动填写。
val updateRepo = (project.findProperty("updateRepo") as String?) ?: ""
// 问题反馈用的静默令牌（只有 Issues 读写权限）。CI 从 secret 注入，
// 本地构建用 -PfeedbackToken=xxx；为空时退回"浏览器预填"方式。
val feedbackToken = (project.findProperty("feedbackToken") as String?)
    ?: System.getenv("FEEDBACK_TOKEN") ?: ""

// Release signing values come only from local properties or the build environment.
fun signingValue(name: String): String? =
    ((project.findProperty(name) as? String) ?: System.getenv(name))?.takeIf { it.isNotBlank() }

val releaseStore = signingValue("TIMETABLE_STORE_FILE")
val releaseStorePassword = signingValue("TIMETABLE_STORE_PASSWORD")
val releaseKeyAlias = signingValue("TIMETABLE_KEY_ALIAS")
val releaseKeyPassword = signingValue("TIMETABLE_KEY_PASSWORD")
val releaseCertSha256 = signingValue("TIMETABLE_CERT_SHA256")?.replace(":", "")?.lowercase()
// Deliberate unsigned builds for offline signing; never used to publish directly.
val offlineUnsignedRelease = project.findProperty("offlineUnsignedRelease") == "true"
val releaseSigningConfigured = listOf(
    releaseStore, releaseStorePassword, releaseKeyAlias, releaseKeyPassword, releaseCertSha256
).all { it != null }

android {
    namespace = "com.liangyuchen.timetable"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.liangyuchen.timetable"
        minSdk = appMinSdk
        targetSdk = 34
        versionCode = appVersionCode
        versionName = appVersionName
        buildConfigField("String", "UPDATE_REPO", "\"$updateRepo\"")
        buildConfigField("String", "FEEDBACK_TOKEN", "\"$feedbackToken\"")

    }

    // Debug uses the local Android SDK debug key, never a shared repository key.
    signingConfigs {
        if (releaseSigningConfigured && !offlineUnsignedRelease) {
            create("release") {
                storeFile = file(requireNotNull(releaseStore))
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // Do not fall back to debug signing.
            signingConfig = signingConfigs.findByName("release")
        }
    }

    // 说明：minSdk 26 时 AGP 只做 v2 签名（Android 7.0+ 均支持 v2-only APK），
    // 这已足够安装；无需 v1(JAR) 签名。

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        // Must match Kotlin 1.9.24.
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        // Keep the downloadable APK lightweight, matching previous releases.
        dex.useLegacyPackaging = true
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
    }
}

// Fail closed for release builds, including direct packaging tasks.
val verifyReleaseSigning = tasks.register("verifyReleaseSigning") {
    doLast {
        if (offlineUnsignedRelease) {
            check(!releaseSigningConfigured) { "Offline unsigned mode must not receive signing credentials." }
            return@doLast
        }
        check(releaseSigningConfigured) {
            "Release signing is not configured. Supply the private release keystore, credentials and expected certificate SHA-256."
        }
        val expected = requireNotNull(releaseCertSha256)
        check(expected.matches(Regex("[0-9a-f]{64}"))) { "Invalid release certificate SHA-256." }
        val store = file(requireNotNull(releaseStore))
        check(store.isFile) { "Release keystore is missing." }
        val keys = KeyStore.getInstance(store, requireNotNull(releaseStorePassword).toCharArray())
        val alias = requireNotNull(releaseKeyAlias)
        check(keys.isKeyEntry(alias)) { "Release key entry is missing." }
        val cert = requireNotNull(keys.getCertificate(alias)) { "Release certificate is missing." }
        val actual = MessageDigest.getInstance("SHA-256")
            .digest(cert.encoded).joinToString("") { "%02x".format(it.toInt() and 0xff) }
        check(actual != "006324a8f51620ce538ad1adec0a12f6da1f99e54a736e71d321a4ad8e6cc770") {
            "The previously exposed signing certificate is prohibited for new releases."
        }
        check(actual == expected) { "Release signing certificate does not match the configured SHA-256." }
    }
}
tasks.matching {
    it.name in setOf("preReleaseBuild", "packageRelease", "bundleRelease", "assembleRelease")
}.configureEach {
    dependsOn(verifyReleaseSigning)
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")

    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    debugImplementation("androidx.compose.ui:ui-tooling")
}

