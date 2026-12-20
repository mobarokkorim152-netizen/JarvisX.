package com.jarvisx.app.ai

import com.jarvisx.app.data.ChatMsg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

interface AiEngine {
    suspend fun reply(history: List<ChatMsg>, userText: String): String
}

/** Talks to your own FastAPI backend. The AI API key lives ONLY on the backend. */
class OnlineEngine(private val baseUrl: String, private val token: String) : AiEngine {
    override suspend fun reply(history: List<ChatMsg>, userText: String): String =
        withContext(Dispatchers.IO) {
            if (baseUrl.isBlank()) {
                return@withContext "Backend URL is not set. Open Settings and add it, or switch to Offline mode."
            }
            try {
                val h = JSONArray()
                history.takeLast(10).forEach { h.put(JSONObject().put("role", it.role).put("text", it.text)) }
                val body = JSONObject().put("message", userText).put("history", h).toString()

                val conn = (URL("$baseUrl/chat").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 60000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    if (token.isNotBlank()) setRequestProperty("X-App-Token", token)
                }
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                conn.disconnect()

                if (code in 200..299) JSONObject(text).getString("reply")
                else "Server error ($code). Check your backend logs."
            } catch (e: IOException) {
                "Network problem. Check your internet and the backend URL."
            } catch (e: Exception) {
                "Something went wrong: ${e.message}"
            }
        }
}

/** Tiny rule-based helper. Honest about its limits. Real offline LLM comes in a later stage. */
class OfflineEngine : AiEngine {
    override suspend fun reply(history: List<ChatMsg>, userText: String): String {
        val bn = Lang.isBengali(userText)
        val t = userText.lowercase().trim()
        val words = t.split(Regex("[^\\p{L}]+")).filter { it.isNotEmpty() }
        fun hasWord(vararg k: String) = k.any { it in words }
        fun has(vararg k: String) = k.any { t.contains(it) }

        return when {
            hasWord("hello", "hi", "hey", "salam") || has("হ্যালো", "হাই", "নমস্কার", "আসসালামু") ->
                if (bn) "হ্যালো বন্ধু! আমি JARVIS X। কী করতে পারি?" else "Hey! I'm JARVIS X. What can I do for you?"

            has("time", "সময়", "কয়টা") -> {
                val now = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"))
                if (bn) "এখন সময় $now" else "It's $now right now."
            }

            has("date", "today", "তারিখ", "আজকের") -> {
                val d = LocalDate.now().toString()
                if (bn) "আজকের তারিখ $d" else "Today's date is $d."
            }

            has("your name", "who are you", "তোমার নাম", "তুমি কে") ->
                if (bn) "আমি JARVIS X, তোমার পার্সোনাল AI অ্যাসিস্ট্যান্ট।" else "I'm JARVIS X, your personal AI assistant."

            has("help", "সাহায্য") ->
                if (bn) "অফলাইনে আমি শুধু সময়, তারিখ আর সাধারণ কথা বলতে পারি। স্মার্ট উত্তরের জন্য Online মোডে যাও।"
                else "Offline I can only do time, date and small talk. Switch to Online mode for smart answers."

            else ->
                if (bn) "অফলাইন মোডে আমি এখনো খুব সীমিত। এই প্রশ্নের ভালো উত্তরের জন্য Online মোডে যাও।"
                else "I'm very limited in Offline mode. Switch to Online mode for a proper answer to this."
        }
    }
}
