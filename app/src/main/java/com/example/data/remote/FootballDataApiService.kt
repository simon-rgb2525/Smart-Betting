package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface FootballDataApiService {
    @GET("matches")
    suspend fun getMatches(
        @Header("X-Auth-Token") apiKey: String,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
        @Query("status") status: String? = null
    ): Response<FootballDataMatchesResponse>

    @GET("competitions/{code}/standings")
    suspend fun getStandings(
        @Header("X-Auth-Token") apiKey: String,
        @Path("code") competitionCode: String
    ): Response<FootballDataStandingsResponse>
}

@JsonClass(generateAdapter = true)
data class FootballDataMatchesResponse(
    val matches: List<FootballDataMatchDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FootballDataMatchDto(
    val id: Long,
    val utcDate: String,
    val status: String,
    val competition: FootballDataCompetitionDto? = null,
    val homeTeam: FootballDataTeamDto,
    val awayTeam: FootballDataTeamDto,
    val score: FootballDataScoreDto? = null
)

@JsonClass(generateAdapter = true)
data class FootballDataCompetitionDto(
    val id: Long? = null,
    val name: String = "",
    val code: String = "",
    val area: FootballDataAreaDto? = null
)

@JsonClass(generateAdapter = true)
data class FootballDataAreaDto(
    val name: String = ""
)

@JsonClass(generateAdapter = true)
data class FootballDataTeamDto(
    val id: Long,
    val name: String,
    val shortName: String? = null,
    val tla: String? = null,
    val crest: String? = null
)

@JsonClass(generateAdapter = true)
data class FootballDataScoreDto(
    val fullTime: FootballDataScoreDetailDto? = null,
    val halfTime: FootballDataScoreDetailDto? = null
)

@JsonClass(generateAdapter = true)
data class FootballDataScoreDetailDto(
    val home: Int? = null,
    val away: Int? = null
)

@JsonClass(generateAdapter = true)
data class FootballDataStandingsResponse(
    val standings: List<FootballDataStandingGroupDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FootballDataStandingGroupDto(
    val type: String = "",
    val table: List<FootballDataTableRowDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FootballDataTableRowDto(
    val position: Int,
    val team: FootballDataTeamDto,
    val playedGames: Int,
    val won: Int,
    val draw: Int,
    val lost: Int,
    val points: Int,
    val goalsFor: Int,
    val goalsAgainst: Int
)
