package edu.campus.service

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.LinkedHashMap

/** Translates authorised activity, club and announcement fields. Network errors leave the original available. */
class ActivityTranslation(private val fetch: (String) -> String? = ::requestTranslation) {
    private val cache = object : LinkedHashMap<String, String>(128, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?) = size > 500
    }

    fun translate(source: String): String? {
        if (!source.any { it in '\u3400'..'\u9fff' }) return source
        synchronized(cache) { cache[source]?.let { return it } }
        val result = StringBuilder()
        // MyMemory limits each request to 500 UTF-8 bytes and at most one paragraph.
        for ((index, line) in source.split('\n').withIndex()) {
            if (index > 0) result.append('\n')
            if (line.isBlank()) { result.append(line); continue }
            val sentences = line.split(Regex("(?<=[。！？.!?])"))
            for (sentence in sentences.filter { it.isNotBlank() }) {
                val points = sentence.codePoints().toArray()
                for (chunk in points.asList().chunked(100)) {
                    val input = String(chunk.toIntArray(), 0, chunk.size)
                    val translated = try { fetch(input) } catch (_: Exception) { null }
                    if (translated.isNullOrBlank()) return null
                    if (result.isNotEmpty() && result.last() != '\n' && !result.last().isWhitespace()) result.append(' ')
                    result.append(translated.trim())
                }
            }
        }
        val translated = result.toString()
        if (translated.isBlank()) return null
        synchronized(cache) { cache[source] = translated }
        return translated
    }
}

private val http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()
private fun requestTranslation(input: String): String? {
    val encoded = URLEncoder.encode(input, StandardCharsets.UTF_8)
    val request = HttpRequest.newBuilder(URI.create("https://api.mymemory.translated.net/get?q=$encoded&langpair=zh-CN%7Cen"))
        .timeout(Duration.ofSeconds(8)).header("Accept", "application/json").GET().build()
    val response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
    if (response.statusCode() != 200) return null
    val parsed = Json.parseToJsonElement(response.body()).jsonObject
    if (parsed["responseStatus"]?.jsonPrimitive?.contentOrNull != "200") return null
    return parsed["responseData"]?.jsonObject?.get("translatedText")?.jsonPrimitive?.contentOrNull
}
