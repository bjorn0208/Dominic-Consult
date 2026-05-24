package com.example.ui

import android.widget.Toast
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContentProvider
import com.example.data.LessonModule
import com.example.data.ObjectionTemplate
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    viewModel: DominicViewModel,
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(0) } // Default tab: 0 (Conversar Chat Screen)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                    scope.launch { drawerState.close() }
                },
                onNewChat = {
                    viewModel.clearChat()
                    selectedTab = 0
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        when (selectedTab) {
                            0 -> {
                                Row(
                                    modifier = Modifier.clickable {
                                        Toast.makeText(context, "Mentor Dominic 4o Ativo", Toast.LENGTH_SHORT).show()
                                    },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Dominic 4o",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 17.sp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Selecionar modelo",
                                        tint = TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            1 -> Text("Módulos de Estudos", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            2 -> Text("Estratégia de Objeções", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            3 -> Text("Roteiros de Copywriting", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            4 -> Text("Simulador Score CPF", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            5 -> Text("Cérebro & Estudo", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            6 -> Text("Vídeo Aulas (Panda Video)", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu Lateral",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        if (selectedTab == 0) {
                            IconButton(
                                onClick = {
                                    viewModel.clearChat()
                                    Toast.makeText(context, "Novo chat iniciado!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("clear_chat_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Novo Chat",
                                    tint = Color.White
                                )
                            }
                        }
                        
                        // Premium Avatar icon on the top-right
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(Color.White)
                                .clickable {
                                    Toast.makeText(context, "Dominic Mentor Premium • Modo Escuro", Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "DC",
                                color = Color.Black,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Slate900,
                        titleContentColor = TextLight,
                        navigationIconContentColor = TextLight
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Slate900)
                    .padding(paddingValues)
            ) {
                when (selectedTab) {
                    0 -> ChatMentorScreen(viewModel)
                    1 -> LibraryScreen(viewModel)
                    2 -> ObjectionsScreen(viewModel) { script ->
                        clipboardManager.setText(AnnotatedString(script))
                        Toast.makeText(context, "Script oficial copiado!", Toast.LENGTH_SHORT).show()
                    }
                    3 -> CopywritingScreen { formulaText ->
                        clipboardManager.setText(AnnotatedString(formulaText))
                        Toast.makeText(context, "Fórmula digital copiada!", Toast.LENGTH_SHORT).show()
                    }
                    4 -> ScoreSimulatorScreen(viewModel)
                    5 -> BrainAndFilesScreen(viewModel)
                    6 -> VideoLessonsScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun DrawerContent(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onNewChat: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Slate800, // Matching ChatGPT dark-gray sidebar
        drawerContentColor = TextLight,
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header: ChatGPT style beautiful "Novo Chat" Outlined Button
            OutlinedButton(
                onClick = onNewChat,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp, top = 16.dp)
                    .testTag("drawer_new_chat_button"),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextLight
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = Brush.linearGradient(listOf(Slate700, Slate700))
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add New Chat", modifier = Modifier.size(18.dp))
                    Text("Novo Chat", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }

            Text(
                text = "RECURSOS GENERAL",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
            )

            // Drawer navigation list items matching ChatGPT sidebar perfectly
            val drawerItems = listOf(
                DrawerItemData("Conversar (Chat)", 0, Icons.Default.Face),
                DrawerItemData("Módulos de Estudos", 1, Icons.Default.List),
                DrawerItemData("Estratégia de Objeções", 2, Icons.Default.Refresh),
                DrawerItemData("Roteiros de Copy", 3, Icons.Default.Edit),
                DrawerItemData("Simulador Score CPF", 4, Icons.Default.Info),
                DrawerItemData("Cérebro & Estudo", 5, Icons.Default.Settings),
                DrawerItemData("Vídeo Aulas", 6, Icons.Default.PlayArrow)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                drawerItems.forEach { item ->
                    val isSelected = selectedTab == item.tabIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Slate700 else Color.Transparent)
                            .clickable { onTabSelected(item.tabIndex) }
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = if (isSelected) Color.White else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = item.title,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) Color.White else TextLight
                        )
                    }
                }
            }

            // Divider and user account footer, matching OpenAI interface style
            HorizontalDivider(color = Slate700, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp, start = 8.dp)
            ) {
                // Circular DC Avatar
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text("DC", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Column {
                    Text(
                        text = "Professor Dominic",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    Text(
                        text = "marcospereira0208@gmail.com",
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

data class DrawerItemData(
    val title: String,
    val tabIndex: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// ==========================================
// TAB 1: LIBRARY/LECTURES SCREEN
// ==========================================
@Composable
fun LibraryScreen(viewModel: DominicViewModel) {
    val selectedLesson by viewModel.selectedLesson.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val filteredLessons = remember(searchQuery) {
        ContentProvider.modules.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.category.contains(searchQuery, ignoreCase = true) ||
                    it.shortDesc.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header Banner with gradient
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Slate800, Slate700)
                        )
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = "🎓 ACADEMIA DO DESIGN DE CRÉDITO",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold400,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Estude a engenharia financeira real por trás das mesas de análise bancária e domine o mercado de alto valor.",
                        fontSize = 13.sp,
                        color = TextLight,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(13.dp))
        }


        // Search engine field
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                label = { Text("Pesquisar roteiro ou tema...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Gold500) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_search_field"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold500,
                    unfocusedBorderColor = Slate700,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight,
                    focusedContainerColor = Slate800,
                    unfocusedContainerColor = Slate800
                ),
                singleLine = true
            )
        }

        // Horizontal chips module selector
        item {
            Text(
                text = "Selecione o Módulo Técnico:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredLessons.take(3).forEach { lesson ->
                    val isSelected = selectedLesson?.id == lesson.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Gold500 else Slate800)
                            .clickable { viewModel.updateLesson(lesson) }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                            .testTag("chip_lesson_${lesson.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = lesson.emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = lesson.category.split(" ").firstOrNull() ?: "",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Slate900 else TextLight,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredLessons.drop(3).take(3).forEach { lesson ->
                    val isSelected = selectedLesson?.id == lesson.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Gold500 else Slate800)
                            .clickable { viewModel.updateLesson(lesson) }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                            .testTag("chip_lesson_${lesson.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = lesson.emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = lesson.category.split(" ").firstOrNull() ?: "",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Slate900 else TextLight,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Active Lesson Detail Panel
        selectedLesson?.let { lesson ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_lesson_panel")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = lesson.emoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = lesson.category.uppercase(),
                                    fontSize = 11.sp,
                                    color = Gold400,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = lesson.title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextLight
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Divider(color = Slate700)
                        Spacer(modifier = Modifier.height(14.dp))

                        // Introduction
                        Text(
                            text = "💡 O ENSINAMENTO DO PRO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Gold500
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.intro,
                            fontSize = 14.sp,
                            color = TextLight,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Methodology
                        Text(
                            text = "🔧 PASSO A PASSO TÉCNICO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenGrowth
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.methodology,
                            fontSize = 14.sp,
                            color = TextLight,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Practical Example
                        Text(
                            text = "🗣️ CO-ASSINATURA DE VENDAS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Gold400
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.practicalExample,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            color = Gold100,
                            lineHeight = 20.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Slate700.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Secrets list
                        Text(
                            text = "🤫 REGRAS DE OURO EM CAMPO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        lesson.professionalTips.forEach { tip ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(text = "👑", fontSize = 12.sp, modifier = Modifier.padding(end = 6.dp))
                                Text(
                                    text = tip,
                                    fontSize = 13.sp,
                                    color = TextMuted,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 2: OBJECTIONS SCREEN
// ==========================================
@Composable
fun ObjectionsScreen(
    viewModel: DominicViewModel,
    onCopyRequest: (String) -> Unit
) {
    var activeObjectionId by remember { mutableStateOf(ContentProvider.objections.first().id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "🎯 DESTRUIÇÃO DE OBJEÇÕES DE VENDAS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gold500
                )
                Text(
                    text = "Aprenda como reverter as 4 barreiras psicológicas que matam as vendas de assessoria financeira na largada.",
                    fontSize = 13.sp,
                    color = TextMuted,
                    lineHeight = 18.sp
                )
            }
        }

        // Selection Grid list for objections
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentProvider.objections.take(2).forEach { obj ->
                    val isActive = activeObjectionId == obj.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isActive) Gold500 else Slate800)
                            .clickable { activeObjectionId = obj.id }
                            .padding(10.dp)
                            .testTag("tab_obj_${obj.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = obj.objection.replace("“", "").replace("”", ""),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) Slate900 else TextLight,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentProvider.objections.drop(2).take(2).forEach { obj ->
                    val isActive = activeObjectionId == obj.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isActive) Gold500 else Slate800)
                            .clickable { activeObjectionId = obj.id }
                            .padding(10.dp)
                            .testTag("tab_obj_${obj.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = obj.objection.replace("“", "").replace("”", ""),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) Slate900 else TextLight,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Active Objection Breakdown Display
        val selectedObj = ContentProvider.objections.firstOrNull { it.id == activeObjectionId }
        selectedObj?.let { obj ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("objection_breakdown_card")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "DIFICULDADE COMUM",
                            fontSize = 10.sp,
                            color = Gold400,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = obj.objection,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextLight
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Slate700)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Psychology
                        Text(
                            text = "🧠 PSICOLOGIA OCULTA (O QUE ELE SENTE)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = obj.psychology,
                            fontSize = 13.sp,
                            color = TextMuted,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Argument
                        Text(
                            text = "💡 DIRETRIZ QUE CLASSIFICA A DEFESA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenGrowth
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = obj.keyArg,
                            fontSize = 13.sp,
                            color = TextLight,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // ROTEIRO EXATO
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Slate700.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "🗣️ ROTEIRO PROFISSIONAL COMPROMETEDOR",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Gold400
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = obj.exactScript,
                                fontSize = 13.sp,
                                color = Gold100,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onCopyRequest(obj.exactScript) },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold500),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .testTag("copy_script_button_${obj.id}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = Slate900, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copiar Script do Pro", color = Slate900, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 3: COPYWRITING SCREEN
// ==========================================
@Composable
fun CopywritingScreen(
    onCopyRequest: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "✍️ MODELOS DE COPYWRITING & HEADLINES",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gold500
                )
                Text(
                    text = "Roteiros cirúrgicos de marketing projetados pelo Dominic para capturar clientes de alto poder aquisitivo no Instagram e WhatsApp.",
                    fontSize = 13.sp,
                    color = TextMuted,
                    lineHeight = 18.sp
                )
            }
        }

        items(ContentProvider.copyFormulas) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("copy_card_${item.title.hashCode()}")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold400
                    )
                    Text(
                        text = item.subtitle,
                        fontSize = 11.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Slate700)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "📐 ESTRUTURA DA FÓRMULA:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    Text(
                        text = item.formula,
                        fontSize = 12.sp,
                        color = TextLight,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "📝 MODELO APLICADO:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenGrowth
                    )
                    Text(
                        text = item.example,
                        fontSize = 13.sp,
                        color = Gold100,
                        lineHeight = 18.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate700.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "🎯 CTA (CHAMADA PARA AÇÃO):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    Text(
                        text = item.cta,
                        fontSize = 13.sp,
                        color = TextLight,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val fullText = "👑 ${item.title}\n\n👉 Estrutura: ${item.formula}\n\n🎯 Exemplo:\n${item.example}\n\nCTA:\n${item.cta}"
                            onCopyRequest(fullText)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate700),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Gold400, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar Roteiro", color = Gold400, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 4: CPF SCORE SIMULATOR ADVISOR
// ==========================================
@Composable
fun ScoreSimulatorScreen(viewModel: DominicViewModel) {
    val input by viewModel.simulatorInput.collectAsState()
    val result by viewModel.simulatorResult.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "🧠 SIMULADOR DE VIABILIDADE DE CRÉDITO",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gold500
                )
                Text(
                    text = "Mapeie em menos de 10 segundos o CPF e histórico bancário do seu cliente para emitir o diagnóstico como um consultor sênior.",
                    fontSize = 13.sp,
                    color = TextMuted,
                    lineHeight = 18.sp
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "📝 INFORMAÇÕES DE CADASTRO DO CPF",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold400
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Client name input
                    OutlinedTextField(
                        value = input.clientName,
                        onValueChange = { viewModel.updateSimulatorInput(input.copy(clientName = it)) },
                        label = { Text("Nome do cliente analisado", color = TextMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sim_client_name"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = Gold500,
                            unfocusedBorderColor = Slate700,
                            focusedContainerColor = Slate900,
                            unfocusedContainerColor = Slate900
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Toggle Button: Negative points inside database
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.7f)) {
                            Text("Negativações (Serasa/SPC/Boa Vista)?", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.Bold)
                            Text("Dívidas registradas abertamente", fontSize = 11.sp, color = TextMuted)
                        }
                        Switch(
                            checked = input.hasNegativeRegistries,
                            onCheckedChange = { viewModel.updateSimulatorInput(input.copy(hasNegativeRegistries = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Gold500,
                                checkedTrackColor = Gold100,
                                uncheckedThumbColor = Slate500,
                                uncheckedTrackColor = Slate700
                            ),
                            modifier = Modifier.testTag("switch_negative")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Slate700)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Toggle Button: Cartorio protests
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.7f)) {
                            Text("Protestos ativos em cartório?", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.Bold)
                            Text("Títulos protestados em cartório civil", fontSize = 11.sp, color = TextMuted)
                        }
                        Switch(
                            checked = input.hasCartorioProtests,
                            onCheckedChange = { viewModel.updateSimulatorInput(input.copy(hasCartorioProtests = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Gold500,
                                checkedTrackColor = Gold100,
                                uncheckedThumbColor = Slate500,
                                uncheckedTrackColor = Slate700
                            ),
                            modifier = Modifier.testTag("switch_protests")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Slate700)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Select option: Queries frequency
                    Text("Freqüência de simulações/consultas de crédito:", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val frequencies = listOf("Poucas (0 a 2)", "Médias (3 a 5)", "Muitas excessivas")
                        frequencies.forEach { freq ->
                            val isSelected = input.searchFrequency == freq
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Gold500 else Slate900)
                                    .clickable { viewModel.updateSimulatorInput(input.copy(searchFrequency = freq)) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("freq_btn_$freq"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = freq,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Slate900 else TextLight,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Slate700)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Select option: Bank relation levels
                    Text("Classificação de relação atual com bancos:", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val relationshipLevels = listOf("Nenhum", "Básico", "Premium/Alta Renda")
                        relationshipLevels.forEach { lvl ->
                            val isSelected = input.bankRelationship == lvl
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Gold500 else Slate900)
                                    .clickable { viewModel.updateSimulatorInput(input.copy(bankRelationship = lvl)) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("relation_btn_$lvl"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lvl,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Slate900 else TextLight,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.calculateFeasibility() },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold500),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_calculate_feasibility")
                    ) {
                        Text(
                            text = "Calcular Roteiro de Viabilidade",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900
                        )
                    }
                }
            }
        }

        // Output results
        result?.let { res ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("simulator_output_panel")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "DIAGNOSTICO DE ${input.clientName.uppercase().ifEmpty { "CPF" }}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Gold400
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(android.graphics.Color.parseColor(res.colorHex)))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${res.approvalProbability}% Viável",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900
                                )
                            }
                        }

                        Text(
                            text = res.evaluationTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextLight,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = Slate700)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = res.advice,
                            fontSize = 13.sp,
                            color = TextLight,
                            lineHeight = 19.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Slate900, RoundedCornerShape(10.dp))
                                .padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// CHAT SERVICES: CHAT SCREEN WITH DOMINIC CONSULTANT
// ==========================================
@Composable
fun ChatMentorScreen(viewModel: DominicViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val pendingNotification by viewModel.pendingNotification.collectAsState()
    var messageInput by remember { mutableStateOf("") }
    
    // We render the empty state menu if the chat has 1 or fewer messages (default initial message)
    val isWelcomeState = messages.size <= 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
    ) {
        if (isWelcomeState) {
            // ChatGPT Dark Mode - Welcoming layout centered beautifully
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    // Central modern monochrome logo badge
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "D",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp
                        )
                    }
                    
                    Text(
                        text = "Como posso ajudar hoje?",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 16.dp, bottom = 28.dp),
                        textAlign = TextAlign.Center
                    )
                    
                    // ChatGPT 2x2 grid of prompt suggestions
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SuggestionCard(
                                title = "Contornar Objeções",
                                desc = "\"O que falar se acharem caro?\"",
                                modifier = Modifier.weight(1f),
                                onClick = { 
                                    viewModel.sendMessage("Quais são as melhores frases para contornar a objeção de preço 'Tá muito caro'?")
                                }
                            )
                            SuggestionCard(
                                title = "Prazos Limpa Nome",
                                desc = "\"Quanto tempo para baixa?\"",
                                modifier = Modifier.weight(1f),
                                onClick = { 
                                    viewModel.sendMessage("Qual o prazo protocolar que os órgãos e bureaus de crédito têm para dar baixa nas restrições de nome?")
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SuggestionCard(
                                title = "Score de Crédito",
                                desc = "\"Análise e checklist do CPF\"",
                                modifier = Modifier.weight(1f),
                                onClick = { 
                                    viewModel.sendMessage("Estou com um cliente negativado com score baixo. Quais as suas orientações para aprovação de crédito?")
                                }
                            )
                            SuggestionCard(
                                title = "Roteiro de Vendas",
                                desc = "\"Elaborar Copy PAS\"",
                                modifier = Modifier.weight(1f),
                                onClick = { 
                                    viewModel.sendMessage("Por favor, elabore um roteiro ou copy de vendas robusto no modelo PAS para consultor de crédito.")
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Conversational chat log with Dominic
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(messages) { msg ->
                    ChatBubble(msg)
                }

                if (isChatLoading) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "O mentor Dominic está formulando resposta...",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }


        // ChatGPT-mobile identical floating input pill-shaped bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate900)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { 
                // Simulate "selecting" an image for analysis
                val randomImg = listOf("score_verde", "score_vermelho", "extrato_bancario", "registrato_bacen").random()
                viewModel.sendImageAnalysisMessage(randomImg, "Consulta $randomImg")
            }) {
                Icon(Icons.Default.Add, contentDescription = "Anexar Imagem", tint = Gold500)
            }
            OutlinedTextField(
                value = messageInput,
                onValueChange = { messageInput = it },
                placeholder = { Text("Fale com o Dominic...", color = TextMuted, fontSize = 14.sp) },
                shape = RoundedCornerShape(26.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight,
                    focusedBorderColor = Slate700,
                    unfocusedBorderColor = Slate700,
                    focusedContainerColor = Slate800,
                    unfocusedContainerColor = Slate800
                ),
                trailingIcon = {
                    val isNotEmpty = messageInput.isNotBlank()
                    IconButton(
                        onClick = {
                            if (isNotEmpty) {
                                viewModel.sendMessage(messageInput)
                                messageInput = ""
                            }
                        },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(if (isNotEmpty) Color.White else Slate700)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Enviar",
                            tint = if (isNotEmpty) Color.Black else Slate500,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chat_input_field"),
                singleLine = false,
                maxLines = 4
            )
        }

        // Tiny footer notice to prevent confusion
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate900)
                .padding(bottom = 8.dp, top = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "O Dominic pode cometer erros. Verifique informações importantes.",
                fontSize = 10.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!msg.isUser) {
            // Elegant circular Dominic logo badge next to message, matching OpenAI layout
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "D",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        
        // Transparent style for the assistant or sleek dark grey container for the user
        Box(
            modifier = Modifier
                .widthIn(max = if (msg.isUser) 280.dp else 310.dp)
                .then(
                    if (msg.isUser) {
                        Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Slate700)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    } else {
                        Modifier.padding(top = 4.dp, end = 12.dp)
                    }
                )
        ) {
            Column {
                if (!msg.isUser) {
                    Text(
                        text = "Dominic AI",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = msg.text,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextLight
                )
            }
        }
    }
}

@Composable
fun SuggestionCard(
    title: String,
    desc: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Slate800)
            .clickable(onClick = onClick)
            .padding(14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                fontSize = 11.sp,
                color = TextMuted,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun BrainAndFilesScreen(viewModel: DominicViewModel) {
    val context = LocalContext.current
    val ensinamentos by viewModel.allEnsinamentos.collectAsState()
    
    var subTab by remember { mutableStateOf(0) } // 0: Novo Ensinamento, 1: Enviar Arquivo
    
    // Form manual teaching fields
    var manualTitle by remember { mutableStateOf("") }
    var manualContent by remember { mutableStateOf("") }
    
    // Form upload file fields
    var fileTitle by remember { mutableStateOf("") }
    var fileContent by remember { mutableStateOf("") }
    
    val approvedTeachings = ensinamentos.filter { it.status == "APROVADO" }
    val links by viewModel.allLinks.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Cérebro Overview Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cérebro Inteligente do Dominic",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Adicione ensinamentos e envie arquivos para treinar a IA do mentor Dominic, expandindo suas respostas tanto online quanto offline.",
                            fontSize = 12.sp,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Gold500.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${approvedTeachings.size} Conhecimentos Ativos",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Gold400
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(27.dp))
                            .background(Gold500.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🧠",
                            fontSize = 30.sp
                        )
                    }
                }
            }
        }
        
        // Tab selector row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Slate800)
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (subTab == 0) Slate700 else Color.Transparent)
                        .clickable { subTab = 0 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📋 Ensinamento Manual",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (subTab == 0) Color.White else TextMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (subTab == 1) Slate700 else Color.Transparent)
                        .clickable { subTab = 1 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📁 Estudo por Arquivos",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (subTab == 1) Color.White else TextMuted
                    )
                }
            }
        }
        
        // Active SubTab view
        if (subTab == 0) {
            // Form Add manual teaching
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Novo Ensinamento de Inteligência",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        OutlinedTextField(
                            value = manualTitle,
                            onValueChange = { manualTitle = it },
                            placeholder = { Text("Título (Ex: Roteiro Banco Sicredi)", color = TextMuted, fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = Slate700,
                                unfocusedBorderColor = Slate700,
                                focusedContainerColor = Slate900,
                                unfocusedContainerColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        OutlinedTextField(
                            value = manualContent,
                            onValueChange = { manualContent = it },
                            placeholder = { Text("Descreva com detalhes o padrão ou lição técnica financeira...", color = TextMuted, fontSize = 13.sp) },
                            shape = RoundedCornerShape(10.dp),
                            minLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = Slate700,
                                unfocusedBorderColor = Slate700,
                                focusedContainerColor = Slate900,
                                unfocusedContainerColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Button(
                            onClick = {
                                if (manualTitle.isNotBlank() && manualContent.isNotBlank()) {
                                    viewModel.addManualTeaching(manualTitle, manualContent)
                                    manualTitle = ""
                                    manualContent = ""
                                    Toast.makeText(context, "Ensinamento gravado com sucesso!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Preencha todos os campos primeiro!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Slate900),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Adicionar ao Cérebro de Dominic", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            // Form Add Study File
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Enviar / Carregar Arquivos de Estudo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        Text(
                            text = "Pressione um arquivo oficial ou cole os metadados abaixo para realizar o upload:",
                            fontSize = 11.sp,
                            color = TextMuted,
                            lineHeight = 15.sp
                        )
                        
                        // Drag & Drop Area Simulator
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Slate900)
                                .clickable {
                                    Toast.makeText(context, "Para carregar, selecione ou importe um dos arquivos prontos abaixo!", Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "📎 Drag & Drop Files Here", fontSize = 12.sp, color = Gold400, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "Suporta arquivos (TXT, DOC, PDF) até 25MB", fontSize = 10.sp, color = TextMuted)
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Quick official studies list to click & load!
                            val officialFiles = listOf(
                                Triple("BACEN_SCR_Reg.txt", "BACEN SCR Diretrize", "Instruções que regulam a remoção jurídica do histórico do Banco Central do Brasil em Registrato sem apontamento de prejuízos irreversíveis."),
                                Triple("Lei_Margem_14181.pdf", "Superendividamento Lei 14181", "Dispositivos da nova Lei 14.181 que permitem repactuação garantida da base de juros abusiva do CPF."),
                                Triple("Roteiro_Markup.pdf", "Copywriting Conversão Markup", "Script de vendas de Elite para converter leads de alta renda oferecendo planos de assessoria de limite sem objeções.")
                            )
                            
                            officialFiles.forEach { file ->
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.uploadStudyFile(file.second, file.third)
                                            Toast.makeText(context, "Estudo '${file.first}' carregado com sucesso!", Toast.LENGTH_SHORT).show()
                                        },
                                    colors = CardDefaults.cardColors(containerColor = Slate900),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = "📁", fontSize = 18.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = file.first,
                                            fontSize = 9.sp,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Carregar",
                                            fontSize = 8.sp,
                                            color = Gold400,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                        
                        HorizontalDivider(color = Slate700, thickness = 1.dp)
                        
                        Text(
                            text = "Upload Manual de Texto do Arquivo",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        OutlinedTextField(
                            value = fileTitle,
                            onValueChange = { fileTitle = it },
                            placeholder = { Text("Nome do Arquivo (Ex: regulamento.txt)", color = TextMuted, fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = Slate700,
                                unfocusedBorderColor = Slate700,
                                focusedContainerColor = Slate900,
                                unfocusedContainerColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        OutlinedTextField(
                            value = fileContent,
                            onValueChange = { fileContent = it },
                            placeholder = { Text("Copie e cole o conteúdo textual do seu PDF, DOC ou TXT para a IA...", color = TextMuted, fontSize = 13.sp) },
                            shape = RoundedCornerShape(10.dp),
                            minLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = Slate700,
                                unfocusedBorderColor = Slate700,
                                focusedContainerColor = Slate900,
                                unfocusedContainerColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Button(
                            onClick = {
                                if (fileTitle.isNotBlank() && fileContent.isNotBlank()) {
                                    viewModel.uploadStudyFile(fileTitle, fileContent)
                                    fileTitle = ""
                                    fileContent = ""
                                    Toast.makeText(context, "Arquivo de Estudo gravado com sucesso!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Preencha o Título e o Conteúdo do arquivo!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Slate900),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Realizar Upload do Arquivo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        
        // List of learned items
        item {
            Text(
                text = "LINKS ÚTEIS DIRETRIA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        
        // --- Add Link Form ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(12.dp)
            ) {
                var linkLabel by remember { mutableStateOf("") }
                var linkUrl by remember { mutableStateOf("") }
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = linkLabel, onValueChange = { linkLabel = it }, placeholder = { Text("Nome do Link") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = linkUrl, onValueChange = { linkUrl = it }, placeholder = { Text("URL") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { viewModel.addCustomLink(linkLabel, linkUrl); linkLabel = ""; linkUrl = "" }, modifier = Modifier.fillMaxWidth()) { Text("Adicionar Link Útil") }
                }
            }
        }
        
        // --- Links List ---
        items(links) { link ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { /* Open link in browser */ },
                colors = CardDefaults.cardColors(containerColor = Slate700),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = link.label, color = Color.White)
                    IconButton(onClick = { viewModel.deleteCustomLink(link) }) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                    }
                }
            }
        }

        item {
            Text(
                text = "CÉREBRO INTELIGENTE ATUAL",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        
        if (approvedTeachings.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🧠", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "O cérebro do Dominic está no modo padrão.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Adicione ensinamentos acima, importe estudos ou converse livremente para que Dominic filtre insights e decida se quer aprender!",
                            fontSize = 11.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        } else {
            items(approvedTeachings) { teaching ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Badges depending on origin
                                val badgeColor = when (teaching.origem) {
                                    "MANUAL" -> Color(0xFF10B981)
                                    "ARQUIVO" -> Color(0xFF3B82F6)
                                    else -> Color(0xFF8B5CF6)
                                }
                                val badgeText = when (teaching.origem) {
                                    "MANUAL" -> "📋 Ensino"
                                    "ARQUIVO" -> "📁 Arquivo"
                                    else -> "🗣️ Conversa"
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(badgeColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor
                                    )
                                }
                                
                                Text(
                                    text = teaching.titulo,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                            
                            IconButton(
                                onClick = {
                                    viewModel.rejectLearningCandidate(teaching) // simple delete
                                    Toast.makeText(context, "Conhecimento apagado do cérebro!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Limpar ensinamento",
                                    tint = Color.Red.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = teaching.conteudo,
                            fontSize = 11.sp,
                            color = TextLight,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReportGeneratorScreen(viewModel: DominicViewModel) {
    var clientName by remember { mutableStateOf("") }
    var hasRestricoes by remember { mutableStateOf(false) }
    var hasProtestos by remember { mutableStateOf(false) }
    val frequency = "Poucas (0 a 2)"
    val bankRel = "Cooperativa Local"
    
    val report by viewModel.generatedReport.collectAsState()
    val isGenerating by viewModel.isChatLoading.collectAsState()

    LazyColumn(modifier = Modifier.fillMaxSize().background(Slate900).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(text = "Gerador de Relatórios", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Gold500)
        }
        item {
            OutlinedTextField(value = clientName, onValueChange = { clientName = it }, label = { Text("Nome Cliente") }, modifier = Modifier.fillMaxWidth())
        }
        item {
           Row(verticalAlignment = Alignment.CenterVertically) {
               Checkbox(checked = hasRestricoes, onCheckedChange = { hasRestricoes = it })
               Text("Possui Restrições", color = Color.White)
           }
           Row(verticalAlignment = Alignment.CenterVertically) {
               Checkbox(checked = hasProtestos, onCheckedChange = { hasProtestos = it })
               Text("Possui Protestos", color = Color.White)
           }
        }
        item {
            Button(onClick = { viewModel.generatePersonalizedReport(clientName, hasRestricoes, hasProtestos, frequency, bankRel) }) {
                Text(if (isGenerating) "Gerando..." else "Gerar Laudo Dominic")
            }
        }
        report?.let {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Slate800)) {
                    Text(text = it, color = Color.White, modifier = Modifier.padding(16.dp), fontSize = 12.sp)
                }
            }
        }
    }
}

