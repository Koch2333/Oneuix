package io.github.oneuix.sample

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import io.github.oneuix.compose.component.OneuixIconButton
import io.github.oneuix.compose.layout.OneuixAboutLink
import io.github.oneuix.compose.layout.OneuixAboutPage
import io.github.oneuix.compose.layout.OneuixUpdateState
import io.github.oneuix.preference.OpenSourceLibrary
import io.github.oneuix.preference.OpenSourceLicensesPage
import kotlinx.coroutines.delay

private const val REPO = "https://github.com/Koch2333/Oneuix"

/** 示例的更新流程：检查中 → 有新版本 → 点"更新"后再检查 → 已是最新。 */
private enum class SampleUpdate { Checking, Available, Updating, Latest }

@Composable
fun AboutPage(onBack: () -> Unit, onLicenses: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val info = remember { context.packageManager.getPackageInfo(context.packageName, 0) }
    val icon = remember { context.packageManager.getApplicationIcon(context.packageName).toBitmap().asImageBitmap() }

    var step by rememberSaveable { mutableStateOf(SampleUpdate.Checking) }
    LaunchedEffect(step) {
        when (step) {
            SampleUpdate.Checking -> { delay(1200); step = SampleUpdate.Available }
            SampleUpdate.Updating -> { delay(1500); step = SampleUpdate.Latest }
            else -> Unit
        }
    }
    val state = when (step) {
        SampleUpdate.Checking, SampleUpdate.Updating -> OneuixUpdateState.Checking
        SampleUpdate.Available -> OneuixUpdateState.Available("有新版本可用。", "更新") { step = SampleUpdate.Updating }
        SampleUpdate.Latest -> OneuixUpdateState.Latest("已安装最新版本。")
    }

    OneuixAboutPage(
        appName = "Oneuix 示例",
        version = "版本 ${info.versionName}",
        navigationIcon = { BackButton(onBack) },
        actions = {
            // 与 Samsung 应用一致：ⓘ 跳到系统的"应用信息"
            OneuixIconButton(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }) { Glyph(GlyphKind.Info) }
        },
        icon = { Image(icon, contentDescription = null, modifier = Modifier.size(72.dp)) },
        updateState = state,
        links = {
            OneuixAboutLink("开源许可", onClick = onLicenses)
            OneuixAboutLink("GitHub", onClick = { uriHandler.openUri(REPO) })
        },
    )
}

@Composable
fun LicensesPage(onBack: () -> Unit) {
    OpenSourceLicensesPage(
        libraries = remember {
            listOf(
                OpenSourceLibrary.apache2("Oneuix", author = "Koch2333", website = REPO, year = "2026"),
                OpenSourceLibrary.apache2("miuix", author = "compose-miuix-ui", website = "https://github.com/compose-miuix-ui/miuix"),
                OpenSourceLibrary.apache2("Jetpack Compose", author = "The Android Open Source Project", website = "https://developer.android.com/jetpack/compose"),
                OpenSourceLibrary.apache2("AndroidX Activity", author = "The Android Open Source Project", website = "https://developer.android.com/jetpack/androidx/releases/activity"),
                OpenSourceLibrary.apache2("Kotlin", author = "JetBrains s.r.o.", website = "https://kotlinlang.org"),
                OpenSourceLibrary.apache2("kotlinx.coroutines", author = "JetBrains s.r.o.", website = "https://github.com/Kotlin/kotlinx.coroutines"),
            )
        },
        navigationIcon = { BackButton(onBack) },
        footer = "点按条目查看许可声明。",
    )
}
