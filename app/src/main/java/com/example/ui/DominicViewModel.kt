package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.ContentJson
import com.example.data.ContentProvider
import com.example.data.GeminiRequest
import com.example.data.LessonModule
import com.example.data.PartJson
import com.example.data.RetrofitClient
import com.example.data.database.AppDatabase
import com.example.data.database.Ensinamento
import com.example.data.database.EnsinamentoRepository
import com.example.data.database.CustomLink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val attachedImageId: String? = null // e.g. "score_verde", "score_vermelho", "extrato", "registrato"
)

data class SimulatorInput(
    val clientName: String = "",
    val hasNegativeRegistries: Boolean = true,
    val hasCartorioProtests: Boolean = false,
    val searchFrequency: String = "Poucas (0 a 2)", // "Poucas (0 a 2)", "Médias (3 a 5)", "Muitas excessivas"
    val bankRelationship: String = "Básico" // "Nenhum", "Básico", "Premium/Alta Renda"
)

data class SimulatorResult(
    val approvalProbability: Int,
    val colorHex: String,
    val evaluationTitle: String,
    val advice: String
)

data class PandaVideoLesson(
    val id: String,
    val title: String,
    val description: String,
    val duration: String,
    val category: String,
    val pandaVideoId: String
)

class DominicViewModel(application: Application) : AndroidViewModel(application) {

    // --- Room Repository ---
    private val repository: EnsinamentoRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = EnsinamentoRepository(database.ensinamentoDao(), database.customLinkDao())

        // Auto-populate default helper links if none exist
        viewModelScope.launch {
            try {
                val existing = repository.allLinks.first()
                if (existing.isEmpty()) {
                    repository.insertLink(CustomLink(label = "Serasa Consumidor", url = "https://www.serasa.com.br", iconName = "Security"))
                    repository.insertLink(CustomLink(label = "Registrato BACEN", url = "https://registrato.bcb.gov.br", iconName = "Language"))
                    repository.insertLink(CustomLink(label = "Consumidor Premium.Gov", url = "https://www.consumidor.gov.br", iconName = "Star"))
                }
            } catch (e: Exception) {
                // Initial launch fallback or empty state handled gracefully
            }
        }
    }

    // --- Room Expositions ---
    val allEnsinamentos = repository.allEnsinamentos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allLinks = repository.allLinks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addCustomLink(label: String, url: String) {
        if (label.isBlank() || url.isBlank()) return
        val formattedUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
            "https://$url"
        } else url
        viewModelScope.launch {
            repository.insertLink(CustomLink(label = label, url = formattedUrl))
        }
    }

    fun deleteCustomLink(link: CustomLink) {
        viewModelScope.launch {
            repository.deleteLink(link)
        }
    }

    private val _pendingNotification = MutableStateFlow<Ensinamento?>(null)
    val pendingNotification: StateFlow<Ensinamento?> = _pendingNotification.asStateFlow()

    // --- Chat State ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "Olá, futuro consultor de elite! Eu sou o Dominic Consultant, seu mentor premium. Digite sua dúvida sobre consultoria financeira, score, limpa nome, objeções de vendas ou copy digital, e vamos estruturar seu conhecimento hoje!",
                isUser = false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // --- Educational / Content Selection States ---
    private val _selectedLesson = MutableStateFlow<LessonModule?>(ContentProvider.modules.firstOrNull())
    val selectedLesson: StateFlow<LessonModule?> = _selectedLesson.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // --- Simulator Input State ---
    private val _simulatorInput = MutableStateFlow(SimulatorInput())
    val simulatorInput: StateFlow<SimulatorInput> = _simulatorInput.asStateFlow()

    private val _simulatorResult = MutableStateFlow<SimulatorResult?>(null)
    val simulatorResult: StateFlow<SimulatorResult?> = _simulatorResult.asStateFlow()

    fun updateLesson(lesson: LessonModule) {
        _selectedLesson.value = lesson
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSimulatorInput(input: SimulatorInput) {
        _simulatorInput.value = input
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                text = "Histórico limpo! Sou o Dominic, pronto para uma nova aula focado em finanças, vendas e crédito premium. Qual a primeira dúvida que vamos responder?",
                isUser = false
            )
        )
        _pendingNotification.value = null
    }

    // --- Operations for Dominic's Brain ---
    fun addManualTeaching(title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.insert(
                Ensinamento(
                    titulo = title,
                    conteudo = content,
                    origem = "MANUAL",
                    status = "APROVADO"
                )
            )
        }
    }

    fun uploadStudyFile(fileName: String, fileContent: String) {
        if (fileName.isBlank() || fileContent.isBlank()) return
        viewModelScope.launch {
            repository.insert(
                Ensinamento(
                    titulo = fileName,
                    conteudo = fileContent,
                    origem = "ARQUIVO",
                    status = "APROVADO"
                )
            )
        }
    }

    fun approveLearningCandidate(ensinamento: Ensinamento) {
        viewModelScope.launch {
            repository.update(ensinamento.copy(status = "APROVADO"))
            if (_pendingNotification.value?.id == ensinamento.id) {
                _pendingNotification.value = null
            }
        }
    }

    fun rejectLearningCandidate(ensinamento: Ensinamento) {
        viewModelScope.launch {
            repository.deleteById(ensinamento.id)
            if (_pendingNotification.value?.id == ensinamento.id) {
                _pendingNotification.value = null
            }
        }
    }

    // --- Process Message & Learn ---
    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // 1. Add User message
        _chatMessages.value = _chatMessages.value + ChatMessage(text = text, isUser = true)
        _isChatLoading.value = true

        viewModelScope.launch {
            val apiKey = BuildConfig.GEMINI_API_KEY
            val hasApiKey = apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY"
            
            // Build Contextual Custom System Prompt with User Content
            val approved = repository.getApprovedDirectly()
            val teachingsString = if (approved.isNotEmpty()) {
                approved.joinToString("\n") { "- ${it.titulo}: ${it.conteudo}" }
            } else ""

            val customSystemPrompt = if (teachingsString.isNotEmpty()) {
                """
                    ${ContentProvider.getSimulationSystemPrompt()}
                    
                    REQUISITO CRÍTICO: O aluno adicionou novos ensinamentos e arquivos ao seu cérebro de inteligência. Consulte esses fatos e explique-os com prioridade se a pergunta for correlacionada!
                    
                    CONHECIMENTOS ADICIONAIS DO SEU CÉREBRO EXTERNO:
                    $teachingsString
                """.trimIndent()
            } else {
                ContentProvider.getSimulationSystemPrompt()
            }

            if (hasApiKey) {
                try {
                    // Build history parts and dynamic system instruction
                    val chatHistory = _chatMessages.value.takeLast(10).map { msg ->
                        ContentJson(parts = listOf(PartJson(text = if (msg.isUser) "Aluno: ${msg.text}" else "Dominic: ${msg.text}")))
                    }

                    val request = GeminiRequest(
                        contents = chatHistory,
                        systemInstruction = ContentJson(parts = listOf(PartJson(text = customSystemPrompt)))
                    )

                    val response = RetrofitClient.api.generateContent(apiKey, request)
                    val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                        ?: "Erro: O mentor Dominic não pôde responder a essa pergunta específica."

                    _chatMessages.value = _chatMessages.value + ChatMessage(text = reply, isUser = false)
                    
                    // Learn dynamically from this conversation!
                    analyzeAndExtractInsights(text, reply)
                    
                } catch (e: Exception) {
                    // Fallback slightly if API error
                    val fallback = "Aviso Técnico: Dominic detectou um desvio de conexão ou rate-limit. Mas como seu mentor, deixo uma lição alternativa:\n\n" +
                            ContentProvider.getOfflineResponse(text)
                    _chatMessages.value = _chatMessages.value + ChatMessage(text = fallback, isUser = false)
                } finally {
                    _isChatLoading.value = false
                }
            } else {
                // Return offline response, prioritize searching the approved custom brain
                kotlinx.coroutines.delay(1000) // fake reading delay
                
                val normalizedText = text.lowercase()
                val matchedTeaching = approved.firstOrNull { 
                    normalizedText.contains(it.titulo.lowercase()) || 
                    it.titulo.lowercase().split(" ").any { word -> 
                        word.length > 4 && normalizedText.contains(word) 
                    }
                }

                val reply = if (matchedTeaching != null) {
                    "🧠 Dominic ensina (Cérebro do Dominic):\n\nCom base no ensinamento or arquivo que você carregou para mim, aqui está a diretriz gravada:\n\n*${matchedTeaching.titulo}*\n${matchedTeaching.conteudo}"
                } else {
                    ContentProvider.getOfflineResponse(text)
                }

                _chatMessages.value = _chatMessages.value + ChatMessage(text = reply, isUser = false)
                _isChatLoading.value = false
                
                // Learn dynamically from this offline conversation as well!
                analyzeAndExtractInsights(text, reply)
            }
        }
    }

    private fun analyzeAndExtractInsights(userText: String, aiReply: String) {
        viewModelScope.launch {
            val words = userText.trim().split("\\s+".toRegex())
            if (words.size < 3) return@launch // Skip too short messages
            
            val normalized = userText.lowercase()
            
            // Build dynamic Title candidate based on topics discussed
            val titleCandidate = when {
                normalized.contains("score") -> "Algoritmo de Score Pessoal"
                normalized.contains("objeção") || normalized.contains("caro") || normalized.contains("pensar") -> "Roteiro de Fechamento e Objeções"
                normalized.contains("boleto") -> "Diretrizes de Pagamento de Elite"
                normalized.contains("prazo") || normalized.contains("tempo") -> "Cronograma Protocolar de Bureaus"
                normalized.contains("limpa nome") || normalized.contains("restrição") -> "Doutrina de Reabilitação Cadastral"
                normalized.contains("banco") || normalized.contains("relacionamento") -> "Políticas de Rating Bancário Interno"
                normalized.contains("copy") || normalized.contains("venda") -> "Modelador de Copywriting de Alta Conversão"
                else -> "Ajuste de Comportamento Financeiro"
            }
            
            // Format nice content
            val cleanUserText = userText.replaceFirstChar { it.uppercase() }
            val extractedContent = "Saber Prático extraído da conversa:\n— \"$cleanUserText\"\n\nConceito correspondente:\n— ${aiReply.substringBefore("\n\n").take(150)}..."

            val newEnsinamento = Ensinamento(
                titulo = titleCandidate,
                conteudo = extractedContent,
                origem = "CONVERSA",
                status = "PENDENTE"
            )
            
            val insertedId = repository.insert(newEnsinamento)
            _pendingNotification.value = newEnsinamento.copy(id = insertedId.toInt())
        }
    }

    // --- Action Calculation for Simulator ---
    fun calculateFeasibility() {
        val input = _simulatorInput.value
        viewModelScope.launch {
            _isChatLoading.value = true
            kotlinx.coroutines.delay(800) // simulation loading

            var score = 95
            val reasons = mutableListOf<String>()

            // Deductions
            if (input.hasNegativeRegistries) {
                score -= 30
                reasons.add("Restrições ativas no Serasa/SPC bloqueiam as simulações instantaneamente nas mesas de crédito.")
            } else {
                reasons.add("Sem registros negativos primários. Ótimo ponto de partida!")
            }

            if (input.hasCartorioProtests) {
                score -= 25
                reasons.add("Protestos cartorários reduzem a credibilidade perante as maiores instituições e bloqueiam cartões de alta renda.")
            }

            when (input.searchFrequency) {
                "Médias (3 a 5)" -> {
                    score -= 10
                    reasons.add("Consultas frequentes demonstram urgência anormal na liberação de capital, reduzindo o apetite de risco do banco.")
                }
                "Muitas excessivas" -> {
                    score -= 20
                    reasons.add("Múltiplas simulações nas últimas 72h geraram 'Spam de CPF' no bureau de crédito. Perigo de recusa imediata.")
                }
                else -> {
                    // healthy
                }
            }

            when (input.bankRelationship) {
                "Nenhum" -> {
                    score -= 15
                    reasons.add("Sem relacionamento bancário estruturado. Bancos novos usam tarifas máximas e dão limites mínimos por falta de histórico de depósitos.")
                }
                "Básico" -> {
                    score -= 5
                }
                "Premium/Alta Renda" -> {
                    score += 10
                    reasons.add("Rating bancário favorecido por conta de reciprocidade e volume acumulado no segmento Alta Renda. Grande vantagem de reciprocidade!")
                }
            }

            // Clamping score
            if (score < 10) score = 10
            if (score > 100) score = 100

            val color = when {
                score >= 80 -> "#10B981" // Green
                score >= 50 -> "#F59E0B" // Amber
                else -> "#EF4444" // Red
            }

            val eval = when {
                score >= 80 -> "Excelente viabilidade para limites Premium"
                score >= 50 -> "Risco Moderado — Requer Reestruturação"
                else -> "Risco Agudo — Bloqueio de Crédito Crítico"
            }

            val advice = """
                📋 ROTEIRO DETALHADO RECOMENDADO POR DOMINIC:
                
                ${if (score >= 80) "Excelente! Seu cliente está com o caminho pavimentado. Foque em solicitar upgrades de cartões Black ou Infinite abrindo chamados diretos via reciprocidade." 
                else "Atenção: o CPF do cliente ou seu comportamento de buscas está contaminando a pontuação. Siga estes passos imediatamente:"}
                
                ${reasons.joinToString("\n• ", prefix = "• ")}
                
                🛠️ AÇÃO INTEGRAL EM 3 ETAPAS:
                1. ${if (input.hasNegativeRegistries) "Entre com o protocolo de auditoria e solicite baixa dos apontador em até 45 dias úteis." else "Crie depósitos recorrentes em débito automático para sedimentar a reciprocidade nos bureaus."}
                2. ${if (input.hasCartorioProtests) "Vá até o cartório indicado com a carta de anuência assinada e dê baixa imediata no protesto." else "Mantenha o CPF 'blindado' de novas consultas pelos próximos 15 dias."}
                3. ${if (input.bankRelationship != "Premium/Alta Renda") "Direcione ao menos 60% da renda comprovada por extratos ao banco de foco para aumentar o Rating Interno." else "Estipule cotas mensais de uso de limite a no máximo 30% da renda de faturamento."}
            """.trimIndent()

            _simulatorResult.value = SimulatorResult(
                approvalProbability = score,
                colorHex = color,
                evaluationTitle = eval,
                advice = advice
            )
            _isChatLoading.value = false
        }
    }

    // --- Image Message Analysis ---
    fun sendImageAnalysisMessage(imageId: String, imageTitle: String) {
        _isChatLoading.value = true
        // Add visual user message
        _chatMessages.value = _chatMessages.value + ChatMessage(
            text = "Analisando captura de tela de consulta: $imageTitle",
            isUser = true,
            attachedImageId = imageId
        )
        
        viewModelScope.launch {
            kotlinx.coroutines.delay(1200) // realistic scanning delay
            
            val analysisReply = when (imageId) {
                "score_verde" -> """
                    📊 *ANÁLISE DE SCORE PREMIUM - DOMINIC OUTCOME*
                    
                    *Diagnóstico:* Score de Crédito Excelente (Verde).
                    *Faixa Visualizada:* 820 a 950 pontos de score positivo.
                    
                    *Avaliação de Alta Performance:*
                    O CPF analisado está no topo dos perfis de baixíssimo risco de inadimplência de crédito. No entanto, o algoritmo sugere 'Contaminação de Consultas Recentes' se houver múltiplas buscas.
                    
                    *Directiva de Elite:*
                    1. Execute a *Blindagem do CPF* por 15 dias sem nenhuma simulação de financiamento ou consórcio.
                    2. Faça o agendamento de Upgrades de Cartão Black via canal Private ou correspondência com comprovantes robustos de fluxo bancário.
                """.trimIndent()
                "score_vermelho" -> """
                    ⚠️ *ANÁLISE DE SCORE EM RISCO AGUDO - DOMINIC OUTCOME*
                    
                    *Diagnóstico:* Pontuação Baixa (Vermelho ou Laranja).
                    *Faixa Visualizada:* 150 a 300 pontos com apontamentos de pendências.
                    
                    *Avaliação de Vulnerabilidade:*
                    Apontamentos cadastrais e restrições ativas reduzem a conversão para menos de 15%. Múltiplas buscas geraram 'Spam de CPF'.
                    
                    *Plano de Ação Corretiva:*
                    1. Inicie o Protocolo de Reestruturação: negocie apenas sob as regras da Lei do Superendividamento (Lei 14.181) para expurgar taxas e despesas indevidas.
                    2. Solicite a higienização do histórico de consultas junto ao Serasa/Boa Vista para recuperar em média 120 pontos em 15 dias úteis.
                """.trimIndent()
                "extrato_bancario" -> """
                    📈 *AUDITORIA TRANSACIONAL DE EXTRATO BANCÁRIO PJ/PF*
                    
                    *Diagnóstico:* Fluxo transacional ativo e saudável.
                    *Metadados Extraídos:* Recebíveis recorrentes no débito + saldo médio favorável.
                    
                    *Avaliação de Reciprocidade:*
                    As maiores instituições e bancos cooperativos (Sicredi, Sicoob, Banco do Brasil) dão crédito prioritário para este extrato, superando a utilidade da declaração básica de Imposto de Renda.
                    
                    *Directiva de Elite:*
                    1. Habilite depósitos recorrentes e pague contas de concessionárias (água, luz) com débito direto na conta de foco para subir o rating interno bancário de 1 para 4.
                    2. Cadastre chaves Pix preferenciais no banco de destino para otimizar o algoritmo transacional dos bureaus.
                """.trimIndent()
                "registrato_bacen" -> """
                    🔒 *DOUTRINA DE REMOÇÃO DE REGISTROS IMPEDITIVOS (BACEN SCR)*
                    
                    *Diagnóstico:* Registros de prejuízo financeiro ou renegociação no Registrato.
                    *Status:* Restrição Interna Ativa por atraso antigo.
                    
                    *Análise Consultiva:*
                    Muitos bancos concedem descontos em acordos de liquidação, mas anotam o valor abatido como 'Prejuízo definitivo' no banco de dados do BACEN. Isso atua como uma barreira invisível para novos limites.
                    
                    *Solução Protocolar:*
                    1. Emita o extrato consolidado do SCR atualizado.
                    2. Protocole recurso administrativo formal de retificação de dados no Consumidor.gov, contestando a anotação de prejuízo após quitação integral do acordo transacionado.
                """.trimIndent()
                else -> """
                    🧠 *AVALIAÇÃO DE DOCUMENTAÇÃO DE CRÉDITO*
                    A análise de captura de tela de dados cadastrais foi finalizada pelo cérebro do Dominic.
                    
                    *Requisitos Cumpridos:* Cadastro Positivo Ativo.
                    *Ação Recomendada:* Prossiga com as lições do módulo de estudos para certificar sua tese de crédito.
                """.trimIndent()
            }
            
            _chatMessages.value = _chatMessages.value + ChatMessage(
                text = analysisReply,
                isUser = false
            )
            _isChatLoading.value = false
            
            // Learn from image insights
            analyzeAndExtractInsights("Documento Analisado: $imageTitle", analysisReply)
        }
    }

    // --- Personalized Consulting Report ---
    private val _generatedReport = MutableStateFlow<String?>(null)
    val generatedReport: StateFlow<String?> = _generatedReport.asStateFlow()

    fun generatePersonalizedReport(
        clientName: String,
        hasRestricoes: Boolean,
        hasProtestos: Boolean,
        frequency: String,
        bankRel: String
    ) {
        _isChatLoading.value = true
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000) // simulation latency
            
            val statusLevel = if (hasRestricoes) "RISCO CRÍTICO" else if (hasProtestos) "MODERADO" else "OUTSTANDING / EXCELENTE"
            val estimationScore = if (hasRestricoes) "150 a 320" else if (hasProtestos) "350 a 550" else "750 a 980"
            
            val formattedReport = """
                =================================================
                🏆 CERTIFICADO E DIRETRIZ DE CRÉDITO DESIGNER 🏆
                Emissor Oficial: Dominic Executive Consulting Corp
                =================================================
                
                👤 DADOS E SEGMENTAÇÃO CONTRASTE DO CLIENTE:
                Nome: ${clientName.ifBlank { "Cliente Protocolar" }}
                Apontamentos Activos: ${if (hasRestricoes) "🔴 Restrições Comerciais Ativas" else "🟢 Sem Restrições"}
                Protestos Cartório: ${if (hasProtestos) "🔴 Sim" else "🟢 Não"}
                Buscas Recentes no CPF: $frequency
                Canal de Relacionamento: $bankRel
                
                -------------------------------------------------
                🧠 LAUDO DO ALGORITMO E CRÉDITO:
                • Faixa Estimada Score: $estimationScore pontos
                • Grau de Viabilidade de Limite: $statusLevel
                
                🛠️ PROTOCOLO COMPLEMENTAR DOMINIC EM 30 DIAS:
                
                FASE I - Saneamento e Auditoria Cadastral:
                ${if (hasRestricoes) "• Notificar credores originários exigindo recibos de liquidação e baixa imediata sob pena de sanções aplicáveis." else "• Ativar o Cadastro Positivo do Serasa e habilitar atualização eletrônica automática semanal."}
                
                FASE II - Blindagem de Algoritmo de Consultas:
                ${if (frequency != "Poucas (0 a 2)") "• Bloquear o CPF para novas pesquisas por no mínimo 14 dias úteis. Cada nova busca derruba em média 25 pontos do score." else "• Boas práticas mantidas! Evite realizar novas simulações de financiamento ou empréstimo desnecessárias."}
                
                FASE III - Reciprocidade e Escala de Rating Interno:
                • Direcionar no mínimo 50% dos recebíveis mensais para débito em conta de cooperativa (Sicoob/Sicredi) ou banco comercial parceiro.
                • Contratar microprodutos institucionais garantidos (capitalizações menores de R$ 30, débito programado, seguro residencial básico) para forçar o rating de relacionamento interno de 1 para 4.
                
                =================================================
                Laudo técnico gerado automaticamente em ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}
            """.trimIndent()
            
            _generatedReport.value = formattedReport
            _isChatLoading.value = false
        }
    }
    
    fun clearReport() {
        _generatedReport.value = null
    }

    // --- Panda Video System ---
    private val videoPrefs = getApplication<Application>().getSharedPreferences("dominic_video_prefs", android.content.Context.MODE_PRIVATE)

    private val _completedVideoIds = MutableStateFlow<Set<String>>(emptySet())
    val completedVideoIds: StateFlow<Set<String>> = _completedVideoIds.asStateFlow()

    private val _customVideoLessons = MutableStateFlow<List<PandaVideoLesson>>(emptyList())
    val customVideoLessons: StateFlow<List<PandaVideoLesson>> = _customVideoLessons.asStateFlow()

    init {
        loadVideoPreferences()
    }

    private fun loadVideoPreferences() {
        val completed = videoPrefs.getStringSet("completed_ids", emptySet()) ?: emptySet()
        _completedVideoIds.value = completed

        val serialized = videoPrefs.getString("custom_lessons", "") ?: ""
        if (serialized.isNotEmpty()) {
            val list = mutableListOf<PandaVideoLesson>()
            val parts = serialized.split("###")
            for (p in parts) {
                if (p.isBlank()) continue
                val fields = p.split("##")
                if (fields.size >= 6) {
                    list.add(
                        PandaVideoLesson(
                            id = fields[0],
                            title = fields[1],
                            description = fields[2],
                            duration = fields[3],
                            category = fields[4],
                            pandaVideoId = fields[5]
                        )
                    )
                }
            }
            _customVideoLessons.value = list
        }
    }

    fun toggleVideoCompleted(videoId: String) {
        val current = _completedVideoIds.value.toMutableSet()
        if (current.contains(videoId)) {
            current.remove(videoId)
        } else {
            current.add(videoId)
        }
        _completedVideoIds.value = current
        videoPrefs.edit().putStringSet("completed_ids", current).apply()
    }

    fun addCustomVideoLesson(title: String, description: String, duration: String, category: String, pandaVideoId: String) {
        if (title.isBlank() || pandaVideoId.isBlank()) return
        val id = "custom_" + System.currentTimeMillis()
        val cleanedDuration = if (duration.isBlank()) "10:00" else duration
        val cleanedCategory = if (category.isBlank()) "Customizado" else category
        
        val newLesson = PandaVideoLesson(
            id = id,
            title = title,
            description = description,
            duration = cleanedDuration,
            category = cleanedCategory,
            pandaVideoId = pandaVideoId
        )
        
        val current = _customVideoLessons.value.toMutableList()
        current.add(newLesson)
        _customVideoLessons.value = current

        // Save serialized
        val serialized = current.joinToString("###") {
            "${it.id}##${it.title}##${it.description}##${it.duration}##${it.category}##${it.pandaVideoId}"
        }
        videoPrefs.edit().putString("custom_lessons", serialized).apply()
    }

    fun deleteCustomVideoLesson(videoId: String) {
        val current = _customVideoLessons.value.filter { it.id != videoId }
        _customVideoLessons.value = current
        val serialized = current.joinToString("###") {
            "${it.id}##${it.title}##${it.description}##${it.duration}##${it.category}##${it.pandaVideoId}"
        }
        videoPrefs.edit().putString("custom_lessons", serialized).apply()
        
        // Also remove completed status if present
        if (_completedVideoIds.value.contains(videoId)) {
            val updatedCompleted = _completedVideoIds.value.filter { it != videoId }.toSet()
            _completedVideoIds.value = updatedCompleted
            videoPrefs.edit().putStringSet("completed_ids", updatedCompleted).apply()
        }
    }
}
