package io.github.mangi.eta.ui.components.pane

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import io.github.mangi.eta.R
import io.github.mangi.eta.ui.layout.rememberFloatingBottomBarInsets
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.MoveFile
import top.yukonga.miuix.kmp.icon.symbol.NewMessage
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.SearchBoxClear
import top.yukonga.miuix.kmp.icon.symbol.DigitalStatistics
import top.yukonga.miuix.kmp.icon.symbol.Face
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.mangi.eta.ui.components.BottomBarBackdrop
import io.github.mangi.eta.ui.components.TopBarBackdrop
import io.github.mangi.eta.ui.components.color
import io.github.mangi.eta.ui.components.label
import io.github.mangi.eta.ui.components.progressiveTopBarBackdrop
import androidx.compose.runtime.getValue
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import androidx.compose.runtime.setValue

internal object ConversationPanelMetrics {
    val PaneHorizontalPadding = 12.dp
    val TopBarHeight = 56.dp
    val BottomDockHeight = 44.dp
    val BottomDockVerticalPadding = 10.dp
    val BottomDockGap = 8.dp
    val DockButtonSize = 44.dp
    val DockIconSize = 20.dp
    val NewChatIconSize = 19.dp

    val ShortcutRowHeight = 48.dp
    val ShortcutCardCornerRadius = 16.dp
    // MiuixIcons.Symbol 视口四周带安全边距，22.dp 渲染对应约 17.dp 光学主体，匹配 15.5.sp 标题。
    val ShortcutIconSize = 22.dp
    val ShortcutIconGap = 13.dp

    val FirstSectionTopPadding = 18.dp
    val SectionTopPadding = 20.dp
    val SectionBottomPadding = 6.dp
    val RowMinHeight = 46.dp
    val RowGap = 2.dp
    val RowCornerRadius = 14.dp
    val RowHorizontalPadding = 12.dp
    val RowVerticalPadding = 10.dp
    val CharacterAvatarSize = 24.dp
    val CharacterAvatarGap = 10.dp
    val ActiveDotSize = 6.dp
    val ActiveDotGap = 8.dp
    val ActionIconSize = 20.dp
    val EmptyVerticalPadding = 36.dp
}

/**
 * 侧栏与外层推移容器共用的画布底色，直接取当前主题的 `surfaceVariant`，
 * 在首页 [io.github.mangi.eta.ui.app.HomeChatTheme] 中与聊天主舞台 `surface` 及卡片 `surfaceContainer` 拉开层级。
 */
@Composable
internal fun conversationPaneContainerColor(): Color = MiuixTheme.colorScheme.surfaceVariant

/**
 * 侧栏内分组卡片与浅色选中态共用的抬升块底色：
 * 浅色下取 `background`（纯白 / Monet tone 98）浮在柔和浅灰侧栏上，还原 Miuix 灰底白卡观感；
 * 深色下取 `surfaceContainer`（`#242424` / Monet tone 15），与深灰侧栏拉开清晰层次。
 */
@Composable
internal fun conversationPaneCardColor(): Color {
    val colors = MiuixTheme.colorScheme
    return if (colors.surface.luminance() < 0.5f) {
        colors.surfaceContainer
    } else {
        colors.background
    }
}

@Composable
internal fun conversationPaneEdgeBorderColor(): Color {
    val colors = MiuixTheme.colorScheme
    val isDark = colors.surface.luminance() < 0.5f
    return colors.dividerLine.copy(alpha = if (isDark) 0.62f else 0.42f)
}

@Composable
internal fun rememberGlassShadowOutsets(shadow: top.yukonga.miuix.kmp.material.GlassShadow = GlassShadows.Regular): LayerOutsets =
    remember(shadow) {
        val reach = (shadow.radius / GlassDefaults.SourceDensity).dp
        val offsetX = (shadow.offsetX / GlassDefaults.SourceDensity).dp
        val offsetY = (shadow.offsetY / GlassDefaults.SourceDensity).dp
        LayerOutsets(
            left = (reach - offsetX).coerceAtLeast(0.dp),
            top = (reach - offsetY).coerceAtLeast(0.dp),
            right = (reach + offsetX).coerceAtLeast(0.dp),
            bottom = (reach + offsetY).coerceAtLeast(0.dp),
        )
    }

@Composable
internal fun ConversationPaneTopBar(
    containerColor: Color,
    backdrop: LayerBackdrop?,
    onNewConversation: () -> Unit,
    modifier: Modifier = Modifier,
    backdropAlpha: (() -> Float)? = null,
    selectionMode: Boolean = false,
    keepBothBarsMounted: Boolean = selectionMode,
    selectionProgress: () -> Float = { if (selectionMode) 1f else 0f },
    selectedCount: Int = 0,
    allSelected: Boolean = false,
    onCancelSelection: () -> Unit = {},
    onToggleSelectAll: () -> Unit = {},
) {
    val fallbackBandBrush = remember(containerColor) {
        Brush.verticalGradient(
            0.0f to containerColor,
            0.8f to containerColor.copy(alpha = 0.94f),
            1.0f to Color.Transparent,
        )
    }
    val shadowOutsets = rememberGlassShadowOutsets()

    TopBarBackdrop(
        progressiveBackdrop = progressiveTopBarBackdrop(backdrop),
        backgroundColor = containerColor,
        fallbackBrush = fallbackBandBrush,
        backdropAlpha = backdropAlpha,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // 吸收顶栏空白区域的点击，避免穿透误触背后滚动上来的对话项，同时放行侧滑手势。
                .pointerInput(Unit) { detectTapGestures { } }
                // 会话侧栏恒居物理左侧，水平方向仅避让左侧缺口与系统栏，避免横屏右侧三键导航在分栏边界制造空白。
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Left),
                )
                .padding(horizontal = ConversationPanelMetrics.PaneHorizontalPadding + 4.dp)
                .height(ConversationPanelMetrics.TopBarHeight),
            contentAlignment = Alignment.Center,
        ) {
            if (!selectionMode || keepBothBarsMounted) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (selectionMode) Modifier.clearAndSetSemantics {} else Modifier)
                        .graphicsLayer {
                            val p = selectionProgress()
                            val a = (1f - p * 2f).fastCoerceIn(0f, 1f)
                            alpha = a
                            val scale = 0.96f + 0.04f * a
                            scaleX = scale
                            scaleY = scale
                            outsets = shadowOutsets
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PaneBrandHeader(modifier = Modifier.weight(1f))
                    PaneNewChatButton(
                        backdrop = backdrop,
                        onClick = { if (!selectionMode) onNewConversation() },
                    )
                }
            }
            if (selectionMode || keepBothBarsMounted) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (!selectionMode) Modifier.clearAndSetSemantics {} else Modifier)
                        .graphicsLayer {
                            val p = selectionProgress()
                            val a = ((p - 0.3f) / 0.7f).fastCoerceIn(0f, 1f)
                            alpha = a
                            val scale = 0.96f + 0.04f * a
                            scaleX = scale
                            scaleY = scale
                            outsets = shadowOutsets
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PaneSelectionTopBarContent(
                        selectedCount = selectedCount,
                        allSelected = allSelected,
                        backdrop = backdrop,
                        onCancel = { if (selectionMode) onCancelSelection() },
                        onToggleSelectAll = { if (selectionMode) onToggleSelectAll() },
                    )
                }
            }
        }
    }
}

@Composable
private fun PaneBrandHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(start = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_splash_mascot),
                contentDescription = null,
                modifier = Modifier.requiredSize(48.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MiuixTheme.textStyles.title2.copy(letterSpacing = (-0.3).sp),
            fontWeight = FontWeight.SemiBold,
            color = MiuixTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.PaneSelectionTopBarContent(
    selectedCount: Int,
    allSelected: Boolean,
    backdrop: Backdrop?,
    onCancel: () -> Unit,
    onToggleSelectAll: () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val isDark = colors.surface.luminance() < 0.5f
    val activeBackdrop = if (isRuntimeShaderSupported()) backdrop else null
    val fallbackBg = GlassTopAppBarDefaults.buttonFill()
    val toggleShape = remember { GlassShape(GlassTopAppBarDefaults.ButtonSize / 2) }
    val toggleInteraction = remember { MutableInteractionSource() }
    val cancelLabel = stringResource(R.string.action_cancel)
    val toggleLabel = stringResource(
        if (allSelected) R.string.conversation_deselect_all else R.string.conversation_select_all,
    )
    val titleText = if (selectedCount > 0) {
        pluralStringResource(R.plurals.conversation_selected_count, selectedCount, selectedCount)
    } else {
        stringResource(R.string.conversation_select_title)
    }

    GlassIconButton(
        onClick = onCancel,
        backdrop = backdrop,
        size = GlassTopAppBarDefaults.ButtonSize,
    ) {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Close1),
            contentDescription = cancelLabel,
            modifier = Modifier.size(22.dp),
            tint = colors.onSurface,
        )
    }
    Spacer(Modifier.width(12.dp))
    Text(
        text = titleText,
        style = MiuixTheme.textStyles.title3,
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
    )
    Box(
        modifier = Modifier
            .height(GlassTopAppBarDefaults.ButtonSize)
            .glassPress(toggleInteraction)
            .glassPanel(
                backdrop = activeBackdrop,
                shape = toggleShape,
                style = GlassDefaults.style(isDark),
                material = GlassTopAppBarDefaults.buttonMaterial(),
                stroke = GlassTopAppBarDefaults.buttonStroke(),
                shadow = GlassShadows.Regular,
                shading = false,
                fallback = Modifier
                    .clip(CircleShape)
                    .background(fallbackBg),
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = toggleInteraction,
                indication = null,
                role = Role.Button,
                onClick = onToggleSelectAll,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = toggleLabel,
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
            color = if (allSelected) colors.onSurface else colors.primary,
            maxLines = 1,
        )
    }
}

@Composable
private fun PaneNewChatButton(
    backdrop: Backdrop?,
    onClick: () -> Unit,
) {
    val description = stringResource(R.string.action_new_conversation)
    val colors = MiuixTheme.colorScheme
    GlassIconButton(
        onClick = onClick,
        backdrop = backdrop,
        size = GlassTopAppBarDefaults.ButtonSize,
    ) {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.NewMessage),
            contentDescription = description,
            modifier = Modifier.size(28.dp),
            tint = colors.onSurface,
        )
    }
}

@Composable
internal fun ConversationPaneBottomDock(
    query: String,
    isRevealed: Boolean,
    containerColor: Color,
    backdrop: LayerBackdrop?,
    onSearchChange: (String) -> Unit,
    onOpenTokenUsage: () -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenPromptStudio: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    backdropAlpha: (() -> Float)? = null,
    selectionMode: Boolean = false,
    keepBothBarsMounted: Boolean = selectionMode,
    selectionProgress: () -> Float = { if (selectionMode) 1f else 0f },
    selectedCount: Int = 0,
    onBatchMove: () -> Unit = {},
    onBatchDelete: () -> Unit = {},
) {
    // 仅在侧边栏实际展开且当前窗口持有焦点时避让 IME，防止弹窗或主聊天页键盘触发侧栏重排。
    val applyIme = isRevealed && !selectionMode && LocalWindowInfo.current.isWindowFocused
    val safeDockInsets = rememberFloatingBottomBarInsets(
        baseInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Left),
        fixedBottomPadding = ConversationPanelMetrics.BottomDockVerticalPadding,
    )
    val dockInsets = if (applyIme) safeDockInsets.union(WindowInsets.ime) else safeDockInsets

    val activeBackdrop = if (isRuntimeShaderSupported()) backdrop else null
    val fallbackBandBrush = remember(containerColor) {
        Brush.verticalGradient(
            0.0f to Color.Transparent,
            0.2f to containerColor.copy(alpha = 0.94f),
            1.0f to containerColor,
        )
    }

    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val setSearchExpanded: (Boolean) -> Unit = { expanded ->
        if (searchExpanded != expanded) {
            searchExpanded = expanded
            if (expanded) {
                keyboard?.show()
            } else {
                if (query.isNotEmpty()) onSearchChange("")
                focusManager.clearFocus()
                keyboard?.hide()
            }
        }
    }
    // 搜索展开时优先由返回键收起搜索（与原先 SearchBar 内部的行为一致），不关闭侧栏。
    val searchBackState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = searchBackState,
        isBackEnabled = searchExpanded,
        onBackCompleted = { setSearchExpanded(false) },
    )
    // 侧栏收起或进入多选时同步退出搜索态，确保不会在后台残留焦点或抢占返回键。
    LaunchedEffect(isRevealed, selectionMode) {
        if ((!isRevealed || selectionMode) && searchExpanded) {
            searchExpanded = false
            focusManager.clearFocus()
            keyboard?.hide()
        }
    }

    val tokenUsageDesc = stringResource(R.string.usage_stats_title)
    val charactersDesc = stringResource(R.string.conversation_dock_characters)
    val promptStudioDesc = stringResource(R.string.prompt_studio_title)
    val settingsDesc = stringResource(R.string.route_settings)
    val cancelText = stringResource(R.string.action_cancel)
    val placeholder = stringResource(R.string.conversation_search_hint)
    val clearDescription = stringResource(R.string.page_clear_84fcd7)
    // 搜索展开/收起：弹簧驱动的一体化形变（搜索圆按钮 → 满宽输入框 + 关闭按钮）
    val searchMorph by animateFloatAsState(
        targetValue = if (searchExpanded) 1f else 0f,
        animationSpec = if (searchExpanded) {
            spring(dampingRatio = 0.86f, stiffness = 460f)
        } else {
            spring(dampingRatio = 0.94f, stiffness = 520f)
        },
        label = "PaneDockSearchMorph",
    )

    BottomBarBackdrop(
        progressiveBackdrop = progressiveTopBarBackdrop(backdrop),
        backgroundColor = containerColor,
        fallbackBrush = fallbackBandBrush,
        backdropAlpha = backdropAlpha,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // 吸收底栏及按钮间隙的点击事件，杜绝点偏按钮时穿透误触背后的对话项，同时放行侧滑手势。
                .pointerInput(Unit) { detectTapGestures { } }
                .windowInsetsPadding(dockInsets)
                .padding(
                    top = ConversationPanelMetrics.BottomDockVerticalPadding,
                    bottom = ConversationPanelMetrics.BottomDockVerticalPadding,
                ),
        ) {
            val colors = MiuixTheme.colorScheme
            val isDark = colors.surface.luminance() < 0.5f
            val pillShape = remember { GlassShape(ConversationPanelMetrics.BottomDockHeight / 2) }
            val fallbackBg = GlassTopAppBarDefaults.buttonFill()
            val shadowOutsets = rememberGlassShadowOutsets()

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                if (!selectionMode || keepBothBarsMounted) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (selectionMode) Modifier.clearAndSetSemantics {} else Modifier)
                            .graphicsLayer {
                                val p = selectionProgress()
                                val a = (1f - p * 2f).fastCoerceIn(0f, 1f)
                                alpha = a
                                val scale = 0.96f + 0.04f * a
                                scaleX = scale
                                scaleY = scale
                                outsets = shadowOutsets
                            },
                    ) {
                        val horizontalMargin = ConversationPanelMetrics.PaneHorizontalPadding + 4.dp
                        DockSearchMorphLayout(
                            progress = { searchMorph },
                            horizontalMargin = horizontalMargin,
                            gap = ConversationPanelMetrics.BottomDockGap,
                            searchExpanded = searchExpanded,
                            searchButton = {
                                PaneDockCircleButton(
                                    icon = MiuixIcons.Symbol.Search,
                                    contentDescription = placeholder,
                                    enabled = !selectionMode && !searchExpanded,
                                    backdrop = activeBackdrop,
                                    onClick = { setSearchExpanded(true) },
                                )
                            },
                            actionButtons = {
                                PaneDockActionButtons(
                                    enabled = !selectionMode && !searchExpanded,
                                    tokenUsageDesc = tokenUsageDesc,
                                    charactersDesc = charactersDesc,
                                    promptStudioDesc = promptStudioDesc,
                                    settingsDesc = settingsDesc,
                                    backdrop = activeBackdrop,
                                    onOpenTokenUsage = onOpenTokenUsage,
                                    onOpenCharacters = onOpenCharacters,
                                    onOpenPromptStudio = onOpenPromptStudio,
                                    onOpenSettings = onOpenSettings,
                                )
                            },
                            searchField = {
                                InputField(
                                    query = query,
                                    onQueryChange = onSearchChange,
                                    onSearch = {
                                        keyboard?.hide()
                                        focusManager.clearFocus()
                                    },
                                    expanded = searchExpanded,
                                    onExpandedChange = setSearchExpanded,
                                    label = placeholder,
                                    color = Color.Transparent,
                                    textStyle = MiuixTheme.textStyles.body1.copy(fontSize = 15.sp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(ConversationPanelMetrics.BottomDockHeight)
                                        .glassPanel(
                                            backdrop = activeBackdrop,
                                            shape = pillShape,
                                            style = GlassDefaults.style(isDark),
                                            material = GlassTopAppBarDefaults.buttonMaterial(),
                                            stroke = GlassTopAppBarDefaults.buttonStroke(),
                                            shadow = GlassShadows.Regular,
                                            shading = false,
                                            fallback = Modifier
                                                .clip(CircleShape)
                                                .background(fallbackBg),
                                        ),
                                    leadingIcon = {
                                        Icon(
                                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .padding(start = 14.dp, end = 8.dp)
                                                .size(20.dp),
                                            tint = if (searchExpanded) colors.primary else colors.onSurfaceVariantSummary,
                                        )
                                    },
                                    trailingIcon = {
                                        AnimatedVisibility(
                                            visible = query.isNotEmpty(),
                                            enter = fadeIn() + scaleIn(initialScale = 0.8f),
                                            exit = fadeOut() + scaleOut(targetScale = 0.8f),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(end = 8.dp)
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .semantics { contentDescription = clearDescription }
                                                    .clickable(role = Role.Button) { onSearchChange("") },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.SearchBoxClear),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                    tint = colors.onSurfaceVariantActions,
                                                )
                                            }
                                        }
                                    },
                                )
                            },
                            closeButton = {
                                GlassIconButton(
                                    onClick = { setSearchExpanded(false) },
                                    backdrop = activeBackdrop,
                                    size = ConversationPanelMetrics.DockButtonSize,
                                ) {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Close1),
                                        contentDescription = cancelText,
                                        modifier = Modifier.size(24.dp),
                                        tint = colors.onSurface,
                                    )
                                }
                            },
                        )
                    }
                }
                if (selectionMode || keepBothBarsMounted) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (!selectionMode) Modifier.clearAndSetSemantics {} else Modifier)
                            .graphicsLayer {
                                val p = selectionProgress()
                                val a = ((p - 0.3f) / 0.7f).fastCoerceIn(0f, 1f)
                                alpha = a
                                val scale = 0.96f + 0.04f * a
                                scaleX = scale
                                scaleY = scale
                                outsets = shadowOutsets
                            },
                    ) {
                        PaneSelectionBottomBar(
                            selectedCount = selectedCount,
                            backdrop = activeBackdrop,
                            pillShape = pillShape,
                            fallbackBg = fallbackBg,
                            isDark = isDark,
                            onBatchMove = { if (selectionMode) onBatchMove() },
                            onBatchDelete = { if (selectionMode) onBatchDelete() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaneSelectionBottomBar(
    selectedCount: Int,
    backdrop: Backdrop?,
    pillShape: GlassShape,
    fallbackBg: Color,
    isDark: Boolean,
    onBatchMove: () -> Unit,
    onBatchDelete: () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val enabled = selectedCount > 0
    val moveInteraction = remember { MutableInteractionSource() }
    val deleteInteraction = remember { MutableInteractionSource() }
    val moveContentColor = if (enabled) colors.onSurface else colors.disabledOnSurface
    val deleteContentColor = if (enabled) colors.error else colors.disabledOnSurface
    val deleteOverlay = if (enabled) {
        colors.error.copy(alpha = if (isDark) 0.16f else 0.08f)
    } else {
        Color.Transparent
    }
    val deleteBorder = if (enabled) {
        colors.error.copy(alpha = if (isDark) 0.30f else 0.18f)
    } else {
        Color.Transparent
    }
    val moveLabel = stringResource(R.string.project_move_batch_action)
    val deleteLabel = if (selectedCount > 0) {
        pluralStringResource(R.plurals.conversation_batch_delete_action, selectedCount, selectedCount)
    } else {
        stringResource(R.string.action_delete)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ConversationPanelMetrics.PaneHorizontalPadding + 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(ConversationPanelMetrics.BottomDockHeight)
                .glassPress(moveInteraction, enabled = enabled)
                .glassPanel(
                    backdrop = backdrop,
                    shape = pillShape,
                    style = GlassDefaults.style(isDark),
                    material = GlassTopAppBarDefaults.buttonMaterial(),
                    stroke = GlassTopAppBarDefaults.buttonStroke(),
                    shadow = GlassShadows.Regular,
                    shading = false,
                    fallback = Modifier
                        .clip(CircleShape)
                        .background(fallbackBg),
                )
                .clip(CircleShape)
                .clickable(
                    interactionSource = moveInteraction,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onBatchMove,
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.MoveFile),
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = moveContentColor,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = moveLabel,
                style = MiuixTheme.textStyles.body1.copy(fontSize = 15.sp),
                fontWeight = FontWeight.SemiBold,
                color = moveContentColor,
                maxLines = 1,
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .height(ConversationPanelMetrics.BottomDockHeight)
                .glassPress(deleteInteraction, enabled = enabled)
                .glassPanel(
                    backdrop = backdrop,
                    shape = pillShape,
                    style = GlassDefaults.style(isDark),
                    material = GlassTopAppBarDefaults.buttonMaterial(),
                    stroke = GlassTopAppBarDefaults.buttonStroke(),
                    shadow = GlassShadows.Regular,
                    shading = false,
                    fallback = Modifier
                        .clip(CircleShape)
                        .background(fallbackBg),
                )
                .clip(CircleShape)
                .background(deleteOverlay)
                .border(width = 0.5.dp, color = deleteBorder, shape = CircleShape)
                .clickable(
                    interactionSource = deleteInteraction,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onBatchDelete,
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = deleteContentColor,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = deleteLabel,
                style = MiuixTheme.textStyles.body1.copy(fontSize = 15.sp),
                fontWeight = FontWeight.SemiBold,
                color = deleteContentColor,
                maxLines = 1,
            )
        }
    }
}

/**
 * 底栏搜索形变布局：收起态（左侧搜索圆按钮 + 右侧快捷圆形按钮）与展开态（满宽输入框 + 关闭按钮）
 * 按 [progress] 连续插值，形成从圆按钮长成输入框的一体化动效。
 *
 * - 搜索圆按钮：先快速淡出并轻微缩小，让位给展开中的输入框；
 * - 右侧快捷按钮：向右滑出并淡出；
 * - 输入框：左缘固定，宽度从圆按钮尺寸平滑长到满宽（圆角因此自然从圆变成胶囊）；
 * - 关闭按钮：等输入框接近满宽后再从右侧轻轻滑入淡显。
 */
@Composable
private fun DockSearchMorphLayout(
    progress: () -> Float,
    horizontalMargin: Dp,
    gap: Dp,
    searchExpanded: Boolean,
    searchButton: @Composable () -> Unit,
    actionButtons: @Composable () -> Unit,
    searchField: @Composable () -> Unit,
    closeButton: @Composable () -> Unit,
) {
    Layout(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalMargin),
        content = {
            Box(
                modifier = if (searchExpanded) {
                    Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {}
                } else Modifier,
            ) { searchButton() }
            Box(
                modifier = if (searchExpanded) {
                    Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {}
                } else Modifier,
            ) { actionButtons() }
            Box(
                modifier = Modifier
                    .focusProperties { canFocus = searchExpanded }
                    .then(if (searchExpanded) Modifier else Modifier.clearAndSetSemantics {}),
            ) { searchField() }
            Box(
                modifier = Modifier
                    .focusProperties { canFocus = searchExpanded }
                    .then(if (searchExpanded) Modifier else Modifier.clearAndSetSemantics {}),
            ) { closeButton() }
        },
    ) { measurables, constraints ->
        val p = progress().fastCoerceIn(0f, 1f)
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val searchPlaceable = measurables[0].measure(loose)
        val actionsPlaceable = measurables[1].measure(loose)
        val closePlaceable = measurables[3].measure(loose)
        val innerWidth = constraints.maxWidth
        val gapPx = gap.roundToPx()
        val minPill = searchPlaceable.width.coerceAtLeast(1)
        val maxPill = (innerWidth - closePlaceable.width - gapPx).coerceAtLeast(minPill)
        val pillWidth = (minPill + (maxPill - minPill) * p).fastRoundToInt().coerceIn(1, innerWidth)
        val fieldPlaceable = measurables[2].measure(
            Constraints.fixedWidth(pillWidth).copy(minHeight = 0, maxHeight = Constraints.Infinity),
        )
        val height = maxOf(
            searchPlaceable.height,
            actionsPlaceable.height,
            fieldPlaceable.height,
            closePlaceable.height,
            ConversationPanelMetrics.DockButtonSize.roundToPx(),
        )
        layout(innerWidth, height) {
            // 收起态左侧搜索圆按钮：迅速淡出并轻轻缩小。
            val searchAlpha = (1f - p / 0.42f).fastCoerceIn(0f, 1f)
            if (searchAlpha > 0.01f) {
                searchPlaceable.placeWithLayer(x = 0, y = (height - searchPlaceable.height) / 2) {
                    alpha = searchAlpha
                    val s = 0.82f + 0.18f * searchAlpha
                    scaleX = s
                    scaleY = s
                }
            }
            // 收起态右侧快捷按钮：向右滑出并淡出。
            val actionsAlpha = (1f - p / 0.58f).fastCoerceIn(0f, 1f)
            if (actionsAlpha > 0.01f) {
                val slide = (1f - actionsAlpha) * 56.dp.toPx()
                actionsPlaceable.placeWithLayer(
                    x = innerWidth - actionsPlaceable.width,
                    y = (height - actionsPlaceable.height) / 2,
                ) {
                    alpha = actionsAlpha
                    translationX = slide
                    val s = 0.86f + 0.14f * actionsAlpha
                    scaleX = s
                    scaleY = s
                }
            }
            // 展开态输入框：宽度随进度从圆按钮尺寸长到满宽，淡入略滞后于圆按钮淡出。
            val fieldAlpha = (p / 0.30f).fastCoerceIn(0f, 1f)
            if (p > 0.002f) {
                fieldPlaceable.placeWithLayer(x = 0, y = (height - fieldPlaceable.height) / 2) {
                    alpha = fieldAlpha
                    val s = 0.94f + 0.06f * fieldAlpha
                    scaleY = s
                }
            }
            // 关闭按钮：等输入框接近满宽再从右侧轻轻滑入淡显。
            val closeAlpha = ((p - 0.55f) / 0.4f).fastCoerceIn(0f, 1f)
            if (closeAlpha > 0.01f) {
                closePlaceable.placeWithLayer(
                    x = innerWidth - closePlaceable.width,
                    y = (height - closePlaceable.height) / 2,
                ) {
                    alpha = closeAlpha
                    translationX = (1f - closeAlpha) * (-14.dp.toPx())
                }
            }
        }
    }
}

@Composable
private fun PaneDockActionButtons(
    enabled: Boolean,
    tokenUsageDesc: String,
    charactersDesc: String,
    promptStudioDesc: String,
    settingsDesc: String,
    backdrop: Backdrop?,
    onOpenTokenUsage: () -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenPromptStudio: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PaneDockCircleButton(
            icon = MiuixIcons.Symbol.DigitalStatistics,
            contentDescription = tokenUsageDesc,
            enabled = enabled,
            backdrop = backdrop,
            onClick = onOpenTokenUsage,
        )
        Spacer(Modifier.width(ConversationPanelMetrics.BottomDockGap))
        PaneDockCircleButton(
            icon = MiuixIcons.Symbol.Face,
            contentDescription = charactersDesc,
            enabled = enabled,
            backdrop = backdrop,
            onClick = onOpenCharacters,
        )
        Spacer(Modifier.width(ConversationPanelMetrics.BottomDockGap))
        PaneDockCircleButton(
            icon = MiuixIcons.Symbol.Notes,
            contentDescription = promptStudioDesc,
            enabled = enabled,
            backdrop = backdrop,
            onClick = onOpenPromptStudio,
        )
        Spacer(Modifier.width(ConversationPanelMetrics.BottomDockGap))
        PaneDockCircleButton(
            icon = MiuixIcons.Symbol.Settings,
            contentDescription = settingsDesc,
            enabled = enabled,
            backdrop = backdrop,
            onClick = onOpenSettings,
        )
    }
}

@Composable
private fun PaneDockCircleButton(
    icon: VariableSymbol,
    contentDescription: String,
    enabled: Boolean,
    backdrop: Backdrop? = null,
    onClick: () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val iconTint = colors.onSurface

    Box(modifier = Modifier.size(ConversationPanelMetrics.DockButtonSize)) {
        GlassIconButton(
            onClick = { if (enabled) onClick() },
            backdrop = backdrop,
            size = ConversationPanelMetrics.DockButtonSize,
            modifier = Modifier.fillMaxSize(),
        ) {
            Icon(
                painter = rememberSymbolPainter(icon),
                contentDescription = contentDescription,
                modifier = Modifier.size(28.dp),
                tint = iconTint,
            )
        }
    }
}
