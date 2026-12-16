package io.github.mangi.eta.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 提示词工作室的配色：与 HyperOS 4 / 原版 4.0 的配色体系对齐，
 * 主色取自 MiuixTheme，状态色沿用原版 Status 色板。
 */
internal object EtaPreferenceColors {
    val Blue: Color @Composable get() = MiuixTheme.colorScheme.primary
    val Green: Color @Composable get() = StatusSuccess
    val Orange: Color @Composable get() = StatusWarning
    val Yellow: Color @Composable get() = StatusWarning
}

@Composable
internal fun EtaPreferenceTheme(content: @Composable () -> Unit) = content()

/**
 * 与原版设置页一致的分组卡片：横向 12dp 外边距、底部 12dp 间距、Miuix 0.9.5 默认圆角。
 * 忽略调用方传入的旧版 padding 修饰符，避免 HyperOS 3 遗留的 16dp 边距混进来。
 */
@Composable
internal fun EtaPreferenceGroup(
    modifier: Modifier = Modifier,
    insideMargin: PaddingValues = PaddingValues(0.dp),
    colors: CardColors = CardDefaults.defaultColors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        colors = colors,
        content = content,
    )
}

@Composable
internal fun EtaPreferenceGroupTitle(text: String, modifier: Modifier = Modifier) {
    SmallTitle(text)
}

@Composable
internal fun EtaPreferenceIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = MiuixTheme.colorScheme.onBackground,
    enabled: Boolean = true,
) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = if (enabled) tint else MiuixTheme.colorScheme.disabledOnSurface,
    )
}

/** HyperOS 4 的 Miuix 偏好行自带分组留白，不再绘制旧版分隔线。 */
@Composable
internal fun EtaPreferenceDivider(hasLeading: Boolean = true, modifier: Modifier = Modifier) = Unit
