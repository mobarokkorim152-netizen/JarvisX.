package com.jarvisx.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvisx.app.ai.AiEngine
import com.jarvisx.app.ai.OfflineEngine
import com.jarvisx.app.ai.OnlineEngine
import com.jarvisx.app.data.ChatDb
import com.jarvisx.app.data.ChatMsg
import com.jarvisx.app.data.Settings
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    val settings = Settings(app)
    private val db = ChatDb(app)

    val messages = mutableStateListOf<ChatMsg>()
    var busy by mutableStateOf(false)
        private set
    var mode by mutableStateOf(settings.mode)
        private set

    init {
        if (settings.saveHistory) messages.addAll(db.all())
    }

    fun changeMode(m: String) {
        mode = m
        settings.mode = m
    }

    private fun engine(): AiEngine =
        if (mode == "online") OnlineEngine(settings.backendUrl, settings.backendToken) else OfflineEngine()

    /** Returns false if ignored (empty text or already busy). */
    fun send(text: String, onReply: (String) -> Unit = {}): Boolean {
        val t = text.trim()
        if (t.isEmpty() || busy) return false
        val history = messages.toList()
        messages.add(ChatMsg("user", t))
        if (settings.saveHistory) db.add("user", t)
        busy = true
        viewModelScope.launch {
            val r = engine().reply(history, t)
            messages.add(ChatMsg("assistant", r))
            if (settings.saveHistory) db.add("assistant", r)
            busy = false
            onReply(r)
        }
        return true
    }

    /** One-off question (Coding Lab). Not stored in chat history. */
    fun askOnce(prompt: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            onDone(engine().reply(emptyList(), prompt))
        }
    }

    fun clearHistory() {
        messages.clear()
        db.clear()
    }
}
