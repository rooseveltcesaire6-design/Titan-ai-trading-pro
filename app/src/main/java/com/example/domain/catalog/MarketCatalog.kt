package com.example.domain.catalog

import com.example.domain.model.MarketCategory
import com.example.domain.model.MarketInstrument

object MarketCatalog {

    // 10 REQUIRED POCKET OPTION OTC INSTRUMENTS
    val requiredOtcMarkets: List<MarketInstrument> = listOf(
        MarketInstrument(
            id = "otc_aud_cad",
            displayName = "AUD/CAD OTC",
            symbolCode = "AUD/CAD",
            category = MarketCategory.OTC,
            flags = "🇦🇺 🇨🇦",
            isOtc = true,
            yahooSymbol = "AUDCAD=X",
            frankfurterBase = "AUD",
            frankfurterQuote = "CAD",
            priceDecimals = 5
        ),
        MarketInstrument(
            id = "otc_aud_chf",
            displayName = "AUD/CHF OTC",
            symbolCode = "AUD/CHF",
            category = MarketCategory.OTC,
            flags = "🇦🇺 🇨🇭",
            isOtc = true,
            yahooSymbol = "AUDCHF=X",
            frankfurterBase = "AUD",
            frankfurterQuote = "CHF",
            priceDecimals = 5
        ),
        MarketInstrument(
            id = "otc_aud_usd",
            displayName = "AUD/USD OTC",
            symbolCode = "AUD/USD",
            category = MarketCategory.OTC,
            flags = "🇦🇺 🇺🇸",
            isOtc = true,
            yahooSymbol = "AUDUSD=X",
            frankfurterBase = "AUD",
            frankfurterQuote = "USD",
            priceDecimals = 5
        ),
        MarketInstrument(
            id = "otc_cad_chf",
            displayName = "CAD/CHF OTC",
            symbolCode = "CAD/CHF",
            category = MarketCategory.OTC,
            flags = "🇨🇦 🇨🇭",
            isOtc = true,
            yahooSymbol = "CADCHF=X",
            frankfurterBase = "CAD",
            frankfurterQuote = "CHF",
            priceDecimals = 5
        ),
        MarketInstrument(
            id = "otc_cad_jpy",
            displayName = "CAD/JPY OTC",
            symbolCode = "CAD/JPY",
            category = MarketCategory.OTC,
            flags = "🇨🇦 🇯🇵",
            isOtc = true,
            yahooSymbol = "CADJPY=X",
            frankfurterBase = "CAD",
            frankfurterQuote = "JPY",
            priceDecimals = 3
        ),
        MarketInstrument(
            id = "otc_eur_jpy",
            displayName = "EUR/JPY OTC",
            symbolCode = "EUR/JPY",
            category = MarketCategory.OTC,
            flags = "🇪🇺 🇯🇵",
            isOtc = true,
            yahooSymbol = "EURJPY=X",
            frankfurterBase = "EUR",
            frankfurterQuote = "JPY",
            priceDecimals = 3
        ),
        MarketInstrument(
            id = "otc_eur_usd",
            displayName = "EUR/USD OTC",
            symbolCode = "EUR/USD",
            category = MarketCategory.OTC,
            flags = "🇪🇺 🇺🇸",
            isOtc = true,
            yahooSymbol = "EURUSD=X",
            frankfurterBase = "EUR",
            frankfurterQuote = "USD",
            priceDecimals = 5
        ),
        MarketInstrument(
            id = "otc_gbp_usd",
            displayName = "GBP/USD OTC",
            symbolCode = "GBP/USD",
            category = MarketCategory.OTC,
            flags = "🇬🇧 🇺🇸",
            isOtc = true,
            yahooSymbol = "GBPUSD=X",
            frankfurterBase = "GBP",
            frankfurterQuote = "USD",
            priceDecimals = 5
        ),
        MarketInstrument(
            id = "otc_sar_cny",
            displayName = "SAR/CNY OTC",
            symbolCode = "SAR/CNY",
            category = MarketCategory.OTC,
            flags = "🇸🇦 🇨🇳",
            isOtc = true,
            yahooSymbol = "SARCNY=X",
            priceDecimals = 4
        ),
        MarketInstrument(
            id = "otc_uah_usd",
            displayName = "UAH/USD OTC",
            symbolCode = "UAH/USD",
            category = MarketCategory.OTC,
            flags = "🇺🇦 🇺🇸",
            isOtc = true,
            yahooSymbol = "UAHUSD=X",
            priceDecimals = 5
        )
    )

    val forexMarkets: List<MarketInstrument> = listOf(
        MarketInstrument(
            id = "fx_eur_usd",
            displayName = "EUR/USD",
            symbolCode = "EUR/USD",
            category = MarketCategory.FOREX,
            flags = "🇪🇺 🇺🇸",
            isOtc = false,
            yahooSymbol = "EURUSD=X",
            frankfurterBase = "EUR",
            frankfurterQuote = "USD",
            priceDecimals = 5
        ),
        MarketInstrument(
            id = "fx_gbp_usd",
            displayName = "GBP/USD",
            symbolCode = "GBP/USD",
            category = MarketCategory.FOREX,
            flags = "🇬🇧 🇺🇸",
            isOtc = false,
            yahooSymbol = "GBPUSD=X",
            frankfurterBase = "GBP",
            frankfurterQuote = "USD",
            priceDecimals = 5
        ),
        MarketInstrument(
            id = "fx_usd_jpy",
            displayName = "USD/JPY",
            symbolCode = "USD/JPY",
            category = MarketCategory.FOREX,
            flags = "🇺🇸 🇯🇵",
            isOtc = false,
            yahooSymbol = "USDJPY=X",
            frankfurterBase = "USD",
            frankfurterQuote = "JPY",
            priceDecimals = 3
        ),
        MarketInstrument(
            id = "fx_usd_chf",
            displayName = "USD/CHF",
            symbolCode = "USD/CHF",
            category = MarketCategory.FOREX,
            flags = "🇺🇸 🇨🇭",
            isOtc = false,
            yahooSymbol = "USDCHF=X",
            frankfurterBase = "USD",
            frankfurterQuote = "CHF",
            priceDecimals = 5
        )
    )

    val cryptoMarkets: List<MarketInstrument> = listOf(
        MarketInstrument(
            id = "crypto_btc_usd",
            displayName = "BTC/USD",
            symbolCode = "BTC-USD",
            category = MarketCategory.CRYPTO,
            flags = "₿ 🇺🇸",
            isOtc = false,
            yahooSymbol = "BTC-USD",
            coinbaseProduct = "BTC-USD",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "crypto_eth_usd",
            displayName = "ETH/USD",
            symbolCode = "ETH-USD",
            category = MarketCategory.CRYPTO,
            flags = "Ξ 🇺🇸",
            isOtc = false,
            yahooSymbol = "ETH-USD",
            coinbaseProduct = "ETH-USD",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "crypto_sol_usd",
            displayName = "SOL/USD",
            symbolCode = "SOL-USD",
            category = MarketCategory.CRYPTO,
            flags = "◎ 🇺🇸",
            isOtc = false,
            yahooSymbol = "SOL-USD",
            coinbaseProduct = "SOL-USD",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "crypto_xrp_usd",
            displayName = "XRP/USD",
            symbolCode = "XRP-USD",
            category = MarketCategory.CRYPTO,
            flags = "✕ 🇺🇸",
            isOtc = false,
            yahooSymbol = "XRP-USD",
            coinbaseProduct = "XRP-USD",
            priceDecimals = 4
        )
    )

    val commodityAndMetalMarkets: List<MarketInstrument> = listOf(
        MarketInstrument(
            id = "metal_gold",
            displayName = "XAU/USD (Gold)",
            symbolCode = "GC=F",
            category = MarketCategory.GOLD,
            flags = "🥇 🇺🇸",
            isOtc = false,
            yahooSymbol = "GC=F",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "metal_silver",
            displayName = "XAG/USD (Silver)",
            symbolCode = "SI=F",
            category = MarketCategory.SILVER,
            flags = "🥈 🇺🇸",
            isOtc = false,
            yahooSymbol = "SI=F",
            priceDecimals = 3
        ),
        MarketInstrument(
            id = "comm_wti_oil",
            displayName = "WTI Crude Oil",
            symbolCode = "CL=F",
            category = MarketCategory.COMMODITIES,
            flags = "🛢️ 🇺🇸",
            isOtc = false,
            yahooSymbol = "CL=F",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "comm_nat_gas",
            displayName = "Natural Gas",
            symbolCode = "NG=F",
            category = MarketCategory.COMMODITIES,
            flags = "🔥 🇺🇸",
            isOtc = false,
            yahooSymbol = "NG=F",
            priceDecimals = 3
        )
    )

    val stockAndIndexMarkets: List<MarketInstrument> = listOf(
        MarketInstrument(
            id = "idx_sp500",
            displayName = "S&P 500",
            symbolCode = "US500",
            category = MarketCategory.INDICES,
            flags = "🇺🇸 📊",
            isOtc = false,
            yahooSymbol = "^GSPC",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "idx_nasdaq",
            displayName = "NASDAQ 100",
            symbolCode = "US100",
            category = MarketCategory.INDICES,
            flags = "🇺🇸 📈",
            isOtc = false,
            yahooSymbol = "^IXIC",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "idx_dax",
            displayName = "DAX 40",
            symbolCode = "DE40",
            category = MarketCategory.INDICES,
            flags = "🇩🇪 📊",
            isOtc = false,
            yahooSymbol = "^GDAXI",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "stk_aapl",
            displayName = "Apple Inc.",
            symbolCode = "AAPL",
            category = MarketCategory.STOCKS,
            flags = "🇺🇸 🍎",
            isOtc = false,
            yahooSymbol = "AAPL",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "stk_nvda",
            displayName = "NVIDIA Corp.",
            symbolCode = "NVDA",
            category = MarketCategory.STOCKS,
            flags = "🇺🇸 ⚡",
            isOtc = false,
            yahooSymbol = "NVDA",
            priceDecimals = 2
        ),
        MarketInstrument(
            id = "stk_tsla",
            displayName = "Tesla Inc.",
            symbolCode = "TSLA",
            category = MarketCategory.STOCKS,
            flags = "🇺🇸 🔋",
            isOtc = false,
            yahooSymbol = "TSLA",
            priceDecimals = 2
        )
    )

    val allMarkets: List<MarketInstrument> =
        requiredOtcMarkets + forexMarkets + cryptoMarkets + commodityAndMetalMarkets + stockAndIndexMarkets

    fun findById(id: String): MarketInstrument? = allMarkets.firstOrNull { it.id == id }
}
