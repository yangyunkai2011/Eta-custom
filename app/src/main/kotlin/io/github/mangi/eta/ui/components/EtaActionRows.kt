package io.github.mangi.eta.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.mangi.eta.R
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ExpandList
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 行尾动作的语气：主操作 / 破坏性操作。 */
enum class EtaActionTone { Primary, Danger }

@Composable
internal fun EtaActionPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    actionLabel: String? = null,
    endIcon: ImageVector? = null,
    tone: EtaActionTone = EtaActionTone.Primary,
    startAction: (@Composable () -> Unit)? = null,
    endActions: (@Composable RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val accent = when (tone) {
        EtaActionTone.Primary -> MiuixTheme.colorScheme.primary
        EtaActionTone.Danger -> MiuixTheme.colorScheme.error
    }
    val titleColors = if (tone == EtaActionTone.Danger) {
        BasicComponentDefaults.titleColor(color = MiuixTheme.colorScheme.error)
    } else {
        BasicComponentDefaults.titleColor()
    }
    val customEnds = endActions
    val endActionContent: (@Composable RowScope.() -> Unit)? =
        if (customEnds != null || actionLabel != null) {
            {
                if (customEnds != null) customEnds()
                if (actionLabel != null) {
                    if (customEnds != null) Spacer(Modifier.width(8.dp))
                    Text(
                        text = actionLabel,
                        style = MiuixTheme.textStyles.body2,
                        fontWeight = FontWeight.Medium,
                        color = accent,
                    )
                }
            }
        } else {
            null
        }
    BasicComponent(
        title = title,
        summary = summary,
        titleColor = titleColors,
        endActions = endActionContent,
        bottomAction = bottomAction,
        enabled = enabled,
        holdDownState = holdDownState,
        onClick = onClick,
    )
}

@Composable
internal fun EtaExpandPreference(
    title: String,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "expand-chevron")
    BasicComponent(
        title = title,
        summary = summary,
        bottomAction = bottomAction,
        enabled = enabled,
        onClick = onClick,
        endActions = {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.ExpandList),
                contentDescription = stringResource(
                    if (expanded) R.string.eta_row_collapse else R.string.eta_row_expand,
                ),
                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                modifier = Modifier.rotate(rotation),
            )
        },
    )
}

@Composable
internal fun EtaSelectPreference(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    BasicComponent(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = onClick,
        endActions = if (selected) {
            {
                Text(
                    text = stringResource(R.string.prompt_studio_mode_selected),
                    style = MiuixTheme.textStyles.footnote2,
                    color = MiuixTheme.colorScheme.primary,
                )
            }
        } else {
            null
        },
    )
}
