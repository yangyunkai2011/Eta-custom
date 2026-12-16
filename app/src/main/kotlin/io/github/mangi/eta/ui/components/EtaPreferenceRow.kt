package io.github.mangi.eta.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.preference.ArrowPreference

/** HyperOS 4 风格的前往下一页行：直接使用 Miuix 0.9.5 ArrowPreference，不再显示旧版行首图标。 */
@Composable
internal fun EtaArrowPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = {},
    bottomAction: (@Composable () -> Unit)? = null,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    ArrowPreference(
        title = title,
        summary = summary,
        titleColor = titleColor,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        enabled = enabled,
        holdDownState = holdDownState,
    )
}

/** 通用信息/可点击行，使用 Miuix 0.9.5 BasicComponent 呈现。 */
@Composable
internal fun EtaPreference(
    title: String? = null,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    endActions: (@Composable RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    BasicComponent(
        title = title.orEmpty(),
        summary = summary,
        titleColor = titleColor,
        summaryColor = summaryColor,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        enabled = enabled,
        holdDownState = holdDownState,
    )
}
