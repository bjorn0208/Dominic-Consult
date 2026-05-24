package com.example.ui

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.*

// Default Premium Panda video syllabus
val DEFAULT_PANDA_VIDEOS = listOf(
    PandaVideoLesson(
        id = "intro_1",
        title = "Introdução à Consultoria de Elite",
        description = "Aprenda de forma direta como estruturar sua marca consultiva de crédito alto ticket e posicionar-se frente ao mercado financeiro para faturar alto.",
        duration = "15:20",
        category = "Módulo 1: Fundamentação",
        pandaVideoId = "df1c72f1-5ab6-47b2-bd72-9cc91dc6a3f1"
    ),
    PandaVideoLesson(
        id = "scr_2",
        title = "Auditoria de SCR e Registrato BACEN",
        description = "Descubra como rastrear, ler e requerer a remoção legal das anotações de prejuízo invisíveis que impedem re-aprovações cadastrais em grandes bancos.",
        duration = "22:45",
        category = "Módulo 2: Inteligência",
        pandaVideoId = "3b8d91a2-cbd0-466f-870a-42ceea3be2bf"
    ),
    PandaVideoLesson(
        id = "algoritmo_3",
        title = "Hackeando os Algoritmos de Score",
        description = "A verdade matemática por trás da régua de consultas sequenciais, comportamento de endividamento presumido e higienização ativa de CPF.",
        duration = "18:10",
        category = "Módulo 3: Algoritmos",
        pandaVideoId = "a492e861-41ee-487b-83c9-d2b1f09de489"
    ),
    PandaVideoLesson(
        id = "copy_4",
        title = "Copywriting & Roteiros Magnéticos",
        description = "Domine as melhores chamadas digitais e roteiros consultivos para captar clientes qualificados organicamente com postagens pontuais no WhatsApp.",
        duration = "14:50",
        category = "Módulo 4: Escala",
        pandaVideoId = "ce91f7a1-d9a2-4661-8cf2-ed9d901f4ef3"
    )
)

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoLessonsScreen(viewModel: DominicViewModel) {
    val context = LocalContext.current
    val customVideos by viewModel.customVideoLessons.collectAsState()
    val completedIds by viewModel.completedVideoIds.collectAsState()

    // Combined syllabus list
    val allVideos = remember(customVideos) {
        DEFAULT_PANDA_VIDEOS + customVideos
    }

    // Currently played lesson
    var currentLesson by remember { mutableStateOf<PandaVideoLesson?>(null) }
    
    // Auto-select first lesson if none selected
    LaunchedEffect(allVideos) {
        if (currentLesson == null && allVideos.isNotEmpty()) {
            currentLesson = allVideos.first()
        }
    }

    // Toggle expand for Dynamic Lessons Creator Console
    var isFormExpanded by remember { mutableStateOf(false) }

    // State parameters for adding new lessons
    var newTitle by remember { mutableStateOf("") }
    var newPandaId by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var newDuration by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("") }

    val totalLessons = allVideos.size
    val completedLessons = allVideos.count { completedIds.contains(it.id) }
    val progressPercent = if (totalLessons > 0) (completedLessons.toFloat() / totalLessons.toFloat()) else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
    ) {
        // --- 1. Top Section: Embedded Active Player ---
        currentLesson?.let { lesson ->
            val embedUrl = "https://player.pandavideo.com.br/embed/?v=${lesson.pandaVideoId}&autoplay=0"
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color.Black)
                    .border(1.dp, Slate700, RoundedCornerShape(0.dp)),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                databaseEnabled = true
                            }
                            layoutParams = android.view.ViewGroup.LayoutParams(
                                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                android.view.ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                @Deprecated("Deprecated in Java")
                                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                                    return false
                                }
                            }
                            tag = lesson.pandaVideoId
                            loadUrl(embedUrl)
                        }
                    },
                    update = { view ->
                        val loadedId = view.tag as? String
                        if (loadedId != lesson.pandaVideoId) {
                            view.tag = lesson.pandaVideoId
                            view.loadUrl(embedUrl)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Simple Info Block for Current Video Lesson
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Slate700,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = lesson.category.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        
                        Text(
                            text = "⏱️ ${lesson.duration}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted
                        )
                    }

                    Text(
                        text = lesson.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = lesson.description,
                        fontSize = 12.sp,
                        color = TextLight,
                        lineHeight = 16.sp
                    )
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Mark as complete switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleVideoCompleted(lesson.id) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isCompleted = completedIds.contains(lesson.id)
                            Icon(
                                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                                contentDescription = "Concluir Aula",
                                tint = if (isCompleted) GreenGrowth else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isCompleted) "Aula Concluída!" else "Marcar Aula como Concluída",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCompleted) GreenGrowth else Color.White
                            )
                        }
                        
                        Text(
                            text = "Concluído",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        } ?: run {
            // Null state placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Slate800),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Carregando",
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("Escolha uma Vídeo Aula abaixo", color = TextLight, fontSize = 13.sp)
                }
            }
        }

        // --- 2. Playlist & Dynamic Syllabuses ---
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Syllabus Dashboard Progress Tracker
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate850ColorFallback()),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎓 CURSO DIRETRIA DE CRÉDITO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                            Text(
                                text = "$completedLessons/$totalLessons Concluídas (${(progressPercent * 100).toInt()}%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (progressPercent == 1f) GreenGrowth else Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { progressPercent },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (progressPercent == 1f) GreenGrowth else Color.White,
                            trackColor = Slate700
                        )
                    }
                }
            }

            // Playlist Header with button to pull/view dyn creation form
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "VÍDEOS MINI-GRADUAÇÃO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.2.sp
                    )

                    Row(
                        modifier = Modifier.clickable { isFormExpanded = !isFormExpanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isFormExpanded) "Fechar Painel" else "Cadastrar Aula",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFormExpanded) RedAlert else Color.White
                        )
                        Icon(
                            imageVector = if (isFormExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.Add,
                            contentDescription = "Expand",
                            tint = if (isFormExpanded) RedAlert else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Collapsible Dynamic Addition Desk Console
            item {
                AnimatedVisibility(
                    visible = isFormExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Slate800),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "INTEGRAÇÃO DYNAMICA PANDA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            OutlinedTextField(
                                value = newTitle,
                                onValueChange = { newTitle = it },
                                placeholder = { Text("Título da Vídeo Aula", fontSize = 12.sp, color = TextMuted) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Slate700
                                )
                            )

                            OutlinedTextField(
                                value = newPandaId,
                                onValueChange = { newPandaId = it },
                                placeholder = { Text("ID ou Link do Player Panda Video", fontSize = 12.sp, color = TextMuted) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Slate700
                                )
                            )

                            OutlinedTextField(
                                value = newDesc,
                                onValueChange = { newDesc = it },
                                placeholder = { Text("Ementa / Descrição detalhada", fontSize = 12.sp, color = TextMuted) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Slate700
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newDuration,
                                    onValueChange = { newDuration = it },
                                    placeholder = { Text("Duração (Ex: 12:45)", fontSize = 11.sp, color = TextMuted) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = Slate700
                                    )
                                )

                                OutlinedTextField(
                                    value = newCategory,
                                    onValueChange = { newCategory = it },
                                    placeholder = { Text("Categoria (Módulo X)", fontSize = 11.sp, color = TextMuted) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = Slate700
                                    )
                                )
                            }

                            Button(
                                onClick = {
                                    if (newTitle.isBlank() || newPandaId.isBlank()) {
                                        Toast.makeText(context, "Insira um Título e o ID do Panda Vídeo!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        // Extrair caso colem um link completo (geralmente contem v=ID ou player.pandavideo.com.br/embed/?v=ID)
                                        var finalPandaId = newPandaId.trim()
                                        if (finalPandaId.contains("v=")) {
                                            finalPandaId = finalPandaId.substringAfter("v=").substringBefore("&")
                                        } else if (finalPandaId.contains("embed/")) {
                                            finalPandaId = finalPandaId.substringAfter("embed/").substringBefore("?").trim()
                                        }
                                        
                                        viewModel.addCustomVideoLesson(
                                            title = newTitle,
                                            description = newDesc,
                                            duration = newDuration,
                                            category = newCategory,
                                            pandaVideoId = finalPandaId
                                        )

                                        // Reset
                                        newTitle = ""
                                        newPandaId = ""
                                        newDesc = ""
                                        newDuration = ""
                                        newCategory = ""
                                        isFormExpanded = false
                                        Toast.makeText(context, "Nova aula integrada com Panda Vídeo com sucesso!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Vicular Vídeo-Aula", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Render playlist
            items(allVideos) { lesson ->
                val isActive = currentLesson?.id == lesson.id
                val isCompleted = completedIds.contains(lesson.id)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { currentLesson = lesson }
                        .border(
                            width = 1.dp,
                            color = if (isActive) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) Slate700 else Slate800
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Play / Static Video Cover Icon
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isActive) Color.White else Slate700),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isActive) Icons.Default.PlayArrow else Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isActive) Color.Black else if (isCompleted) GreenGrowth else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Column title + desc
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = lesson.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMuted
                                )
                                Text(
                                    text = lesson.duration,
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                            
                            Text(
                                text = lesson.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = lesson.description,
                                fontSize = 11.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Delete button for custom lessons
                        if (lesson.id.startsWith("custom_")) {
                            IconButton(
                                onClick = {
                                    viewModel.deleteCustomVideoLesson(lesson.id)
                                    if (isActive) {
                                        // Reset selection to default if we deleted active custom
                                        currentLesson = DEFAULT_PANDA_VIDEOS.first()
                                    }
                                    Toast.makeText(context, "Aula removida!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Excluir",
                                    tint = RedAlert,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Fallback background helper
@Composable
fun Slate850ColorFallback(): Color {
    return Color(0xFF141414)
}
