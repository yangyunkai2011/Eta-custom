package io.github.mangi.eta.ui.screens.prompts

import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.mangi.eta.ui.components.rememberDraftTextFieldState

/**
 * 兼容 Eta-por 页面使用的旧 TextField(value, onValueChange) 调用方式，
 * 底层转接到 0.9.5 的 state 版 TextField。
 */
@Composable
internal fun LegacyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
) {
    val state = rememberDraftTextFieldState(value, onValueChange)
    top.yukonga.miuix.kmp.basic.TextField(
        state = state,
        label = label.orEmpty(),
        lineLimits = if (singleLine) TextFieldLineLimits.SingleLine else TextFieldLineLimits.Default,
        modifier = modifier,
    )
}
