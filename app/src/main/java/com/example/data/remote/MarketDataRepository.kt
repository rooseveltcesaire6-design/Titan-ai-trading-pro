package com.example.data.remote

import android.util.Xml
import com.example.domain.model.Candle
import com.example.domain.model.EconomicEvent
import com.example.domain.model.MarketAvailability
import com.example.domain.model.MarketInstrument
import com.example.domain.model.MarketNewsItem
import com.example.domain.model.MarketQuoteState
import com.example.domain.model.SignalDuration
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.StringReader
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException

class MarketDataRepository {

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req: Request = chain.request().newBuilder()
                .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) TitanAITradingPro/1.0")
                .header("Accept", "application/json, text/xml, application/xml")
                .build()
            chain.proceed(req)
        }
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val yahooApi: YahooFinanceApi = Retrofit.Builder()
        .baseUrl("https://query1.finance.yahoo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(YahooFinanceApi::class.java)

    private val coinbaseApi: CoinbasePublicApi = Retrofit.Builder()
        .baseUrl("https://api.exchange.coinbase.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(CoinbasePublicApi::class.java)

    private val frankfurterApi: FrankfurterApi = Retrofit.Builder()
        .baseUrl("https://api.frankfurter.dev/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(FrankfurterApi::class.java)

    private val rssApi: RssFeedApi = Retrofit.Builder()
        .baseUrl("https://finance.yahoo.com/")
        .client(okHttpClient)
        .build()
        .create(RssFeedApi::class.java)

    suspend fun fetchMarketQuote(
        instrument: MarketInstrument,
        duration: SignalDuration
    ): MarketQuoteState = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()

        // 1. Try Coinbase Exchange directly for Crypto pairs (highly reliable 24/7 real OHLCV)
        if (instrument.coinbaseProduct != null) {
            try {
                val gran = when (duration) {
                    SignalDuration.M1, SignalDuration.M2, SignalDuration.M3 -> 60
                    SignalDuration.M5 -> 300
                }
                val raw = coinbaseApi.getCandles(instrument.coinbaseProduct, gran)
                val baseCandles = raw.mapNotNull { row ->
                    if (row.size >= 5) {
                        Candle(
                            timestampMs = row[0].toLong() * 1000L,
                            low = row[1],
                            high = row[2],
                            open = row[3],
                            close = row[4],
                            volume = row.getOrNull(5) ?: 0.0
                        )
                    } else null
                }.sortedBy { it.timestampMs }

                val finalCandles = when (duration) {
                    SignalDuration.M1 -> baseCandles.takeLast(80)
                    SignalDuration.M2 -> aggregateCandles(baseCandles, 2).takeLast(80)
                    SignalDuration.M3 -> aggregateCandles(baseCandles, 3).takeLast(80)
                    SignalDuration.M5 -> baseCandles.takeLast(80)
                }

                if (finalCandles.isNotEmpty()) {
                    val last = finalCandles.last().close
                    val first = finalCandles.first().open
                    val pct = if (first > 0.0) ((last - first) / first) * 100.0 else 0.0
                    return@withContext MarketQuoteState(
                        instrument = instrument,
                        lastPrice = last,
                        changePercent24h = pct,
                        availability = MarketAvailability.VERIFIED_LIVE,
                        dataSourceLabel = "Coinbase Exchange Live",
                        candles = finalCandles,
                        updatedAtMs = now
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Fall through to Yahoo Finance
            }
        }

        // 2. Try Yahoo Finance v8 Chart API
        if (instrument.yahooSymbol != null) {
            try {
                val interval = when (duration) {
                    SignalDuration.M1 -> "1m"
                    SignalDuration.M2 -> "2m"
                    SignalDuration.M3 -> "1m"
                    SignalDuration.M5 -> "5m"
                }
                val range = if (duration == SignalDuration.M5) "5d" else "1d"
                val resp = yahooApi.getChart(instrument.yahooSymbol, interval, range)
                val result = resp.chart?.result?.firstOrNull()
                val timestamps = result?.timestamp.orEmpty()
                val quote = result?.indicators?.quote?.firstOrNull()
                val opens = quote?.open.orEmpty()
                val highs = quote?.high.orEmpty()
                val lows = quote?.low.orEmpty()
                val closes = quote?.close.orEmpty()
                val volumes = quote?.volume.orEmpty()

                val parsed = mutableListOf<Candle>()
                for (i in timestamps.indices) {
                    val o = opens.getOrNull(i)
                    val h = highs.getOrNull(i)
                    val l = lows.getOrNull(i)
                    val c = closes.getOrNull(i)
                    if (o != null && h != null && l != null && c != null && o > 0 && c > 0) {
                        parsed.add(
                            Candle(
                                timestampMs = timestamps[i] * 1000L,
                                open = o,
                                high = h,
                                low = l,
                                close = c,
                                volume = volumes.getOrNull(i) ?: 0.0
                            )
                        )
                    }
                }

                val finalCandles = if (duration == SignalDuration.M3) {
                    aggregateCandles(parsed, 3).takeLast(80)
                } else {
                    parsed.takeLast(80)
                }

                val metaPrice = result?.meta?.regularMarketPrice ?: finalCandles.lastOrNull()?.close
                val prevClose = result?.meta?.chartPreviousClose ?: result?.meta?.previousClose ?: finalCandles.firstOrNull()?.open
                val changePct = if (metaPrice != null && prevClose != null && prevClose > 0.0) {
                    ((metaPrice - prevClose) / prevClose) * 100.0
                } else null

                if (finalCandles.size >= 26 && metaPrice != null) {
                    val availability = if (instrument.isOtc) {
                        MarketAvailability.VERIFIED_SPOT_REF_FOR_OTC
                    } else {
                        MarketAvailability.VERIFIED_LIVE
                    }
                    val source = if (instrument.isOtc) {
                        "Verified Spot FX Ref (OTC Bridge Unconnected)"
                    } else {
                        "Yahoo Finance Live"
                    }
                    return@withContext MarketQuoteState(
                        instrument = instrument,
                        lastPrice = metaPrice,
                        changePercent24h = changePct,
                        availability = availability,
                        dataSourceLabel = source,
                        candles = finalCandles,
                        updatedAtMs = now
                    )
                } else if (metaPrice != null) {
                    return@withContext MarketQuoteState(
                        instrument = instrument,
                        lastPrice = metaPrice,
                        changePercent24h = changePct,
                        availability = if (instrument.isOtc) MarketAvailability.OTC_FEED_UNAVAILABLE else MarketAvailability.INSUFFICIENT_DATA,
                        dataSourceLabel = if (instrument.isOtc) "OTC Feed Unavailable (Spot Closed)" else "Market Closed / Insufficient Bars",
                        candles = finalCandles,
                        updatedAtMs = now,
                        errorMessage = "Only ${finalCandles.size} verified intraday bars available right now."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Fall through to Frankfurter ECB reference if FX
            }
        }

        // 3. Fallback for FX / OTC spot reference via Frankfurter ECB daily rates (honest reference only)
        if (instrument.frankfurterBase != null && instrument.frankfurterQuote != null) {
            try {
                val fx = frankfurterApi.getLatestRate(instrument.frankfurterBase, instrument.frankfurterQuote)
                val rate = fx.rates?.get(instrument.frankfurterQuote)
                if (rate != null) {
                    return@withContext MarketQuoteState(
                        instrument = instrument,
                        lastPrice = rate,
                        changePercent24h = null,
                        availability = if (instrument.isOtc) MarketAvailability.OTC_FEED_UNAVAILABLE else MarketAvailability.INSUFFICIENT_DATA,
                        dataSourceLabel = "ECB Ref (${fx.date ?: "latest"}) — Intraday Closed",
                        candles = emptyList(),
                        updatedAtMs = now,
                        errorMessage = if (instrument.isOtc) {
                            "Pocket Option OTC feed requires authorized broker bridge; intraday spot market is currently closed."
                        } else {
                            "Intraday candlesticks unavailable while FX market is closed. Showing ECB daily reference."
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }

        // 4. Honest unavailable state (never invent prices or candles)
        MarketQuoteState(
            instrument = instrument,
            lastPrice = null,
            changePercent24h = null,
            availability = if (instrument.isOtc) MarketAvailability.OTC_FEED_UNAVAILABLE else MarketAvailability.ERROR,
            dataSourceLabel = if (instrument.isOtc) "OTC Feed Unavailable" else "Feed Unavailable",
            candles = emptyList(),
            updatedAtMs = now,
            errorMessage = if (instrument.isOtc) {
                "Pocket Option OTC tick stream requires an authorized bridge. Live spot reference unavailable."
            } else {
                "Unable to retrieve verified live candles. Check connectivity."
            }
        )
    }

    suspend fun fetchMarketNews(): Result<List<MarketNewsItem>> = withContext(Dispatchers.IO) {
        try {
            val body = rssApi.fetchFeed("https://feeds.finance.yahoo.com/rss/2.0/headline?s=EURUSD=X,BTC-USD,GC=F,^GSPC&region=US&lang=en-US")
            val xml = body.string()
            val items = parseRssXml(xml)
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMarketSessionsCalendar(): List<EconomicEvent> = listOf(
        EconomicEvent(
            id = "sess_tokyo",
            timeUtc = "00:00 – 09:00 UTC",
            currency = "JPY / AUD",
            flag = "🇯🇵 🇦🇺",
            title = "Tokyo & Sydney Liquidity Session",
            impact = "MEDIUM",
            note = "Primary active window for AUD/JPY, CAD/JPY, EUR/JPY spot pairs."
        ),
        EconomicEvent(
            id = "sess_london",
            timeUtc = "07:00 – 16:00 UTC",
            currency = "EUR / GBP / CHF",
            flag = "🇪🇺 🇬🇧",
            title = "London Institutional Session",
            impact = "HIGH",
            note = "Peak European FX liquidity for EUR/USD, GBP/USD, EUR/JPY, AUD/CHF."
        ),
        EconomicEvent(
            id = "sess_ny_overlap",
            timeUtc = "12:00 – 16:00 UTC",
            currency = "USD / CAD / XAU",
            flag = "🇺🇸 🇨🇦",
            title = "London–New York Overlap Window",
            impact = "HIGH",
            note = "Highest daily volume across FX, Gold (XAU), Silver (XAG), and US Indices."
        ),
        EconomicEvent(
            id = "sess_ny",
            timeUtc = "13:30 – 20:00 UTC",
            currency = "USD / Equities",
            flag = "🇺🇸 📊",
            title = "New York Equities & Macro Session",
            impact = "HIGH",
            note = "US Cash Equities (AAPL, NVDA, TSLA) & S&P 500 / NASDAQ 100 active hours."
        ),
        EconomicEvent(
            id = "sess_crypto",
            timeUtc = "24/7 Continuous",
            currency = "BTC / ETH / SOL",
            flag = "₿ 🌐",
            title = "Global Crypto Liquidity Feed",
            impact = "MEDIUM",
            note = "Continuous 24/7 verified Coinbase Exchange orderbook & candle stream."
        )
    )

    private fun aggregateCandles(candles: List<Candle>, groupSize: Int): List<Candle> {
        if (candles.isEmpty() || groupSize <= 1) return candles
        val result = mutableListOf<Candle>()
        var i = 0
        while (i + groupSize <= candles.size) {
            val chunk = candles.subList(i, i + groupSize)
            result.add(
                Candle(
                    timestampMs = chunk.last().timestampMs,
                    open = chunk.first().open,
                    high = chunk.maxOf { it.high },
                    low = chunk.minOf { it.low },
                    close = chunk.last().close,
                    volume = chunk.sumOf { it.volume }
                )
            )
            i += groupSize
        }
        return result
    }

    private fun parseRssXml(xml: String): List<MarketNewsItem> {
        val list = mutableListOf<MarketNewsItem>()
        val parser = Xml.newPullParser()
        parser.setInput(StringReader(xml))
        var eventType = parser.eventType
        var insideItem = false
        var title = ""
        var pubDate = ""
        var currentTag = ""

        while (eventType != XmlPullParser.END_DOCUMENT && list.size < 12) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name.orEmpty()
                    if (currentTag == "item") {
                        insideItem = true
                        title = ""
                        pubDate = ""
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideItem) {
                        when (currentTag) {
                            "title" -> title += parser.text
                            "pubDate" -> pubDate += parser.text
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "item" && insideItem) {
                        if (title.isNotBlank()) {
                            list.add(
                                MarketNewsItem(
                                    id = "news_${list.size}",
                                    title = title.trim(),
                                    source = "Yahoo Finance RSS",
                                    publishedAt = pubDate.trim().take(22),
                                    category = "Markets"
                                )
                            )
                        }
                        insideItem = false
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return list
    }
}
