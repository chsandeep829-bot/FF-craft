package com.sandeep.ffcraft

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import androidx.activity.compose.BackHandler
import androidx.compose.ui.viewinterop.AndroidView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private val Night = Color(0xFF080B09)
private val Panel = Color(0xFF111713)
private val PanelRaised = Color(0xFF18211B)
private val Neon = Color(0xFF72F59A)
private val Gold = Color(0xFFE6BE62)
private val Muted = Color(0xFF9BA99F)
private val White = Color(0xFFF1F7F2)

private val CraftColors = darkColorScheme(
    primary = Neon,
    onPrimary = Color(0xFF06210F),
    secondary = Gold,
    onSecondary = Color(0xFF241A05),
    background = Night,
    onBackground = White,
    surface = Panel,
    onSurface = White,
    surfaceVariant = PanelRaised,
    onSurfaceVariant = Color(0xFFD0DBD2),
    outline = Color(0xFF35443A),
    error = Color(0xFFFF7777)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 11, 9)
        window.navigationBarColor = android.graphics.Color.rgb(8, 11, 9)
        setContent {
            MaterialTheme(colorScheme = CraftColors, typography = Typography()) {
                CraftAssistantScreen()
            }
        }
    }
}

private data class ChatMessage(val role: String, val content: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CraftAssistantScreen() {
    val activity = LocalContext.current as ComponentActivity
    val messages = remember {
        mutableStateListOf(
            ChatMessage("assistant", "Hey, Creator! I'm your Craftland AI partner. Tell me your idea and let's turn it into an epic map.")
        )
    }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showCreatorCenter by remember { mutableStateOf(false) }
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
        val history = JSONArray()
        messages.takeLast(12).forEach {
            history.put(JSONObject().put("role", it.role).put("content", it.content))
        }
        Thread {
            try {
                val body = JSONObject().put("messages", history).toString()
                    .toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url(BuildConfig.BACKEND_URL.trimEnd('/') + "/api/chat")
                    .post(body)
                    .build()
                OkHttpClient.Builder().callTimeout(90, TimeUnit.SECONDS).build().newCall(request).execute().use { response ->
                    val responseText = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        throw IllegalStateException("Backend error ${response.code}: ${responseText.take(250)}")
                    }
                    val reply = JSONObject(responseText).optString("reply", "No response from AI.")
                    activity.runOnUiThread {
                        messages.add(ChatMessage("assistant", reply))
                        busy = false
                    }
                }
            } catch (e: Exception) {
                activity.runOnUiThread {
                    error = e.message ?: "Unable to contact AI backend."
                    busy = false
                }
            }
        }.start()
    }

    LaunchedEffect(messages.size, busy) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    BackHandler(enabled = showCreatorCenter) { showCreatorCenter = false }

    if (showCreatorCenter) {
        Scaffold(
            containerColor = Night,
            topBar = {
                TopAppBar(
                    title = { Column { Text("FREE FIRE ACCOUNT", color = White, fontWeight = FontWeight.Bold); Text("Official Garena Creator Center", color = Muted, style = MaterialTheme.typography.labelSmall) } },
                    navigationIcon = { TextButton(onClick = { showCreatorCenter = false }) { Text("Back", color = Neon) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Night)
                )
            }
        ) { inset ->
            Column(Modifier.fillMaxSize().padding(inset).background(Night)) {
                Text("Sign in only on Garena’s official page. FF Craft AI does not read or save your password, OTP, or session cookies.", color = Gold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context -> WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = request.url.scheme != "https"
                        }
                        loadUrl("https://craftland.garena.com/en/")
                    } },
                    update = { }
                )
            }
        }
        return
    }
    Scaffold(
        containerColor = Night,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Neon.copy(alpha = 0.13f)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Neon, modifier = Modifier.padding(9.dp))
                        }
                        Column {
                            Text("FF CRAFT AI", fontWeight = FontWeight.Black, color = White)
                            Text("CRAFTLAND CREATOR STUDIO", style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Gold.copy(alpha = 0.12f),
                        modifier = Modifier.padding(end = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(Modifier.size(7.dp).background(Neon, CircleShape))
                            Text("ONLINE", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Night)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).background(Night).padding(horizontal = 16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PanelRaised),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.35f))
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("FREE FIRE ACCOUNT", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("Sign in with Garena inside this app", color = White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Official Creator Center sign-in", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = { showCreatorCenter = true }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night)) {
                        Text("Connect", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Panel),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.30f))
            ) {
                Column(Modifier.padding(17.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(10.dp), color = Gold.copy(alpha = 0.13f)) {
                            Icon(Icons.Default.Map, contentDescription = null, tint = Gold, modifier = Modifier.padding(9.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("YOUR NEXT BIG MAP", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("Imagine it. Build it.", color = White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        }
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Neon, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Brainstorm layouts, game modes, mechanics and Craftland script drafts with AI.",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Text("AI WORKSPACE", color = Neon, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.Tune, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Groq powered", color = Muted, style = MaterialTheme.typography.labelSmall)
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(messages) { message ->
                    val isUser = message.role == "user"
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (!isUser) {
                            Surface(shape = RoundedCornerShape(10.dp), color = Neon.copy(alpha = 0.12f)) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = Neon, modifier = Modifier.padding(8.dp).size(17.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        Surface(
                            color = if (isUser) Color(0xFF173B25) else PanelRaised,
                            shape = RoundedCornerShape(
                                topStart = 18.dp, topEnd = 18.dp,
                                bottomStart = if (isUser) 18.dp else 5.dp,
                                bottomEnd = if (isUser) 5.dp else 18.dp
                            ),
                            border = if (isUser) androidx.compose.foundation.BorderStroke(1.dp, Neon.copy(alpha = 0.28f)) else null,
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Text(
                                message.content,
                                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                color = White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                if (busy) {
                    item {
                        Text("AI is crafting your idea…", color = Neon, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (messages.size == 1) {
                Text("QUICK IDEAS", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 7.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Design a 4v4 arena", "Make a parkour map", "Create zombie survival").forEach { idea ->
                        SuggestionChip(
                            onClick = { input = idea },
                            label = { Text(idea, color = White) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = PanelRaised),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.25f))
                        )
                    }
                }
            }

            error?.let {
                Text(it, color = CraftColors.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 6.dp))
            }

            Surface(
                color = Panel,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Neon.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Row(
                    Modifier.padding(start = 12.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Describe your map idea…", color = Muted) },
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = White,
                            unfocusedTextColor = White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = Neon
                        )
                    )
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your Craftland request")
                        }
                        runCatching { speechLauncher.launch(intent) }
                            .onFailure { error = "Speech recognition is unavailable on this device." }
                    }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = Gold)
                    }
                    IconButton(
                        onClick = { sendMessage() },
                        enabled = !busy && input.isNotBlank(),
                        modifier = Modifier.background(if (!busy && input.isNotBlank()) Neon else PanelRaised, CircleShape)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = if (!busy && input.isNotBlank()) Night else Muted)
                    }
                }
            }
        }
    }
}
