plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// 示例版本号跟随库的 VERSION_NAME，与 GitHub Release 的 v* 标签一致（关于页据此检查更新）
val versionNameProp = providers.gradleProperty("VERSION_NAME").get()
val versionCodeFromName = versionNameProp.substringBefore('-').split('.')
    .map { it.toIntOrNull() ?: 0 }
    .let { (it.getOrElse(0) { 0 } * 10000) + (it.getOrElse(1) { 0 } * 100) + it.getOrElse(2) { 0 } }

// 发布签名：CI 里通过环境变量提供（见 .github/workflows/release.yml）；没有配置时退回 debug 签名
val releaseKeystore = providers.environmentVariable("SAMPLE_KEYSTORE_PATH").orNull

android {
    namespace = "io.github.oneuix.sample"
    compileSdk = 35
    defaultConfig {
        applicationId = "io.github.oneuix.sample"
        minSdk = 23
        targetSdk = 35
        versionCode = versionCodeFromName
        versionName = versionNameProp
    }
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = providers.environmentVariable("SAMPLE_KEYSTORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("SAMPLE_KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("SAMPLE_KEY_PASSWORD").orNull
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation(project(":oneuix-preference"))
    implementation(libs.activity.compose)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
}
