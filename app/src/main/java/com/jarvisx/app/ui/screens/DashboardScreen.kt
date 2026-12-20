package com.jarvisx.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvisx.app.ui.AiOrb
import com.jarvisx.app.ui.Cyan
import com.jarvisx.app.ui.GlowCard
import com.jarvisx.app.ui.MainViewModel
import com.jarvisx.app.ui.ModeSelector
import com.jarvisx.app.ui.TextDim
import java.time.LocalDate

private val habits = listOf(
    "🚶 10 min hanta / ১০ মিনিট হাঁটা",
    "💧 8 glass pani / ৮ গ্লাস পানি",
    "💻 30 min coding practice",
    "😴 Raat 12 tar age ghum",
    "📵 1 ghonta phone-free"
)

@Composable
fun DashboardScreen(vm: MainViewModel, onGo: (String) -> Unit) {
    val today = remember { LocalDate.now().toString() }
    val done = remember { mutableStateListOf<Boolean>().apply { addAll(habits.indices.map { vm.settings.habit(today, it) }) } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("JARVIS X", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Cyan, letterSpacing = 4.sp)
        Text("Your personal AI assistant", color = TextDim, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        AiOrb(Modifier.size(200.dp).clickable { onGo("voice") })
        Spacer(Modifier.height(12.dp))
        ModeSelector(vm.mode) { vm.changeMode(it) }
        Text(
            if (vm.mode == "online") "Online mode needs your backend URL (Settings)"
            else "Offline mode: basic replies only",
            color = TextDim, fontSize = 12.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionCard("💬", "Chat", Modifier.weight(1f)) { onGo("chat") }
            ActionCard("🎙", "Voice", Modifier.weight(1f)) { onGo("voice") }
            ActionCard("💻", "Code Lab", Modifier.weight(1f)) { onGo("code") }
        }
        Spacer(Modifier.height(16.dp))
        GlowCard(Modifier.fillMaxWidth()) {
            Column {
                Text("Daily Habits", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                habits.forEachIndexed { i, h ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = done[i],
                            onCheckedChange = { done[i] = it; vm.settings.setHabit(today, i, it) },
                            colors = CheckboxDefaults.colors(checkedColor = Cyan, checkmarkColor = Color.Black, uncheckedColor = TextDim)
                        )
                        Text(h, color = Color.White, fontSize = 14.sp)
                    }
                }
                Text("${done.count { it }}/${habits.size} done today", color = TextDim, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ActionCard(icon: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    GlowCard(modifier.clickable(onClick = onClick)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 26.sp)
            Text(label, color = Color.White, fontSize = 13.sp)
        }
    }
}
