package com.astraxai.app

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Night = Color(0xFF090B16)
private val Panel = Color(0xFF151A2B)
private val Violet = Color(0xFF8B6CFF)
private val Cyan = Color(0xFF48D9E8)

data class ChatMessage(val role: String, val content: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AstraXApp() }
    }
}

@Composable
fun AstraXApp() {
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var demoMode by remember { mutableStateOf(false) }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("assistant", "Namaste! Main AstraX AI hoon. Aaj main aapki kya madad kar sakta hoon?")
        )
    }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) input = spoken
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Night, surface = Panel, primary = Violet,
            secondary = Cyan, onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Column(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF11152A), Night, Color(0xFF080A12)))
            ).padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(
                        Brush.linearGradient(listOf(Violet, Cyan)), RoundedCornerShape(15.dp)
                    ),
                    contentAlignment = Alignment.Center
                ) { Text("✦", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("AstraX AI", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(if (demoMode) "Demo mode • local replies" else "Personal AI assistant", color = Cyan, fontSize = 12.sp)
                }
                TextButton(onClick = { messages.clear(); messages.add(ChatMessage("assistant", "Chat cleared. Main AstraX AI hoon — shuru karein?")) }) {
                    Text("New chat", color = Color.LightGray)
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeatureChip("✧  Ask anything")
                FeatureChip("⌘  Code")
                FeatureChip("⌕  Research")
            }
            Spacer(Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(messages) { message ->
                    MessageBubble(message)
                }
                if (busy) item {
                    Text("AstraX soch raha hai…", color = Cyan, fontSize = 13.sp)
                }
            }

            if (demoMode) {
                Text("Demo mode: real AI ke liye backend setup karein (README).", color = Color(0xFFFFD27D), fontSize = 11.sp)
                Spacer(Modifier.height(6.dp))
            }
            Row(
                Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 12.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp),
                    decorationBox = { inner ->
                        if (input.isEmpty()) Text("AstraX se kuch bhi poochho…", color = Color.Gray, fontSize = 14.sp)
                        inner()
                    },
                    maxLines = 4
                )
                TextButton(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                    }
                    try { speechLauncher.launch(intent) } catch (_: Exception) { }
                }) { Text("🎙", fontSize = 19.sp) }
                Button(
                    enabled = input.isNotBlank() && !busy,
                    onClick = {
                        val prompt = input.trim()
                        input = ""
                        messages.add(ChatMessage("user", prompt))
                        busy = true
                        scope.launch {
                            try {
                                val reply = if (demoMode) demoReply(prompt) else sendToBackend(messages.toList())
                                messages.add(ChatMessage("assistant", reply))
                            } catch (e: Exception) {
                                messages.add(ChatMessage("assistant", "Connection error: ${e.message ?: "Backend connect nahi hua"}. README mein backend setup check karein."))
                            } finally { busy = false }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Violet),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) { Text("➤", color = Color.White, fontSize = 18.sp) }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("AstraX AI • v1.0", color = Color.Gray, fontSize = 10.sp)
                TextButton(onClick = { demoMode = !demoMode }) {
                    Text(if (demoMode) "Use backend" else "Demo mode", color = Color.LightGray, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun FeatureChip(label: String) {
    Surface(color = Color(0x332D3150), shape = RoundedCornerShape(50), modifier = Modifier) {
        Text(label, color = Color(0xFFD6D3FF), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        Surface(
            color = if (isUser) Color(0xFF443A78) else Panel,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(Modifier.padding(13.dp)) {
                Text(if (isUser) "YOU" else "ASTRAX AI", color = if (isUser) Color(0xFFE0D9FF) else Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(message.content, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
    }
}

private suspend fun sendToBackend(history: List<ChatMessage>): String = withContext(Dispatchers.IO) {
    val connection = (URL(BuildConfig.API_BASE_URL + "chat").openConnection() as HttpURLConnection)
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 15000
        connection.readTimeout = 60000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        val array = JSONArray()
        history.takeLast(20).forEach { item ->
            array.put(JSONObject().put("role", item.role).put("content", item.content))
        }
        val body = JSONObject().put("messages", array).toString()
        connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
        val response = stream.bufferedReader().use { it.readText() }
        if (connection.responseCode !in 200..299) throw Exception("Server ${connection.responseCode}: $response")
        JSONObject(response).optString("reply", "AI ne empty response diya.")
    } finally { connection.disconnect() }
}

private fun demoReply(prompt: String): String {
    return "Yeh AstraX AI ka demo response hai. Aapne poochha: \"$prompt\". Real AI answers ke liye backend folder ki setup instructions follow karke API connect karein."
}
