package com.mytvonline.app.data.remote

import com.mytvonline.app.data.model.Channel
import com.mytvonline.app.data.model.VodItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class M3UParser @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    suspend fun parseM3UFromUrl(url: String, playlistId: Long): M3UParseResult =
        withContext(Dispatchers.IO) {
            val request = Request.Builder().url(url).build()
            val response = okHttpClient.newCall(request).execute()
            val content = response.body?.string() ?: ""
            parseM3U(content, playlistId)
        }

    fun parseM3U(content: String, playlistId: Long): M3UParseResult {
        val channels = mutableListOf<Channel>()
        val vodItems = mutableListOf<VodItem>()
        val lines = content.lines()

        var currentInfo: M3UInfo? = null

        for (line in lines) {
            val trimmed = line.trim()
            when {
                trimmed.startsWith("#EXTINF:") -> {
                    currentInfo = parseExtInf(trimmed)
                }
                trimmed.startsWith("#") || trimmed.isEmpty() -> {
                    // Skip comments and empty lines
                }
                trimmed.startsWith("http") && currentInfo != null -> {
                    val streamUrl = trimmed
                    val info = currentInfo

                    if (isVodStream(streamUrl, info)) {
                        vodItems.add(
                            VodItem(
                                playlistId = playlistId,
                                name = info.title,
                                streamUrl = streamUrl,
                                logoUrl = info.logo,
                                categoryName = info.groupTitle,
                                containerExtension = getExtension(streamUrl)
                            )
                        )
                    } else {
                        channels.add(
                            Channel(
                                playlistId = playlistId,
                                name = info.title,
                                streamUrl = streamUrl,
                                logoUrl = info.logo,
                                categoryName = info.groupTitle,
                                epgChannelId = info.tvgId
                            )
                        )
                    }
                    currentInfo = null
                }
            }
        }

        return M3UParseResult(channels, vodItems)
    }

    private fun parseExtInf(line: String): M3UInfo {
        val tvgId = extractAttribute(line, "tvg-id")
        val tvgName = extractAttribute(line, "tvg-name")
        val tvgLogo = extractAttribute(line, "tvg-logo")
        val groupTitle = extractAttribute(line, "group-title")

        val commaIndex = line.lastIndexOf(',')
        val title = if (commaIndex >= 0 && commaIndex < line.length - 1) {
            line.substring(commaIndex + 1).trim()
        } else {
            tvgName
        }

        return M3UInfo(
            title = title,
            tvgId = tvgId,
            tvgName = tvgName,
            logo = tvgLogo,
            groupTitle = groupTitle
        )
    }

    private fun extractAttribute(line: String, attribute: String): String {
        val regex = Regex("""$attribute="([^"]*)"""")
        return regex.find(line)?.groupValues?.get(1) ?: ""
    }

    private fun isVodStream(url: String, info: M3UInfo): Boolean {
        val vodExtensions = listOf(".mp4", ".mkv", ".avi", ".mov", ".flv", ".wmv", ".webm")
        val lowerUrl = url.lowercase()
        return vodExtensions.any { lowerUrl.endsWith(it) } ||
                info.groupTitle.lowercase().let {
                    it.contains("movie") || it.contains("film") || it.contains("vod")
                }
    }

    private fun getExtension(url: String): String {
        val lastDot = url.lastIndexOf('.')
        return if (lastDot >= 0) url.substring(lastDot + 1).take(10) else ""
    }
}

data class M3UInfo(
    val title: String,
    val tvgId: String = "",
    val tvgName: String = "",
    val logo: String = "",
    val groupTitle: String = ""
)

data class M3UParseResult(
    val channels: List<Channel>,
    val vodItems: List<VodItem>
)
