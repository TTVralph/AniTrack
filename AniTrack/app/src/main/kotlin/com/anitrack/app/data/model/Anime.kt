package com.anitrack.app.data.model

/**
 * Domain model for an anime entry, mapped from AniList's GraphQL response.
 */
data class Anime(
    val id: Int,
    val titleRomaji: String,
    val titleEnglish: String?,
    val coverImageUrl: String?,
    val bannerImageUrl: String?,
    val description: String?,
    val episodes: Int?,
    val averageScore: Int?,
    val genres: List<String>,
    val status: String?,
    val season: String?,
    val seasonYear: Int?,
    val format: String?
) {
    val displayTitle: String get() = titleEnglish ?: titleRomaji
}
