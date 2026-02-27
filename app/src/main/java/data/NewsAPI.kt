package data

import retrofit2.http.GET

interface NewsApi {
    @GET("nation")
    suspend fun getFeed(): RssFeed
}