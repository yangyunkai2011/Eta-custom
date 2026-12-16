package io.github.mangi.eta.ui.screens.usage

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import io.github.mangi.eta.R
import io.github.mangi.eta.data.db.EtaDatabase
import io.github.mangi.eta.data.db.TokenUsageRecordEntity
import io.github.mangi.eta.data.provider.ProviderBalance
import io.github.mangi.eta.data.provider.ProviderBalanceRepository
import io.github.mangi.eta.data.repository.ProviderRepository
import io.github.mangi.eta.data.usage.TokenUsageExporter
import io.github.mangi.eta.data.usage.TokenUsageRecorder
import io.github.mangi.eta.ui.components.ScaffoldPage
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.mangi.eta.ui.components.StatusError
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

/** 统计窗口：近 30 天（含今天）。 */
private const val WINDOW_DAYS = 30L

/**
 * 用量统计：只读 token_usage_records 的本地记录。
 * 今日 / 近 30 天汇总、近 30 天每日趋势，以及按模型、按会话的完整排行（每行一个，不截断）。
 */
@Composable
internal fun TokenUsageScreen(onBack: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var records by remember { mutableStateOf(emptyList<TokenUsageRecordEntity>()) }
    var titles by remember { mutableStateOf(emptyMap<String, String>()) }
    var loaded by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }
    var balance by remember { mutableStateOf<ProviderBalance?>(null) }
    var balanceError by remember { mutableStateOf<String?>(null) }
    var balanceLoading by remember { mutableStateOf(true) }
    var balanceReload by remember { mutableIntStateOf(0) }
    LaunchedEffect(balanceReload) {
        balanceLoading = true
        balanceError = null
        runCatching { ProviderBalanceRepository.fetch() }
            .onSuccess { balance = it; balanceError = null }
            .onFailure { failure ->
                balance = null
                balanceError = failure.message ?: "余额查询失败"
            }
        balanceLoading = false
    }
    LaunchedEffect(Unit) {
        val loadedData = withContext(Dispatchers.IO) {
            val database = EtaDatabase.get(context)
            val rows = database.tokenUsageDao().recordsSince(0L)
            val names = database.conversationDao().conversationMetadataRows()
                .associate { it.id to it.title }
            rows to names
        }
        records = loadedData.first
        titles = loadedData.second
        loaded = true
    }
    val providers by ProviderRepository.providersFlow().collectAsState(initial = emptyList())
    val modelNames = remember(providers) {
        providers.flatMap { provider -> provider.models }.associate { it.modelId to it.displayName }
    }
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val todayStart = today.atStartOfDay(zone).toInstant().toEpochMilli()
    val monthStart = today.minusDays(WINDOW_DAYS - 1).atStartOfDay(zone).toInstant().toEpochMilli()
    val usage = records.filter { it.kind == TokenUsageRecorder.KIND_USAGE }
    val todayRows = usage.filter { it.createdAt >= todayStart }
    val monthRows = usage.filter { it.createdAt >= monthStart }
    val noModelLabel = stringResource(R.string.usage_unknown_model)
    val byModel = monthRows
        .groupBy { it.modelId.orEmpty() }
        .map { entry -> (modelNames[entry.key] ?: entry.key.ifBlank { noModelLabel }) to entry.value }
        .sortedByDescending { sumTokens(it.second) }
    val byConversation = monthRows
        .groupBy { it.conversationId.orEmpty() }
        .filterKeys { it.isNotBlank() }
        .map { entry -> (titles[entry.key] ?: entry.key) to entry.value }
        .sortedByDescending { sumTokens(it.second) }
    val trend = remember(monthRows, zone) {
        (WINDOW_DAYS - 1 downTo 0).map { offset ->
            val day = today.minusDays(offset)
            val start = day.atStartOfDay(zone).toInstant().toEpochMilli()
            val end = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            day to monthRows
                .filter { it.createdAt >= start && it.createdAt < end }
                .sumOf { (it.inputTokens ?: 0) + (it.outputTokens ?: 0) }
        }
    }
    val shareCsv: () -> Unit = {
        if (!exporting) {
            exporting = true
            scope.launch {
                val shareUri = runCatching {
                    withContext(Dispatchers.IO) {
                        val csv = TokenUsageExporter.build(context)
                        val dir = File(context.cacheDir, "usage").apply { mkdirs() }
                        val target = File(dir, TokenUsageExporter.defaultFileName())
                        target.writeText(csv)
                        FileProvider.getUriForFile(context, context.packageName + ".fileprovider", target)
                    }
                }.getOrNull()
                exporting = false
                if (shareUri == null) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.usage_export_failed),
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, shareUri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(
                                send,
                                context.getString(R.string.usage_export_share_title),
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
            }
        }
    }

    ScaffoldPage(title = stringResource(R.string.usage_stats_title), onBack = onBack) {
        item(key = "usage-balance") {
            BalanceCard(
                balance = balance,
                error = balanceError,
                loading = balanceLoading,
                onRefresh = { balanceReload++ },
            )
        }
        if (!loaded) return@ScaffoldPage
        if (records.isEmpty()) {
            item(key = "usage-empty") {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(top = 4.dp, bottom = 12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.usage_empty),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            return@ScaffoldPage
        }
        item(key = "usage-today") {
            UsagePairGroup(
                title = stringResource(R.string.usage_range_today),
                pairs = summaryPairs(todayRows),
            )
        }
        item(key = "usage-month") {
            UsagePairGroup(
                title = stringResource(R.string.usage_range_month),
                pairs = summaryPairs(monthRows),
            )
        }
        item(key = "usage-trend") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SmallTitle(stringResource(R.string.usage_trend_title))
                Card(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                ) {
                    TrendChart(trend)
                }
            }
        }
        item(key = "usage-model") {
            UsagePairGroup(
                title = stringResource(R.string.usage_by_model),
                pairs = byModel.map { (name, rows) -> name to rowDetail(rows) },
            )
        }
        item(key = "usage-conversation") {
            UsagePairGroup(
                title = stringResource(R.string.usage_by_conversation),
                pairs = byConversation.map { (name, rows) -> name to rowDetail(rows) },
            )
        }
        item(key = "usage-export") {
            Card(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .padding(top = 4.dp, bottom = 12.dp),
            ) {
                ArrowPreference(
                    title = stringResource(R.string.usage_export_share),
                    summary = stringResource(R.string.usage_export_share_summary),
                    enabled = !exporting,
                    onClick = shareCsv,
                )
            }
        }
    }
}

@Composable
private fun summaryPairs(rows: List<TokenUsageRecordEntity>): List<Pair<String, String>> = listOf(
    stringResource(R.string.usage_requests) to stringResource(R.string.usage_times, rows.size),
    stringResource(R.string.usage_input) to formatTokens(sum(rows) { it.inputTokens }),
    stringResource(R.string.usage_output) to formatTokens(sum(rows) { it.outputTokens }),
    stringResource(R.string.usage_reasoning) to formatTokens(sum(rows) { it.reasoningTokens }),
    stringResource(R.string.usage_cached) to formatTokens(sum(rows) { it.cachedTokens }),
    stringResource(R.string.usage_context) to formatTokens(rows.mapNotNull { it.contextTokens }.maxOrNull()),
)

@Composable
private fun rowDetail(rows: List<TokenUsageRecordEntity>): String = stringResource(
    R.string.usage_row_tokens,
    formatTokens(sum(rows) { it.inputTokens }),
    formatTokens(sum(rows) { it.outputTokens }),
    rows.size,
)

private fun sum(rows: List<TokenUsageRecordEntity>, pick: (TokenUsageRecordEntity) -> Int?): Int =
    rows.sumOf { pick(it) ?: 0 }

private fun sumTokens(rows: List<TokenUsageRecordEntity>): Int =
    sum(rows) { (it.inputTokens ?: 0) + (it.outputTokens ?: 0) }

internal fun formatTokens(value: Int?): String {
    if (value == null) return "-"
    return when {
        value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
        value >= 1_000 -> String.format(Locale.US, "%.1fK", value / 1_000.0)
        else -> value.toString()
    }
}

@Composable
private fun TrendChart(days: List<Pair<LocalDate, Int>>) {
    val peak = days.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .height(72.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        days.forEach { entry ->
            val fraction = (entry.second.toFloat() / peak).coerceIn(0.04f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(fraction)
                    .background(MiuixTheme.colorScheme.primary, RoundedCornerShape(3.dp)),
            )
        }
    }
}

@Composable
private fun UsagePairGroup(title: String, pairs: List<Pair<String, String>>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SmallTitle(title)
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            pairs.forEach { (label, value) ->
                BasicComponent(title = label, summary = value)
            }
        }
    }
}

/** 顶部余额卡：显示当前默认服务商的账户余额，点击可重新查询。 */
@Composable
private fun BalanceCard(
    balance: ProviderBalance?,
    error: String?,
    loading: Boolean,
    onRefresh: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(top = 8.dp, bottom = 12.dp),
        onClick = onRefresh,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.usage_balance_title),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                if (balance != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = balance.providerName,
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.weight(1f))
                when {
                    loading -> Text(
                        text = stringResource(R.string.usage_balance_loading),
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    balance != null -> Text(
                        text = balance.lines.joinToString(" / ") { it.display },
                        style = MiuixTheme.textStyles.subtitle,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    else -> Text(
                        text = "—",
                        style = MiuixTheme.textStyles.subtitle,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
            if (error != null) {
                Text(
                    text = error,
                    style = MiuixTheme.textStyles.footnote2,
                    color = StatusError,
                    modifier = Modifier.padding(top = 6.dp),
                )
            } else if (balance != null) {
                val detail = balance.lines.firstOrNull()?.let { line ->
                    buildList {
                        if (line.toppedUp.isNotBlank() && line.toppedUp != line.total) {
                            add(stringResource(R.string.usage_balance_topped_up, line.symbol + line.toppedUp))
                        }
                        if (line.granted.isNotBlank() && line.granted != "0" && line.granted != "0.00") {
                            add(stringResource(R.string.usage_balance_granted, line.symbol + line.granted))
                        }
                    }.joinToString(" · ")
                }.orEmpty()
                Text(
                    text = if (detail.isNotBlank()) detail else stringResource(R.string.usage_balance_hint),
                    style = MiuixTheme.textStyles.footnote2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}
