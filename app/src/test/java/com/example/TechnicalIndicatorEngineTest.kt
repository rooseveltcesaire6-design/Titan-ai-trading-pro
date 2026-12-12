package com.example

import com.example.domain.catalog.MarketCatalog
import com.example.domain.engine.TechnicalIndicatorEngine
import com.example.domain.model.Candle
import com.example.domain.model.MarketAvailability
import com.example.domain.model.MarketQuoteState
import com.example.domain.model.SignalDirection
import com.example.domain.model.SignalDuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TechnicalIndicatorEngineTest {

    @Test
    fun `all 10 required OTC markets exist in catalog`() {
        val otcNames = MarketCatalog.requiredOtcMarkets.map { it.displayName }
        val expected = listOf(
            "AUD/CAD OTC",
            "AUD/CHF OTC",
            "AUD/USD OTC",
            "CAD/CHF OTC",
            "CAD/JPY OTC",
            "EUR/JPY OTC",
            "EUR/USD OTC",
            "GBP/USD OTC",
            "SAR/CNY OTC",
            "UAH/USD OTC"
        )
        assertEquals(10, MarketCatalog.requiredOtcMarkets.size)
        expected.forEach { name ->
            assertTrue("Missing $name", otcNames.contains(name))
        }
    }

    @Test
    fun `insufficient candles produces WAIT signal and 0 confidence`() {
        val instrument = MarketCatalog.requiredOtcMarkets.first()
        val quote = MarketQuoteState(
            instrument = instrument,
            lastPrice = 1.1050,
            availability = MarketAvailability.VERIFIED_LIVE,
            dataSourceLabel = "Test",
            candles = List(10) { i ->
                Candle(i * 60_000L, 1.10, 1.11, 1.09, 1.105)
            }
        )
        val signal = TechnicalIndicatorEngine.analyzeMarket(quote, SignalDuration.M1)
        assertEquals(SignalDirection.WAIT, signal.direction)
        assertEquals(0, signal.confidence)
    }

    @Test
    fun `strong uptrend candles produce valid indicators and CALL or calibrated analysis`() {
        val instrument = MarketCatalog.cryptoMarkets.first()
        val candles = (0 until 50).map { i ->
            val base = 100.0 + i * 0.8
            Candle(
                timestampMs = i * 60_000L,
                open = base - 0.2,
                high = base + 0.5,
                low = base - 0.4,
                close = base + 0.3,
                volume = 1000.0
            )
        }
        val quote = MarketQuoteState(
            instrument = instrument,
            lastPrice = candles.last().close,
            availability = MarketAvailability.VERIFIED_LIVE,
            dataSourceLabel = "Coinbase Test",
            candles = candles
        )
        val signal = TechnicalIndicatorEngine.analyzeMarket(quote, SignalDuration.M5)
        assertNotNull(signal.indicators)
        assertNotNull(signal.indicators?.latestEma9)
        assertNotNull(signal.indicators?.latestEma21)
        assertNotNull(signal.indicators?.latestRsi14)
        assertNotNull(signal.indicators?.latestMacd)
        assertTrue(signal.confidence in 32..96)
    }
}
