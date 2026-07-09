package com.anitrack.app.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

/**
 * AniList's public GraphQL API (https://anilist.co/graphiql). No API key required for
 * read-only queries against public data.
 */
interface AniListApi {

    @POST("graphql")
    suspend fun search(@Body request: SearchRequest): MediaPage

    @POST("graphql")
    suspend fun trending(@Body request: SearchRequest): MediaPage

    @POST("graphql")
    suspend fun seasonal(@Body request: SearchRequest): MediaPage

    @POST("graphql")
    suspend fun details(@Body request: DetailsRequest): SingleMedia

    companion object {
        const val BASE_URL = "https://graphql.anilist.co/"

        val SEARCH_QUERY = """
            query (${'$'}search: String, ${'$'}page: Int, ${'$'}perPage: Int) {
              Page(page: ${'$'}page, perPage: ${'$'}perPage) {
                media(search: ${'$'}search, type: ANIME) {
                  ${MEDIA_FIELDS}
                }
              }
            }
        """.trimIndent()

        val TRENDING_QUERY = """
            query (${'$'}page: Int, ${'$'}perPage: Int, ${'$'}sort: [MediaSort]) {
              Page(page: ${'$'}page, perPage: ${'$'}perPage) {
                media(type: ANIME, sort: ${'$'}sort) {
                  ${MEDIA_FIELDS}
                }
              }
            }
        """.trimIndent()

        val SEASONAL_QUERY = """
            query (${'$'}page: Int, ${'$'}perPage: Int, ${'$'}season: MediaSeason, ${'$'}seasonYear: Int, ${'$'}sort: [MediaSort]) {
              Page(page: ${'$'}page, perPage: ${'$'}perPage) {
                media(type: ANIME, season: ${'$'}season, seasonYear: ${'$'}seasonYear, sort: ${'$'}sort) {
                  ${MEDIA_FIELDS}
                }
              }
            }
        """.trimIndent()

        val DETAILS_QUERY = """
            query (${'$'}id: Int) {
              Media(id: ${'$'}id, type: ANIME) {
                ${MEDIA_FIELDS}
              }
            }
        """.trimIndent()

        private val MEDIA_FIELDS = """
            id
            title { romaji english }
            coverImage { large extraLarge }
            bannerImage
            description(asHtml: false)
            episodes
            averageScore
            genres
            status
            season
            seasonYear
            format
        """.trimIndent()
    }
}
