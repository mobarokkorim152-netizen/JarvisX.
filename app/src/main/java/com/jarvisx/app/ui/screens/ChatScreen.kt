package com.jarvisx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvisx.app.data.ChatMsg
import com.jarvisx.app.ui.Blue
import com.jarvisx.app.ui.Cyan
import com.jarvisx.app.ui.MainViewModel
import com.jarvisx.app.ui.Panel
import com.jarvisx.app.ui.TextDim

@Composable
fun ChatScreen(vm: MainViewModel) {
    var input by remember { mutableStateOf("") }
    val list = rememberLazyListState()

    LaunchedEffect(vm.messages.size, vm.busy) {
        val n = vm.messages.size + if (vm.busy) 1 else 0
        if (n > 0) list.animateScrollToItem(n - 1)
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("JARVIS X", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.weight(1f))
            Text(if (vm.mode == "online") "🌐 Online" else "📴 Offline", color = TextDim, fontSize = 12.sp)
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (vm.messages.isEmpty()) {
                Text(
                    "Say hi! / কিছু জিজ্ঞেস করো…",
                    color = TextDim,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            LazyColumn(
                state = list,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize().padding(vertical = 8.dp)
            ) {
                items(vm.messages) { Bubble(it) }
                if (vm.busy) item { Text("JARVIS is thinking…", color = TextDim, fontSize = 13.sp) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message…", color = TextDim) },
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Cyan, unfocusedBorderColor = TextDim, cursorColor = Cyan,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White
                )
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { if (vm.send(input)) input = "" },
                enabled = !vm.busy,
                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.Black)
            ) { Text("Send") }
        }
    }
}

@Composable
private fun Bubble(m: ChatMsg) {
    val me = m.role == "user"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (me) Arrangement.End else Arrangement.Start) {
        Box(
            Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (me) Color(0xFF123B8F) else Panel)
                .border(1.dp, if (me) Blue else Cyan.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) { Text(m.text, color = Color.White, fontSize = 15.sp) }
    }
}
