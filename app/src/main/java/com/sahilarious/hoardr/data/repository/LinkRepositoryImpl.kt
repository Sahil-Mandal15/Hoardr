package com.sahilarious.hoardr.data.repository

import android.util.Log
import com.sahilarious.hoardr.BuildConfig
import com.sahilarious.hoardr.app.core.Status
import com.sahilarious.hoardr.data.db.HoardrDao
import com.sahilarious.hoardr.data.mappers.toDomain
import com.sahilarious.hoardr.data.mappers.toEntity
import com.sahilarious.hoardr.di.ScraperClient
import com.sahilarious.hoardr.domain.model.LinkModel
import com.sahilarious.hoardr.domain.repository.LinkRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.jsoup.Jsoup
import java.io.IOException
import java.net.URLEncoder
import javax.inject.Inject
import kotlin.coroutines.resume

class LinkRepositoryImpl @Inject constructor(
    private val hoardrDao: HoardrDao,
    @ScraperClient private val client: OkHttpClient,
) : LinkRepository {

    override fun getAllLinks(): Flow<List<LinkModel>> = hoardrDao.getAllLinks().map { entityList ->
        entityList.map { it.toDomain() }
    }

    override fun getUnreadLinks(): Flow<List<LinkModel>> =
        hoardrDao.getUnreadLinks().map { entityList ->
            entityList.map { it.toDomain() }
        }

    override fun getPriorityLinks(): Flow<List<LinkModel>> =
        hoardrDao.getPriorityLinks().map { entityList ->
            entityList.map { it.toDomain() }
        }

    override suspend fun getLinkById(id: Long): LinkModel? {
        return  hoardrDao.getLinkById(id)?.toDomain()
    }

    private suspend fun saveLink(link: LinkModel): Long {
        return hoardrDao.insertLink(link.toEntity())
    }

    override suspend fun addLink(link: LinkModel) {
        val extractedUrl = extractUrl(link.url)
        if (!extractedUrl.isNullOrBlank()) {
            val linkToSave = link.copy(url = extractedUrl)
            val savedId = saveLink(linkToSave)
            performEnhancement(linkToSave.copy(id = savedId))
        } else {
            saveLink(link.copy(url = null, status = Status.PROCESSED))
        }
    }

    override suspend fun importLinks(links: List<LinkModel>) {
        hoardrDao.insertLinks(links.map { it.toEntity() })
    }

    private fun extractUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val trimmed = text.trim()
        val urlRegex =
            Regex("""(?i)\b(?:https?://|www\.)[^\s<>"'()]+\b|\b[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}(?:/[^\s<>"'()]*)?\b""")
        val match = urlRegex.find(trimmed)?.value
        if (match != null) {
            return if (!match.startsWith("http://") && !match.startsWith("https://")) {
                "https://$match"
            } else {
                match
            }
        }
        return null
    }

    override suspend fun deleteLink(id: Long) {
        hoardrDao.deleteLinkById(id)
    }

    override suspend fun clearReadLinks() {
        hoardrDao.clearReadLinks()
    }

    override suspend fun updateReadStatus(id: Long, isRead: Boolean) {
        hoardrDao.updateReadStatus(id, isRead)
    }

    override suspend fun updatePriority(id: Long, isPriority: Boolean) {
        hoardrDao.updatePriority(id, isPriority)
    }

    override suspend fun updateCategory(id: Long, category: String) {
        hoardrDao.updateCategory(id, category)
    }

    override suspend fun performEnhancement(link: LinkModel) {
        val rawUrl = link.url ?: return
        val sanitizedUrl = rawUrl.trim().split(Regex("\\s+")).firstOrNull() ?: return

        withContext(Dispatchers.IO) {
            try {
                Log.d("LinkRepository", "Fetching page content for: $sanitizedUrl")
                val html = fetchHtml(sanitizedUrl)

                if (html != null) {
                    val document = Jsoup.parse(html, sanitizedUrl)
                    val ogTitle = document.select("meta[property=og:title]").attr("content")
                    val title = if (ogTitle.isNotBlank()) {
                        ogTitle
                    } else {
                        val twitterTitle =
                            document.select("meta[name=twitter:title]").attr("content")
                        if (twitterTitle.isNotBlank()) twitterTitle else document.title()
                    }

                    val ogImage = document.select("meta[property=og:image]").attr("abs:content")
                    val imageUrl = if (ogImage.isNotBlank()) {
                        ogImage
                    } else {
                        val rawOgImage = document.select("meta[property=og:image]").attr("content")
                        if (rawOgImage.isNotBlank()) {
                            rawOgImage
                        } else {
                            val twitterImg =
                                document.select("meta[name=twitter:image]").attr("abs:content")
                            if (twitterImg.isNotBlank()) twitterImg else document.select("meta[name=twitter:image]")
                                .attr("content")
                        }
                    }.ifBlank { null }

                    val ogDesc = document.select("meta[property=og:description]").attr("content")
                    val twitterDesc =
                        document.select("meta[name=twitter:description]").attr("content")
                    val metaDesc = document.select("meta[name=description]").attr("content")
                    val pSnippet =
                        document.select("p").map { it.text().trim() }.firstOrNull { it.length > 20 }

                    val description = when {
                        ogDesc.isNotBlank() -> ogDesc
                        twitterDesc.isNotBlank() -> twitterDesc
                        metaDesc.isNotBlank() -> metaDesc
                        !pSnippet.isNullOrBlank() -> pSnippet
                        else -> null
                    }

                    val titleToSave =
                        if (!link.title.isNullOrBlank()) link.title else title.ifBlank { null }
                    val descriptionToSave =
                        if (!link.description.isNullOrBlank()) link.description else description

                    withContext(NonCancellable) {
                        if (!titleToSave.isNullOrEmpty()) {
                            Log.d(
                                "LinkRepository",
                                "Successfully fetched title: $titleToSave, imageUrl: $imageUrl, desc: $descriptionToSave"
                            )
                            saveLink(
                                link.copy(
                                    title = titleToSave,
                                    description = descriptionToSave,
                                    imageUrl = imageUrl,
                                    category = link.category,
                                    status = Status.PROCESSED
                                )
                            )
                        } else {
                            Log.w("LinkRepository", "No title found in HTML for $sanitizedUrl")
                            saveLink(link.copy(status = Status.FAILED))
                        }
                    }
                } else {
                    Log.e(
                        "LinkRepository",
                        "Failed to fetch HTML for $sanitizedUrl"
                    )
                    withContext(NonCancellable) { saveLink(link.copy(status = Status.FAILED)) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("LinkRepository", "Error during enhancement for $sanitizedUrl", e)
                withContext(NonCancellable) { saveLink(link.copy(status = Status.FAILED)) }
            }
        }
    }

    private suspend fun fetchHtml(targetUrl: String): String? {
        val directHtml = fetchHtmlDirect(targetUrl)
        if (!directHtml.isNullOrBlank()) {
            return directHtml
        }

        Log.w("LinkRepository", "Direct fetch failed. Falling back to ZenRows for: $targetUrl")
        return fetchHtmlWithZenRows(targetUrl)
    }

    private suspend fun fetchHtmlDirect(targetUrl: String): String? {
        val request = Request.Builder()
            .url(targetUrl)
            .header(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
            )
            .build()

        return suspendCancellableCoroutine { continuation ->
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }

            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.w("LinkRepository", "Direct Fetch Failure: ${e.message}")
                    if (continuation.isActive) continuation.resume(null)
                }

                override fun onResponse(call: Call, response: Response) {
                    if (!continuation.isActive) {
                        response.close()
                        return
                    }
                    val html = try {
                        response.use { r -> if (r.isSuccessful) r.body?.string() else null }
                    } catch (e: Exception) {
                        Log.w("LinkRepository", "Body read failed", e)
                        null
                    }
                    if (continuation.isActive) continuation.resume(html)
                }
            })
        }
    }

    private suspend fun fetchHtmlWithZenRows(targetUrl: String): String? {
        val apiKey = BuildConfig.ZENROWS_API_KEY
        if (apiKey.isBlank()) {
            Log.w("LinkRepository", "ZenRows API key is empty")
            return null
        }

        val encodedUrl = URLEncoder.encode(targetUrl, "UTF-8")
        val zenRowsUrl = "https://api.zenrows.com/v1/?apikey=$apiKey&url=$encodedUrl"

        val request = Request.Builder()
            .url(zenRowsUrl)
            .build()

        return suspendCancellableCoroutine { continuation ->
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }

            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e("LinkRepository", "ZenRows Request Failure: ${e.message}")
                    if (continuation.isActive) continuation.resume(null)
                }

                override fun onResponse(call: Call, response: Response) {
                    if (!continuation.isActive) {
                        response.close()
                        return
                    }

                    val html = try {
                        response.use { r -> if (r.isSuccessful) r.body?.string() else null }
                    } catch (e: Exception) {
                        Log.w("LinkRepository", "ZenRows read failed", e)
                        null
                    }

                    if (continuation.isActive) continuation.resume(html)
                }
            })
        }
    }
}
