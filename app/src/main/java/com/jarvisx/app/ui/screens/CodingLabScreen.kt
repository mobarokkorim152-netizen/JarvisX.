package com.jarvisx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvisx.app.ui.Chip
import com.jarvisx.app.ui.Cyan
import com.jarvisx.app.ui.GlowCard
import com.jarvisx.app.ui.MainViewModel
import com.jarvisx.app.ui.Panel
import com.jarvisx.app.ui.TextDim

private val langs = listOf("Python", "Kotlin", "Java", "HTML", "CSS", "JavaScript")

@Composable
fun CodingLabScreen(vm: MainViewModel) {
    var lang by rememberSaveable { mutableStateOf("Python") }
    var code by rememberSaveable { mutableStateOf("print(\"Hello, JARVIS X\")") }
    var out by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val clip = LocalClipboardManager.current

    fun run(task: String) {
        if (loading || code.isBlank()) return
        loading = true
        out = "Working…"
        val prompt = when (task) {
            "explain" -> "Explain this $lang code simply, step by step:\n\n$code"
            "debug" -> "Find the bugs in this $lang code, explain each error simply, then give the full fixed code:\n\n$code"
            else -> "Write complete, working $lang code for this request. Give the full code and a short explanation:\n\n$code"
        }
        vm.askOnce(prompt) { out = it; loading = false }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Coding Lab", color = Cyan, fontSize = 20.sp)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            langs.forEach { Chip(it, lang == it) { lang = it } }
        }
        Spacer(Modifier.height(10.dp))
        BasicTextField(
            value = code,
            onValueChange = { code = it },
            textStyle = TextStyle(fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 13.sp),
            cursorBrush = SolidColor(Cyan),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Panel)
                .border(1.dp, Cyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val bc = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.Black)
            Button(onClick = { run("explain") }, colors = bc, enabled = !loading) { Text("Explain") }
            Button(onClick = { run("debug") }, colors = bc, enabled = !loading) { Text("Debug") }
            Button(onClick = { run("generate") }, colors = bc, enabled = !loading) { Text("Generate") }
        }
        Text(
            "Generate: type what you want in the editor, e.g. \"a todo app\".",
            color = TextDim, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(Modifier.height(10.dp))
        if (out.isNotEmpty()) {
            GlowCard(Modifier.fillMaxWidth()) {
                Column {
                    SelectionContainer {
                        Text(out, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { clip.setText(AnnotatedString(out)) }) { Text("Copy", color = Cyan) }
                }
            }
        }
    }
}
