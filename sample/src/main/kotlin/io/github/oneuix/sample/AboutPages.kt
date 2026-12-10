package io.github.oneuix.sample

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import io.github.oneuix.compose.component.OneuixIconButton
import io.github.oneuix.compose.layout.OneuixAboutLink
import io.github.oneuix.compose.layout.OneuixAboutPage
import io.github.oneuix.compose.layout.OneuixUpdateState
import io.github.oneuix.preference.OpenSourceLibrary
import io.github.oneuix.preference.OpenSourceLicensesPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

private const val REPO = "https://github.com/Koch2333/Oneuix"
private const val LATEST_RELEASE_API = "https://api.github.com/repos/Koch2333/Oneuix/releases/latest"

/** GitHub Releases 上的最新版本。 */
private data class Release(val version: String, val url: String)

private sealed interface UpdateCheck {
    data object Checking : UpdateCheck
    /** [release] 为 null 表示仓库还没有发布任何 Release。 */
    data class Done(val release: Release?) : UpdateCheck
    data object Failed : UpdateCheck
}

@Composable
fun AboutPage(onBack: () -> Unit, onLicenses: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val installed = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    val icon = remember { context.packageManager.getApplicationIcon(context.packageName).toBitmap().asImageBitmap() }

    // 每次进入页面（或点"重试"）查询一次 GitHub Releases 的最新版本
    var attempt by remember { mutableIntStateOf(0) }
    var check by remember { mutableStateOf<UpdateCheck>(UpdateCheck.Checking) }
    LaunchedEffect(attempt) {
        check = UpdateCheck.Checking
        check = try {
            UpdateCheck.Done(fetchLatestRelease())
        } catch (e: IOException) {
            UpdateCheck.Failed
        } catch (e: JSONException) {
            UpdateCheck.Failed
        }
    }

    val latestText = stringResource(R.string.update_latest)
    val updateText = stringResource(R.string.update)
    val failedText = stringResource(R.string.update_failed)
    val retryText = stringResource(R.string.retry)
    val availableFormat = stringResource(R.string.update_available_fmt)
    val state = when (val c = check) {
        UpdateCheck.Checking -> OneuixUpdateState.Checking
        UpdateCheck.Failed -> OneuixUpdateState.Failed(failedText, retryText) { attempt++ }
        is UpdateCheck.Done -> {
            val release = c.release
            if (release != null && isNewer(release.version, installed)) {
                OneuixUpdateState.Available(availableFormat.format(release.version), updateText) { uriHandler.openUri(release.url) }
            } else {
                OneuixUpdateState.Latest(latestText)
            }
        }
    }

    val appInfo = stringResource(R.string.app_info)
    OneuixAboutPage(
        appName = stringResource(R.string.about_app_name),
        version = stringResource(R.string.version_fmt, installed),
        navigationIcon = { BackButton(onBack) },
        actions = {
            // 与 Samsung 应用一致：ⓘ 跳到系统的"应用信息"
            OneuixIconButton(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                },
                modifier = Modifier.semantics { contentDescription = appInfo },
            ) { Glyph(GlyphKind.Info) }
        },
        icon = { Image(icon, contentDescription = null, modifier = Modifier.size(72.dp)) },
        updateState = state,
        links = {
            OneuixAboutLink(stringResource(R.string.open_source_licenses), onClick = onLicenses)
            OneuixAboutLink("GitHub", onClick = { uriHandler.openUri(REPO) })
        },
    )
}

/** 查询 GitHub Releases 的最新正式版；仓库还没有 Release 时 API 返回 404，记为 null。 */
private suspend fun fetchLatestRelease(): Release? = withContext(Dispatchers.IO) {
    val connection = URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        when (connection.responseCode) {
            HttpURLConnection.HTTP_OK -> {
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                Release(json.getString("tag_name").removePrefix("v"), json.getString("html_url"))
            }
            HttpURLConnection.HTTP_NOT_FOUND -> null
            else -> throw IOException("HTTP ${connection.responseCode}")
        }
    } finally {
        connection.disconnect()
    }
}

/** 按数字段比较版本号（"0.2.0" > "0.1.10"），忽略 "-beta" 之类的后缀。 */
private fun isNewer(remote: String, installed: String): Boolean {
    fun parts(v: String) = v.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
    val a = parts(remote)
    val b = parts(installed)
    for (i in 0 until maxOf(a.size, b.size)) {
        val x = a.getOrElse(i) { 0 }
        val y = b.getOrElse(i) { 0 }
        if (x != y) return x > y
    }
    return false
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
        footer = stringResource(R.string.licenses_footer),
    )
}
