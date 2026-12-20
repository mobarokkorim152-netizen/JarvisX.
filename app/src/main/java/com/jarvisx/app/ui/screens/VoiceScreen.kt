package com.jarvisx.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.jarvisx.app.ui.AiOrb
import com.jarvisx.app.ui.Chip
import com.jarvisx.app.ui.Cyan
import com.jarvisx.app.ui.GlowCard
import com.jarvisx.app.ui.MainViewModel
import com.jarvisx.app.ui.TextDim
import com.jarvisx.app.voice.VoiceController

@Composable
fun VoiceScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    var status by remember { mutableStateOf("Tap the mic to talk") }
    var active by remember { mutableStateOf(false) }
    var heard by remember { mutableStateOf("") }
    var said by remember { mutableStateOf("") }
    var recLang by remember { mutableStateOf("bn-BD") }

    val holder = remember { arrayOfNulls<VoiceController>(1) }
    val voice = remember {
        VoiceController(
            ctx,
            male = { vm.settings.maleVoice },
            onText = { text ->
                heard = text
                status = "Thinking…"
                active = true
                val ok = vm.send(text) { reply ->
                    said = reply
                    holder[0]?.speak(reply)
                }
                if (!ok) { status = "Busy. Try again in a moment."; active = false }
            },
            onStatus = { s, a -> status = s; active = a }
        ).also { holder[0] = it }
    }
    DisposableEffect(Unit) { onDispose { voice.release() } }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) voice.listen(recLang) else status = "Microphone permission is needed"
    }
    fun onMic() {
        val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) voice.listen(recLang) else launcher.launch(Manifest.permission.RECORD_AUDIO)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Voice Assistant", color = Cyan, fontSize = 20.sp)
        Spacer(Modifier.height(8.dp))
        AiOrb(Modifier.size(220.dp), active = active)
        Text(status, color = TextDim, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("বাংলা", recLang == "bn-BD") { recLang = "bn-BD" }
            Chip("English", recLang == "en-US") { recLang = "en-US" }
        }
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(Cyan)
                .border(3.dp, Cyan.copy(alpha = 0.4f), CircleShape)
                .clickable { onMic() },
            contentAlignment = Alignment.Center
        ) { Text("🎙", fontSize = 34.sp) }
        Spacer(Modifier.height(16.dp))
        if (heard.isNotEmpty()) {
            GlowCard(Modifier.fillMaxWidth()) {
                Column { Text("You", color = TextDim, fontSize = 12.sp); Text(heard, color = Color.White) }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (said.isNotEmpty()) {
            GlowCard(Modifier.fillMaxWidth()) {
                Column { Text("JARVIS", color = Cyan, fontSize = 12.sp); Text(said, color = Color.White) }
            }
        }
    }
}
