package io.github.mangi.eta.data.provider

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderBalanceRepositoryTest {
    @Test fun deepSeekBalanceInfosAreParsedWithCurrencySymbol() {
        val json = JSONObject(
            """{"is_available":true,"balance_infos":[{"currency":"CNY","total_balance":"7.74","granted_balance":"0.00","topped_up_balance":"7.74"}]}""",
        )
        val lines = ProviderBalanceRepository.parseDeepSeek(json)
        assertEquals(1, lines.size)
        val line = lines.single()
        assertEquals("CNY", line.currency)
        assertEquals("7.74", line.total)
        assertEquals("7.74", line.toppedUp)
        assertEquals("¥7.74", line.display)
    }

    @Test fun deepSeekWithMultipleCurrenciesReturnsAllLines() {
        val json = JSONObject(
            """{"is_available":true,"balance_infos":[{"currency":"CNY","total_balance":"10.00"},{"currency":"USD","total_balance":"2.50"}]}""",
        )
        val lines = ProviderBalanceRepository.parseDeepSeek(json)
        assertEquals(listOf("¥10.00", "$2.50"), lines.map { it.display })
    }

    @Test fun moonshotAvailableBalanceIsFormatted() {
        val json = JSONObject("""{"code":0,"data":{"available_balance":49.58894,"voucher_balance":1.5,"cash_balance":48.08894}}""")
        val line = ProviderBalanceRepository.parseMoonshot(json).single()
        assertEquals("49.59", line.total)
        assertEquals("1.50", line.granted)
        assertEquals("48.09", line.toppedUp)
    }

    @Test fun openRouterCreditsMinusUsageIsRemainingBalance() {
        val json = JSONObject("""{"data":{"total_credits":100,"total_usage":25.5}}""")
        val line = ProviderBalanceRepository.parseOpenRouter(json).single()
        assertEquals("74.50", line.total)
        assertEquals("$74.50", line.display)
    }

    @Test fun malformedPayloadReturnsNoLinesInsteadOfThrowing() {
        assertTrue(ProviderBalanceRepository.parseDeepSeek(JSONObject("{}")).isEmpty())
        assertTrue(ProviderBalanceRepository.parseMoonshot(JSONObject("""{"data":{}}""")).isEmpty())
        assertTrue(ProviderBalanceRepository.parseOpenRouter(JSONObject("{}")).isEmpty())
    }
}
