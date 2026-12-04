package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiFootballService {
    @GET("fixtures")
    suspend fun getFixtures(
        @Header("x-apisports-key") apiKey: String,
        @Query("date") date: String? = null,
        @Query("live") live: String? = null,
        @Query("league") leagueId: Int? = null,
        @Query("season") season: Int? = null
    ): Response<ApiFootballFixturesResponse>

    @GET("fixtures/statistics")
    suspend fun getFixtureStatistics(
        @Header("x-apisports-key") apiKey: String,
        @Query("fixture") fixtureId: Long
    ): Response<ApiFootballStatsResponse>

    @GET("injuries")
    suspend fun getInjuries(
        @Header("x-apisports-key") apiKey: String,
        @Query("fixture") fixtureId: Long
    ): Response<ApiFootballInjuriesResponse>
}

@JsonClass(generateAdapter = true)
data class ApiFootballFixturesResponse(
    val response: List<ApiFootballFixtureItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ApiFootballFixtureItemDto(
    val fixture: ApiFootballFixtureMetaDto,
    val league: ApiFootballLeagueDto,
    val teams: ApiFootballTeamsDto,
    val goals: ApiFootballGoalsDto? = null
)

@JsonClass(generateAdapter = true)
data class ApiFootballFixtureMetaDto(
    val id: Long,
    val date: String,
    val timestamp: Long,
    val status: ApiFootballStatusDto
)

@JsonClass(generateAdapter = true)
data class ApiFootballStatusDto(
    val short: String,
    val elapsed: Int? = null
)

@JsonClass(generateAdapter = true)
data class ApiFootballLeagueDto(
    val id: Int,
    val name: String,
    val country: String
)

@JsonClass(generateAdapter = true)
data class ApiFootballTeamsDto(
    val home: ApiFootballTeamDto,
    val away: ApiFootballTeamDto
)

@JsonClass(generateAdapter = true)
data class ApiFootballTeamDto(
    val id: Long,
    val name: String,
    val logo: String? = null
)

@JsonClass(generateAdapter = true)
data class ApiFootballGoalsDto(
    val home: Int? = null,
    val away: Int? = null
)

@JsonClass(generateAdapter = true)
data class ApiFootballStatsResponse(
    val response: List<ApiFootballTeamStatGroupDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ApiFootballTeamStatGroupDto(
    val team: ApiFootballTeamDto,
    val statistics: List<ApiFootballStatValueDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ApiFootballStatValueDto(
    val type: String,
    val value: String? = null
)

@JsonClass(generateAdapter = true)
data class ApiFootballInjuriesResponse(
    val response: List<ApiFootballInjuryItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ApiFootballInjuryItemDto(
    val player: ApiFootballPlayerRefDto,
    val team: ApiFootballTeamDto
)

@JsonClass(generateAdapter = true)
data class ApiFootballPlayerRefDto(
    val id: Long,
    val name: String,
    val type: String? = null,
    val reason: String? = null
)
