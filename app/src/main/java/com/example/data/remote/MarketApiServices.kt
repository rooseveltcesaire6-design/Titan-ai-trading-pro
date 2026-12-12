package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class YahooChartResponse(
    @Json(name = "chart") val chart: YahooChartBody? = null
)

@JsonClass(generateAdapter = true)
data class YahooChartBody(
    @Json(name = "result") val result: List<YahooChartResult>? = null,
    @Json(name = "error") val error: YahooError? = null
)

@JsonClass(generateAdapter = true)
data class YahooError(
    @Json(name = "code") val code: String? = null,
    @Json(name = "description") val description: String? = null
)

@JsonClass(generateAdapter = true)
data class YahooChartResult(
    @Json(name = "meta") val meta: YahooMeta? = null,
    @Json(name = "timestamp") val timestamp: List<Long>? = null,
    @Json(name = "indicators") val indicators: YahooIndicators? = null
)

@JsonClass(generateAdapter = true)
data class YahooMeta(
    @Json(name = "symbol") val symbol: String? = null,
    @Json(name = "regularMarketPrice") val regularMarketPrice: Double? = null,
    @Json(name = "chartPreviousClose") val chartPreviousClose: Double? = null,
    @Json(name = "previousClose") val previousClose: Double? = null
)

@JsonClass(generateAdapter = true)
data class YahooIndicators(
    @Json(name = "quote") val quote: List<YahooQuote>? = null
)

@JsonClass(generateAdapter = true)
data class YahooQuote(
    @Json(name = "open") val open: List<Double?>? = null,
    @Json(name = "high") val high: List<Double?>? = null,
    @Json(name = "low") val low: List<Double?>? = null,
    @Json(name = "close") val close: List<Double?>? = null,
    @Json(name = "volume") val volume: List<Double?>? = null
)

@JsonClass(generateAdapter = true)
data class FrankfurterLatestResponse(
    @Json(name = "base") val base: String? = null,
    @Json(name = "date") val date: String? = null,
    @Json(name = "rates") val rates: Map<String, Double>? = null
)

interface YahooFinanceApi {
    @GET("v8/finance/chart/{symbol}")
    suspend fun getChart(
        @Path("symbol") symbol: String,
        @Query("interval") interval: String,
        @Query("range") range: String
    ): YahooChartResponse
}

interface CoinbasePublicApi {
    @GET("products/{productId}/candles")
    suspend fun getCandles(
        @Path("productId") productId: String,
        @Query("granularity") granularitySeconds: Int
    ): List<List<Double>>
}

interface FrankfurterApi {
    @GET("v1/latest")
    suspend fun getLatestRate(
        @Query("base") base: String,
        @Query("symbols") symbols: String
    ): FrankfurterLatestResponse
}

interface RssFeedApi {
    @GET
    suspend fun fetchFeed(@retrofit2.http.Url url: String): ResponseBody
}
