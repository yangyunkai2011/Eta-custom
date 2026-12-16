package io.github.mangi.eta.data.provider

import io.github.mangi.eta.agent.model.provider.AgentHttpClient
import io.github.mangi.eta.data.model.ProviderSourceTypes
import io.github.mangi.eta.data.repository.RuntimeConfigRepository
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import org.json.JSONObject

/** 一条余额信息：币种 + 总额（可带赠送 / 充值明细）。 */
internal data class ProviderBalanceLine(
    val currency: String,
    val total: String,
    val granted: String = "",
    val toppedUp: String = "",
) {
    val symbol: String
        get() = when (currency.uppercase(Locale.US)) {
            "CNY", "RMB" -> "¥"
            "USD" -> "$"
            "EUR" -> "€"
            else -> currency.uppercase(Locale.US) + " "
        }
    val display: String get() = symbol + total
}

internal data class ProviderBalance(
    val providerName: String,
    val lines: List<ProviderBalanceLine>,
)

internal class ProviderBalanceException(message: String) : Exception(message)

/**
 * 查询当前默认模型服务商的账户余额（只读）。
 *
 * - DeepSeek：GET /user/balance（balance_infos）
 * - Moonshot：GET /v1/users/me/balance（data.available_balance）
 * - OpenRouter：GET /api/v1/credits（total_credits - total_usage）
 * 其他服务商没有公开的余额接口，抛 [ProviderBalanceException] 由界面提示。
 */
internal object ProviderBalanceRepository {
    suspend fun fetch(): ProviderBalance = withContext(Dispatchers.IO) {
        val config = RuntimeConfigRepository.currentRuntimeConfig()
            ?: throw ProviderBalanceException("尚未配置模型服务商")
        val providerName = config.providerName.ifBlank { config.providerSourceType.ifBlank { "当前服务商" } }
        val baseUrl = config.baseUrl.trim().toHttpUrlOrNull()
            ?: throw ProviderBalanceException("当前服务商地址无效")
        val origin = "${baseUrl.scheme}://${baseUrl.host}${if (baseUrl.port != defaultPort(baseUrl.scheme)) ":" + baseUrl.port else ""}"
        val source = config.providerSourceType
        val host = baseUrl.host.lowercase(Locale.US)
        val key = config.apiKey.trim()

        val request = when {
            source == ProviderSourceTypes.DEEPSEEK || host.contains("deepseek") -> {
                requireKey(key)
                Request.Builder()
                    .url("$origin/user/balance")
                    .header("Authorization", "Bearer $key")
                    .header("Accept", "application/json")
                    .build()
            }
            source == ProviderSourceTypes.MOONSHOT || host.contains("moonshot") -> {
                requireKey(key)
                Request.Builder()
                    .url("$origin/v1/users/me/balance")
                    .header("Authorization", "Bearer $key")
                    .header("Accept", "application/json")
                    .build()
            }
            source == ProviderSourceTypes.OPENROUTER || host.contains("openrouter") -> {
                requireKey(key)
                Request.Builder()
                    .url("$origin/api/v1/credits")
                    .header("Authorization", "Bearer $key")
                    .header("Accept", "application/json")
                    .build()
            }
            else -> throw ProviderBalanceException("$providerName 暂不支持查询余额")
        }

        val body = runCatching {
            AgentHttpClient.client.newCall(request).execute().use { response ->
                val text = response.body.string()
                if (!response.isSuccessful) {
                    throw ProviderBalanceException(
                        "余额查询失败（HTTP ${response.code}）" + parseErrorMessage(text),
                    )
                }
                text
            }
        }.getOrElse { failure ->
            if (failure is ProviderBalanceException) throw failure
            throw ProviderBalanceException("余额查询失败：${failure.message ?: failure.javaClass.simpleName}")
        }

        val json = runCatching { JSONObject(body) }.getOrElse {
            throw ProviderBalanceException("余额查询返回了无法解析的数据")
        }
        val lines = when {
            source == ProviderSourceTypes.DEEPSEEK || host.contains("deepseek") -> parseDeepSeek(json)
            source == ProviderSourceTypes.MOONSHOT || host.contains("moonshot") -> parseMoonshot(json)
            else -> parseOpenRouter(json)
        }
        if (lines.isEmpty()) throw ProviderBalanceException("服务商未返回余额信息")
        ProviderBalance(providerName, lines)
    }

    private fun requireKey(key: String) {
        if (key.isBlank()) {
            throw ProviderBalanceException("当前服务商使用账号登录或无 API Key，无法查询余额")
        }
    }

    private fun defaultPort(scheme: String): Int = if (scheme == "http") 80 else 443

    private fun parseErrorMessage(body: String): String = runCatching {
        val json = JSONObject(body)
        val err = json.optJSONObject("error")
        err?.optString("message")?.takeIf { it.isNotBlank() }
            ?: json.optString("message").takeIf { it.isNotBlank() }
            ?: json.optString("detail").takeIf { it.isNotBlank() }
    }.getOrNull()?.let { "：$it" }.orEmpty()

    internal fun parseDeepSeek(json: JSONObject): List<ProviderBalanceLine> {
        val infos = json.optJSONArray("balance_infos") ?: return emptyList()
        val lines = mutableListOf<ProviderBalanceLine>()
        for (index in 0 until infos.length()) {
            val info = infos.optJSONObject(index) ?: continue
            val total = info.optString("total_balance").trim()
            if (total.isEmpty()) continue
            lines += ProviderBalanceLine(
                currency = info.optString("currency").trim().ifEmpty { "CNY" },
                total = total,
                granted = info.optString("granted_balance").trim(),
                toppedUp = info.optString("topped_up_balance").trim(),
            )
        }
        return lines
    }

    internal fun parseMoonshot(json: JSONObject): List<ProviderBalanceLine> {
        val data = json.optJSONObject("data") ?: return emptyList()
        val available = data.optDouble("available_balance", Double.NaN)
        if (available.isNaN()) return emptyList()
        return listOf(
            ProviderBalanceLine(
                currency = "CNY",
                total = String.format(Locale.US, "%.2f", available),
                toppedUp = data.optDouble("cash_balance", Double.NaN)
                    .takeIf { !it.isNaN() }?.let { String.format(Locale.US, "%.2f", it) }.orEmpty(),
                granted = data.optDouble("voucher_balance", Double.NaN)
                    .takeIf { !it.isNaN() }?.let { String.format(Locale.US, "%.2f", it) }.orEmpty(),
            ),
        )
    }

    internal fun parseOpenRouter(json: JSONObject): List<ProviderBalanceLine> {
        val data = json.optJSONObject("data") ?: return emptyList()
        val credits = data.optDouble("total_credits", Double.NaN)
        val usage = data.optDouble("total_usage", Double.NaN)
        if (credits.isNaN()) return emptyList()
        val remaining = (credits - if (usage.isNaN()) 0.0 else usage).coerceAtLeast(0.0)
        return listOf(
            ProviderBalanceLine(
                currency = "USD",
                total = String.format(Locale.US, "%.2f", remaining),
                toppedUp = String.format(Locale.US, "%.2f", credits),
            ),
        )
    }
}
