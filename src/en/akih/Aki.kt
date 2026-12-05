package eu.kanade.tachiyomi.animeextension.en.akih

import eu.kanade.tachiyomi.animesource.model.SAnime
import eu.kanade.tachiyomi.animesource.model.SEpisode
import eu.kanade.tachiyomi.animesource.model.Video
import eu.kanade.tachiyomi.animesource.online.ParsedAnimeHttpSource
import eu.kanade.tachiyomi.network.GET
import okhttp3.Request
import okhttp3.Response
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

class Aki : ParsedAnimeHttpSource() {

    override val name = "Aki-H"
    override val baseUrl = "https://aki-h.com"
    override val lang = "en"
    override val supportsLatest = true

    // ---- browse lists ----
    override fun popularAnimeRequest(page: Int): Request =
        GET("$baseUrl/popular/page/$page/", headers)

    override fun popularAnimeSelector(): String = "div.video-item"        // EDIT
    override fun popularAnimeNextPageSelector(): String? = "a.next"       // EDIT
    override fun popularAnimeFromElement(element: Element): SAnime = SAnime.create().apply {
        setUrlWithoutDomain(element.selectFirst("a")!!.attr("href"))      // EDIT
        title = element.selectFirst("h3")!!.text()                        // EDIT
        thumbnail_url = element.selectFirst("img")!!.attr("src")          // EDIT
    }

    override fun latestUpdatesRequest(page: Int): Request =
        GET("$baseUrl/latest/page/$page/", headers)

    override fun latestUpdatesSelector(): String = "div.video-item"       // EDIT
    override fun latestUpdatesNextPageSelector(): String? = "a.next"      // EDIT
    override fun latestUpdatesFromElement(element: Element): SAnime = popularAnimeFromElement(element)

    override fun searchAnimeRequest(page: Int, query: String, filters: Any): Request =
        GET("$baseUrl/search/?q=$query&page=$page", headers)

    override fun searchAnimeSelector(): String = "div.video-item"         // EDIT
    override fun searchAnimeNextPageSelector(): String? = "a.next"        // EDIT
    override fun searchAnimeFromElement(element: Element): SAnime = popularAnimeFromElement(element)

    // ---- details ----
    override fun animeDetailsRequest(anime: SAnime): Request = GET(baseUrl + anime.url, headers)
    override fun animeDetailsParse(document: Document): SAnime = SAnime.create().apply {
        title = document.selectFirst("h1")!!.text()                       // EDIT
        description = document.selectFirst("div.description")?.text()     // EDIT
        thumbnail_url = document.selectFirst("img.cover")?.attr("src")    // EDIT
    }

    // ---- episode list ----
    override fun episodeListRequest(anime: SAnime): Request = GET(baseUrl + anime.url, headers)
    override fun episodeListSelector(): String = "div.episode a"           // EDIT
    override fun episodeListNextPageSelector(): String? = null
    override fun episodeFromElement(element: Element): SEpisode = SEpisode.create().apply {
        setUrlWithoutDomain(element.attr("href"))
        name = element.text()                                             // EDIT
        episode_number = 1f
    }

    // ---- video ----
    override fun videoListRequest(episode: SEpisode): Request = GET(baseUrl + episode.url, headers)
    override fun videoListParse(response: Response): List<Video> {
        val doc = response.asJsoup()
        return doc.select("iframe").mapNotNull { frame ->
            val url = frame.attr("src")                                   // EDIT
            Video(url, "Aki-H", headers)
        }
    }
}
