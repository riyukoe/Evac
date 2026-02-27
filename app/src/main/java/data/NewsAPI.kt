/* [ ABOUT ]

- Declares the news API
- Returns an 'RssFeed' object
- Fetch RSS feed from Philstar

*/

package data

import retrofit2.http.GET

interface NewsApi {
    @GET("nation")
    suspend fun getFeed(): RssFeed
}