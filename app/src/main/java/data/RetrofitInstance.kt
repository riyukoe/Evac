package data

import retrofit2.Retrofit
import retrofit2.converter.simplexml.SimpleXmlConverterFactory

object RetrofitInstance {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://www.philstar.com/rss/")
        .addConverterFactory(SimpleXmlConverterFactory.create())
        .build()

    val api: NewsApi = retrofit.create(NewsApi::class.java)
}