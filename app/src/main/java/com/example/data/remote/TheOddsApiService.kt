package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TheOddsApiService {
    @GET("sports/{sport}/odds")
    suspend fun getOdds(
        @Path("sport") sportKey: String = "soccer_epl",
        @Query("apiKey") apiKey: String,
        @Query("regions") regions: String = "eu,uk",
        @Query("markets") markets: String = "h2h,totals",
        @Query("oddsFormat") oddsFormat: String = "decimal"
    ): Response<List<TheOddsEventDto>>
}

@JsonClass(generateAdapter = true)
data class TheOddsEventDto(
    val id: String,
    @Json(name = "sport_key") val sportKey: String,
    @Json(name = "sport_title") val sportTitle: String,
    @Json(name = "commence_time") val commenceTime: String,
    @Json(name = "home_team") val homeTeam: String,
    @Json(name = "away_team") val awayTeam: String,
    val bookmakers: List<TheOddsBookmakerDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TheOddsBookmakerDto(
    val key: String,
    val title: String,
    @Json(name = "last_update") val lastUpdate: String,
    val markets: List<TheOddsMarketDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TheOddsMarketDto(
    val key: String,
    val outcomes: List<TheOddsOutcomeDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TheOddsOutcomeDto(
    val name: String,
    val price: Double,
    val point: Double? = null
)
