package com.anitrack.app.data.repository

import com.anitrack.app.data.model.Anime
import com.anitrack.app.data.remote.AniListApi
import com.anitrack.app.data.remote.DetailsRequest
import com.anitrack.app.data.remote.DetailsVariables
import com.anitrack.app.data.remote.MediaDto
import com.anitrack.app.data.remote.SearchRequest
import com.anitrack.app.data.remote.SearchVariables
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AniListRepository @Inject constructor(
    private val api: AniListApi
) {
    suspend fun search(query: String, page: Int = 1): List<Anime> {
        val response = api.search(
            SearchRequest(
                query = AniListApi.SEARCH_QUERY,
                variables = SearchVariables(search = query, page = page, perPage = 20)
            )
        )
        return response.Page?.media.orEmpty().map { it.toAnime() }
    }

    suspend fun trending(page: Int = 1): List<Anime> {
        val response = api.trending(
            SearchRequest(
                query = AniListApi.TRENDING_QUERY,
                variables = SearchVariables(page = page, perPage = 20, sort = listOf("TRENDING_DESC"))
            )
        )
        return response.Page?.media.orEmpty().map { it.toAnime() }
    }

    suspend fun topRated(page: Int = 1): List<Anime> {
        val response = api.trending(
            SearchRequest(
                query = AniListApi.TRENDING_QUERY,
                variables = SearchVariables(page = page, perPage = 20, sort = listOf("SCORE_DESC"))
            )
        )
        return response.Page?.media.orEmpty().map { it.toAnime() }
    }

    suspend fun seasonal(season: String, year: Int, page: Int = 1): List<Anime> {
        val response = api.seasonal(
            SearchRequest(
                query = AniListApi.SEASONAL_QUERY,
                variables = SearchVariables(
                    page = page,
                    perPage = 20,
                    season = season,
                    seasonYear = year,
                    sort = listOf("POPULARITY_DESC")
                )
            )
        )
        return response.Page?.media.orEmpty().map { it.toAnime() }
    }

    suspend fun details(id: Int): Anime? {
        val response = api.details(
            DetailsRequest(query = AniListApi.DETAILS_QUERY, variables = DetailsVariables(id = id))
        )
        return response.Media?.toAnime()
    }

    private fun MediaDto.toAnime() = Anime(
        id = id,
        titleRomaji = title.romaji ?: "Untitled",
        titleEnglish = title.english,
        coverImageUrl = coverImage?.extraLarge ?: coverImage?.large,
        bannerImageUrl = bannerImage,
        description = description,
        episodes = episodes,
        averageScore = averageScore,
        genres = genres,
        status = status,
        season = season,
        seasonYear = seasonYear,
        format = format
    )
}
