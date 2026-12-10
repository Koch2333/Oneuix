package io.github.oneuix.preference

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.component.OneuixDialog
import io.github.oneuix.compose.component.OneuixDialogButton
import io.github.oneuix.compose.component.oneuixScrollbar
import io.github.oneuix.compose.layout.OneuixScaffold
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 开源许可页的一条依赖。
 *
 * [licenseText] 为点开后对话框里显示的全文或声明；为 null 时只显示许可名称。
 * [website] 非空时对话框多一个"访问网站"按钮。
 */
public data class OpenSourceLibrary(
    val name: String,
    val license: String,
    val author: String? = null,
    val website: String? = null,
    val licenseText: String? = null,
) {
    public companion object {
        /** Apache License 2.0 的标准声明（NOTICE 头部），省得每个依赖都贴一遍。 */
        public fun apache2(name: String, author: String? = null, website: String? = null, year: String? = null): OpenSourceLibrary {
            val holder = listOfNotNull(year, author).joinToString(" ")
            val copyright = if (holder.isNotEmpty()) "Copyright $holder\n\n" else ""
            return OpenSourceLibrary(
                name = name,
                license = "Apache License 2.0",
                author = author,
                website = website,
                licenseText = copyright + APACHE2_NOTICE,
            )
        }

        /** MIT 许可全文（版权行由 [author] / [year] 生成）。 */
        public fun mit(name: String, author: String, website: String? = null, year: String? = null): OpenSourceLibrary =
            OpenSourceLibrary(
                name = name,
                license = "MIT License",
                author = author,
                website = website,
                licenseText = "Copyright (c) ${listOfNotNull(year, author).joinToString(" ")}\n\n" + MIT_TEXT,
            )
    }
}

/**
 * "开源许可"页：默认收起的小标题顶栏，一个圆角分组列出全部依赖（名称 + 作者 · 许可），
 * 点按弹出对话框显示许可文本，可跳转项目网站。通常从 [io.github.oneuix.compose.layout.OneuixAboutPage]
 * 底部的"开源许可"按钮进入。
 */
@Composable
public fun OpenSourceLicensesPage(
    libraries: List<OpenSourceLibrary>,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.oneuix_open_source_licenses),
    navigationIcon: (@Composable () -> Unit)? = null,
    footer: String? = null,
    confirmText: String = stringResource(R.string.oneuix_ok),
    websiteText: String = stringResource(R.string.oneuix_visit_website),
) {
    var opened by rememberSaveable { mutableStateOf(-1) }
    OneuixScaffold(
        title = title,
        modifier = modifier,
        navigationIcon = navigationIcon,
        collapsedByDefault = true,
    ) { insets ->
        val state = rememberLazyListState()
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize().padding(insets).oneuixScrollbar(state),
            contentPadding = PaddingValues(
                start = OneuixTheme.dimensions.pagePadding,
                end = OneuixTheme.dimensions.pagePadding,
                bottom = 24.dp,
            ),
        ) {
            item(key = "libraries") {
                PreferenceGroup {
                    libraries.forEachIndexed { index, library ->
                        if (index > 0) PreferenceDivider()
                        Preference(
                            title = library.name,
                            summary = listOfNotNull(library.author, library.license).joinToString(" · "),
                            onClick = { opened = index },
                        )
                    }
                }
            }
            if (footer != null) {
                item(key = "footer") { FooterPreference(text = footer) }
            }
        }
    }

    val library = libraries.getOrNull(opened) ?: return
    val uriHandler = LocalUriHandler.current
    OneuixDialog(
        onDismissRequest = { opened = -1 },
        title = library.name,
        buttons = buildList {
            val website = library.website
            if (website != null) add(OneuixDialogButton(websiteText) { runCatching { uriHandler.openUri(website) } })
            add(OneuixDialogButton(confirmText) {})
        },
    ) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        ) {
            Text(
                library.license,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = OneuixTheme.colors.onSurface,
            )
            val text = library.licenseText
            if (text != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = OneuixTheme.extras.dialogBody,
                )
            }
        }
    }
}

private const val APACHE2_NOTICE: String =
    "Licensed under the Apache License, Version 2.0 (the \"License\"); " +
        "you may not use this file except in compliance with the License. " +
        "You may obtain a copy of the License at\n\n" +
        "    http://www.apache.org/licenses/LICENSE-2.0\n\n" +
        "Unless required by applicable law or agreed to in writing, software " +
        "distributed under the License is distributed on an \"AS IS\" BASIS, " +
        "WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. " +
        "See the License for the specific language governing permissions and " +
        "limitations under the License."

private const val MIT_TEXT: String =
    "Permission is hereby granted, free of charge, to any person obtaining a copy " +
        "of this software and associated documentation files (the \"Software\"), to deal " +
        "in the Software without restriction, including without limitation the rights " +
        "to use, copy, modify, merge, publish, distribute, sublicense, and/or sell " +
        "copies of the Software, and to permit persons to whom the Software is " +
        "furnished to do so, subject to the following conditions:\n\n" +
        "The above copyright notice and this permission notice shall be included in all " +
        "copies or substantial portions of the Software.\n\n" +
        "THE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR " +
        "IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, " +
        "FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE " +
        "AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER " +
        "LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, " +
        "OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE " +
        "SOFTWARE."
