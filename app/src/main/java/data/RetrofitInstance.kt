/* [ ABOUT ]

- Works with NewsAPI
- Handles HTTP requests, XML parsing, and returning a kt object when getFeed() is called

*/

package data

import retrofit2.Retrofit
import retrofit2.converter.simplexml.SimpleXmlConverterFactory

object RetrofitInstance {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://www.philstar.com/rss/")
        .addConverterFactory(SimpleXmlConverterFactory.create())    // converts XML into Kotlin object
        .build()

    val api: NewsApi = retrofit.create(NewsApi::class.java)
}