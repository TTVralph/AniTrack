package com.anitrack.app.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class SearchVariables(
    val search: String? = null,
    val page: Int = 1,
    val perPage: Int = 20,
    val sort: List<String>? = null,
    val season: String? = null,
    val seasonYear: Int? = null
)

@Serializable
data class SearchRequest(
    val query: String,
    val variables: SearchVariables
)

@Serializable
data class DetailsVariables(
    val id: Int
)

@Serializable
data class DetailsRequest(
    val query: String,
    val variables: DetailsVariables
)

@Serializable
data class MediaPage(
    val Page: PageData? = null
)

@Serializable
data class SingleMedia(
    val Media: MediaDto? = null
)

@Serializable
data class PageData(
    val media: List<MediaDto> = emptyList()
)

@Serializable
data class MediaDto(
    val id: Int,
    val title: TitleDto,
    val coverImage: CoverImageDto? = null,
    val bannerImage: String? = null,
    val description: String? = null,
    val episodes: Int? = null,
    val averageScore: Int? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val season: String? = null,
    val seasonYear: Int? = null,
    val format: String? = null
)

@Serializable
data class TitleDto(
    val romaji: String? = null,
    val english: String? = null
)

@Serializable
data class CoverImageDto(
    val large: String? = null,
    val extraLarge: String? = null
)
