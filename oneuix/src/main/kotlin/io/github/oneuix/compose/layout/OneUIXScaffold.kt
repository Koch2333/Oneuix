package io.github.oneuix.compose.layout

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import io.github.oneuix.compose.theme.OneUIXTheme

/** Use a LazyColumn or verticalScroll in content so the large title can collapse. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneUIXScaffold(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = OneUIXTheme.colors.background,
        contentColor = OneUIXTheme.colors.onBackground,
        topBar = {
            LargeTopAppBar(
                title = { Text(title) },
                navigationIcon = navigationIcon,
                actions = actions,
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = OneUIXTheme.colors.background,
                    scrolledContainerColor = OneUIXTheme.colors.background,
                ),
            )
        },
        content = content,
    )
}
