package io.github.mangi.eta.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.preference.SwitchPreference

/** HyperOS 4 风格的开关行，直接转接 Miuix 0.9.5 SwitchPreference。 */
@Composable
internal fun EtaSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryMaxLines: Int = Int.MAX_VALUE,
    startAction: (@Composable () -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    SwitchPreference(
        title = title,
        summary = summary,
        checked = checked,
        onCheckedChange = onCheckedChange,
        bottomAction = bottomAction,
        enabled = enabled,
    )
}
