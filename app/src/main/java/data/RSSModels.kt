/* [ ABOUT ]

- Maps RSS XML Structure into Kotlin data classes
- SimpleXmlConverterFactory from RetrofitInstance will parse XML into these classes
- Example:  <rss> -> RssFeed
            <channel> -> Channel
            <item> -> RssItem

*/

package data

import org.simpleframework.xml.*

@Root(name = "rss", strict = false)
data class RssFeed(
    @field:Element(name = "channel")
    var channel: Channel? = null
)

@Root(name = "channel", strict = false)
data class Channel(
    @field:ElementList(name = "item", inline = true)
    var items: List<RssItem>? = null
)

@Root(name = "item", strict = false)
data class RssItem(
    @field:Element(name = "title", required = false)
    var title: String? = null,

    @field:Element(name = "link", required = false)
    var link: String? = null,

    @field:Element(name = "description", required = false)
    var description: String? = null,

    @field:Element(name = "pubDate", required = false)
    var pubDate: String? = null
)