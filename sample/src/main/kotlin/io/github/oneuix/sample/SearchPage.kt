package io.github.oneuix.sample

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneuixSearchBar
import io.github.oneuix.compose.component.oneuixScrollbar
import io.github.oneuix.compose.theme.OneuixTheme
import io.github.oneuix.preference.*

/** 工具栏搜索模式：搜索各演示页（对应 miuix example 的 SearchBar 用法）。 */
@Composable
fun SearchPage(onBack: () -> Unit, open: (Demo) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = Demo.entries.filter { it.group.isNotEmpty() && (query.isBlank() || it.title.contains(query.trim(), ignoreCase = true)) }
    Column(Modifier.fillMaxSize().background(OneuixTheme.colors.background)) {
        OneuixSearchBar(query, { query = it }, onClose = onBack, hint = stringResource(R.string.search_demos))
        val state = rememberLazyListState()
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize().oneuixScrollbar(state),
            contentPadding = PaddingValues(
                start = OneuixTheme.dimensions.pagePadding,
                end = OneuixTheme.dimensions.pagePadding,
                top = 12.dp,
                bottom = 24.dp,
            ) + WindowInsets.navigationBars.asPaddingValues(),
        ) {
            if (results.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.no_results),
                        color = OneuixTheme.colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            } else {
                item {
                    PreferenceGroup(title = if (query.isBlank()) stringResource(R.string.all_demos) else pluralStringResource(R.plurals.n_results, results.size, results.size)) {
                        results.forEachIndexed { i, demo ->
                            if (i > 0) PreferenceDivider()
                            Preference(demo.title, summary = demo.group, onClick = { open(demo) })
                        }
                    }
                }
            }
        }
    }
}

private operator fun PaddingValues.plus(other: PaddingValues) = object : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: androidx.compose.ui.unit.LayoutDirection) =
        this@plus.calculateLeftPadding(layoutDirection) + other.calculateLeftPadding(layoutDirection)
    override fun calculateTopPadding() = this@plus.calculateTopPadding() + other.calculateTopPadding()
    override fun calculateRightPadding(layoutDirection: androidx.compose.ui.unit.LayoutDirection) =
        this@plus.calculateRightPadding(layoutDirection) + other.calculateRightPadding(layoutDirection)
    override fun calculateBottomPadding() = this@plus.calculateBottomPadding() + other.calculateBottomPadding()
}
