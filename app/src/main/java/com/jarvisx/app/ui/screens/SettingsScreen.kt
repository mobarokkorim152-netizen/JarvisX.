package com.jarvisx.app.ui.screens

import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvisx.app.ui.Cyan
import com.jarvisx.app.ui.GlowCard
import com.jarvisx.app.ui.MainViewModel
import com.jarvisx.app.ui.ModeSelector
import com.jarvisx.app.ui.TextDim

@Composable
fun SettingsScreen(vm: MainViewModel) {
    val s = vm.settings
    var url by remember { mutableStateOf(s.backendUrl) }
    var token by remember { mutableStateOf(s.backendToken) }
    var save by remember { mutableStateOf(s.saveHistory) }
    var male by remember { mutableStateOf(s.maleVoice) }
    val freeGb = remember {
        StatFs(Environment.getDataDirectory().path).availableBytes / (1024.0 * 1024.0 * 1024.0)
    }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Cyan, unfocusedBorderColor = TextDim, cursorColor = Cyan,
        focusedTextColor = Color.White, unfocusedTextColor = Color.White
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", color = Cyan, fontSize = 20.sp)

        GlowCard(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AI mode", color = Color.White)
                ModeSelector(vm.mode) { vm.changeMode(it) }
                OutlinedTextField(
                    value = url, onValueChange = { url = it; s.backendUrl = it },
                    label = { Text("Backend URL (https://…)", color = TextDim) },
                    singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = token, onValueChange = { token = it; s.backendToken = it },
                    label = { Text("App token (optional)", color = TextDim) },
                    singleLine = true, visualTransformation = PasswordVisualTransformation(),
                    colors = fieldColors, modifier = Modifier.fillMaxWidth()
                )
                Text("AI API keys stay on your backend, never in this app.", color = TextDim, fontSize = 11.sp)
            }
        }

        GlowCard(Modifier.fillMaxWidth()) {
            Column {
                SwitchRow("Save chat history on this phone", save) { save = it; s.saveHistory = it }
                SwitchRow("Prefer male voice (if available)", male) { male = it; s.maleVoice = it }
                Spacer(Modifier.height(4.dp))
                OutlinedButton(onClick = { vm.clearHistory() }) { Text("Clear chat history", color = Cyan) }
            }
        }

        GlowCard(Modifier.fillMaxWidth()) {
            Column {
                Text("Storage", color = Color.White)
                Text("Free: %.1f GB".format(freeGb), color = TextDim, fontSize = 13.sp)
                if (freeGb < 2.0) {
                    Text("Low storage. Don't download offline models.", color = Color(0xFFFFB74D), fontSize = 12.sp)
                }
            }
        }
        Text("JARVIS X v0.1.0 · Stage 1", color = TextDim, fontSize = 11.sp)
    }
}

@Composable
private fun SwitchRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = value, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Cyan, checkedThumbColor = Color.Black)
        )
    }
}
