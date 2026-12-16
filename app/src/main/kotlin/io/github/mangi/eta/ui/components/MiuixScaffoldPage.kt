package io.github.mangi.eta.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.ScrollBehavior

/**
 * 移植自 Eta-por 的提示词工作室页面骨架，内部复用原版 4.0.2 的 OS4 玻璃 ScaffoldPage。
 */
@Composable
fun MiuixScaffoldPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    overlay: @Composable () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    compactTitle: Boolean = false,
    content: LazyListScope.() -> Unit,
) {
    ScaffoldPage(
        title = title,
        onBack = onBack,
        modifier = modifier,
        actions = actions,
        overlay = overlay,
        listState = listState,
        compactTitle = compactTitle,
        content = content,
    )
}

@Composable
fun MiuixScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (
        paddingValues: PaddingValues,
        scrollBehavior: ScrollBehavior,
        sidePadding: Dp,
    ) -> Unit,
) {
    PageScaffold(
        title = title,
        onBack = onBack,
        modifier = modifier,
        actions = actions,
    ) { paddingValues, scrollBehavior, sidePadding ->
        content(paddingValues, scrollBehavior, sidePadding)
    }
}
