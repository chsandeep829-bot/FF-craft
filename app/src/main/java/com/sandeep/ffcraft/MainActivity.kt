package com.sandeep.ffcraft

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { CraftAssistantScreen() } }
    }
}

private data class ChatMessage(val role: String, val content: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CraftAssistantScreen() {
    val messages = remember {
        mutableStateListOf(ChatMessage("assistant", "Hi! I'm your Craftland AI assistant. Tell me the map you want to create, or ask me to draft a Craftland script."))
    }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) input = listOf(input, spoken).filter { it.isNotBlank() }.joinToString(" ")
    }

    fun sendMessage() {
        val prompt = input.trim()
        if (prompt.isEmpty() || busy) return
        messages.add(ChatMessage("user", prompt))
        input = ""
        error = null
        busy = true
        Thread {
            try {
                val history = JSONArray()
                messages.takeLast(12).forEach { history.put(JSONObject().put("role", it.role).put("content", it.content)) }
                val body = JSONObject().put("messages", history).toString()
                    .toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url(BuildConfig.BACKEND_URL.trimEnd('/') + "/api/chat")
                    .post(body).build()
                val response = OkHttpClient.Builder().callTimeout(90, TimeUnit.SECONDS).build().newCall(request).execute()
                val responseText = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IllegalStateException("Backend error ${response.code}: ${responseText.take(250)}")
                val reply = JSONObject(responseText).optString("reply", "No response from AI.")
                runOnUiThread { messages.add(ChatMessage("assistant", reply)); busy = false }
            } catch (e: Exception) {
                runOnUiThread { error = e.message ?: "Unable to contact AI backend."; busy = false }
            }
        }.start()
    }

    LaunchedEffect(messages.size, busy) { listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0)) }

    Scaffold(topBar = {
        TopAppBar(title = { Column {
            Text("FF Craft AI")
            Text("Craftland design assistant", style = MaterialTheme.typography.labelSmall)
        } })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { message ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.role == "user") Arrangement.End else Arrangement.Start) {
                        Surface(
                            color = if (message.role == "user") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) { Text(message.content, Modifier.padding(12.dp)) }
                    }
                }
                if (busy) item { Text("Thinking…", color = MaterialTheme.colorScheme.primary) }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = input, onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Describe your Craftland map…") }, maxLines = 4
                )
                IconButton(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your Craftland request")
                    }
                    runCatching { speechLauncher.launch(intent) }
                        .onFailure { error = "Speech recognition is unavailable on this device." }
                }) { Icon(Icons.Default.Mic, contentDescription = "Voice input") }
                IconButton(onClick = { sendMessage() }, enabled = !busy && input.isNotBlank()) {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}
