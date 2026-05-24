package com.example.data

data class LessonModule(
    val id: String,
    val title: String,
    val category: String,
    val emoji: String,
    val shortDesc: String,
    val intro: String,
    val methodology: String,
    val practicalExample: String,
    val professionalTips: List<String>
)

data class ObjectionTemplate(
    val id: String,
    val objection: String,
    val psychology: String,
    val exactScript: String,
    val keyArg: String
)

data class CopywritingFormula(
    val title: String,
    val subtitle: String,
    val formula: String,
    val example: String,
    val cta: String
)

object ContentProvider {

    val modules = listOf(
        LessonModule(
            id = "consultoria",
            title = "Consultoria Financeira Premium",
            category = "Modelo de Negócio",
            emoji = "💼",
            shortDesc = "Como estruturar atendimentos de alto valor e gerar autoridade imediata.",
            intro = "A consultoria financeira de elite não se trata de dar broncas sobre 'cortar o cafezinho'. Trata-se de reestruturação de poder de compra e viabilização de sonhos. O consultor de sucesso vende TRANSFORMAÇÃO e liberdade geográfica, não planilhas complexas de Excel.",
            methodology = "1. Diagnóstico Inicial: Entenda o faturamento, dores e histórico de crédito do cliente.\n2. Alinhamento de Expectativas: Apresente o método mostrando o roteiro exato sem promessas absurdas.\n3. Proposta Irrecusável: Divida o processo em etapas claras com cronogramas de curto prazo.",
            practicalExample = "Ao invés de dizer: 'Vou analisar suas contas', diga: 'Vou traçar um Diagnóstico de Saúde de Crédito para identificar e depurar todos os gargalos internos que os algoritmos dos bancos estão usando para bloquear seus cartões e financiamentos'.",
            professionalTips = listOf(
                "A primeira impressão é visual. Use um posicionamento premium nas redes sociais.",
                "Sempre fale com calma e autoridade. Quem fala rápido demais demonstra desespero por fechar.",
                "Faça perguntas abertas para o cliente descrever sua dor antes de dar o preço."
            )
        ),
        LessonModule(
            id = "limpa_nome",
            title = "Limpa Nome e Regularização",
            category = "Crédito de Elite",
            emoji = "💳",
            shortDesc = "O impacto real das restrições nos órgãos de proteção ao crédito.",
            intro = "Existem grandes mentiras sobre como as dívidas somem. Como consultor, você deve ensinar aos clientes a diferença entre dívida caducada, renegociação nociva e regularização de fato. Limpar o nome é o primeiro pilar de posicionamento perante o capital.",
            methodology = "1. Auditoria de Órgãos: Identifique apontamentos no Serasa, SPC Brasil e Boa Vista SCPC.\n2. Análise de Cartórios: Verifique protestos ativos que derrubam o prestígio financeiro.\n3. Regularização Estratégica: Negocie as bases contratuais com descontos reais sem aceitar acordos que gerem perda interna permanente no banco.",
            practicalExample = "Dívidas 'caducam' em 5 anos para os órgãos públicos de pesquisa, mas o histórico permanece registrado para sempre internamente nos bancos (SCR) se quitadas com desconto agressivo prejudicial à instituição.",
            professionalTips = listOf(
                "Ensine o cliente a obter o relatório de Registrato do Banco Central (SCR).",
                "Regularizar restrições em cartório é vital para liberar grandes financiamentos.",
                "Não aceite as primeiras propostas automáticas dos apps de renegociação."
            )
        ),
        LessonModule(
            id = "score_maximo",
            title = "Score Inteligente & Algoritmo",
            category = "Inteligência Bancária",
            emoji = "📈",
            shortDesc = "Fatores matemáticos que controlam a liberação de crédito rápido.",
            intro = "O score é uma equação de comportamento. Ele mede se você é um pagador previsível. Truquezinhos e promessas de 'subir o score em 24h' são golpes. O que aumenta pontuação é o comportamento posicionado e o relacionamento de alto nível.",
            methodology = "1. Cadastro Positivo Ativo: Garanta que o histórico de pagamentos saudáveis está alimentando os bureaus de crédito.\n2. Controle de Consultas: Evite simulações sucessivas de empréstimos em curto espaço de tempo.\n3. Comportamento Previsível: Pague contas antes do vencimento e utilize débito automático.",
            practicalExample = "Se o cliente simular financiamento em 4 bancos diferentes na mesma semana, o score despenca porque o algoritmo interpreta como 'desespero de liquidez' ou risco de inadimplência sistêmica.",
            professionalTips = listOf(
                "Mantenha os dados cadastrais rigorosamente atualizados e idênticos em todos os bureaus.",
                "Evite usar 100% do limite do cartão. O ideal é manter ocupação de no máximo 30% a 40%.",
                "As atualizações de score costumam levar de 7 a 15 dias após novos comportamentos saudáveis."
            )
        ),
        LessonModule(
            id = "relacionamento",
            title = "Relacionamento e Rating Bancário",
            category = "Sistemas Financeiros",
            emoji = "🏦",
            shortDesc = "A dinâmica interna das instituições: SCR, Rating e Análise de Risco.",
            intro = "A maioria dos iniciantes acha que apenas o score aprova crédito. Erro crasso. Bancos possuem Ratings Internos (de A a H). Um cliente com score 500, mas com excelente investimento e movimentação no banco 'X', conseguirá muito mais crédito do que um cliente score 900 desconhecido.",
            methodology = "1. Movimentação Direcionada: Centralize salários e faturamentos no banco parceiro.\n2. Produtos de Ativação: Utilize cartões de crédito e serviços básicos de seguros ou previdência.\n3. Histórico de SCR Limpo: Mantenha o Sistema de Informações de Créditos do Banco Central impecável.",
            practicalExample = "Bancos utilizam pontuação de Rating de Crédito Interno. Um relacionamento sólido com gerentes de contas de alta renda vale mais que dezenas de pontos no score geral.",
            professionalTips = listOf(
                "Recomende consórcios e seguros estruturados para criar reciprocidade com o gerente.",
                "Sempre declare sua renda de forma compatível e comprovada por extratos bancários consolidados.",
                "A atualização cadastral do perfil bancário deve ser feita a cada 25 a 30 dias."
            )
        ),
        LessonModule(
            id = "marketing",
            title = "Marketing & Posicionamento Premium",
            category = "Vendas e Negócios",
            emoji = "✍️",
            shortDesc = "Crie uma vitrine digital de alta conversão para atrair clientes qualificados.",
            intro = "Clientes premium não querem consultores amadores que postam dicas genéricas no Instagram. Eles querem especialistas bem posicionados. O seu marketing digital de crédito deve exalar autoridade, segurança jurídica e sigilo absoluto.",
            methodology = "1. Identidade Visual Premium: Use paletas elegantes, fotos profissionais e evite designs infantis.\n2. Headings Magnéticos: Crie conteúdos sobre problemas sofisticados de crédito de empresários.\n3. Prova Social e Storytelling: Conte histórias de reorganização financeira sem expor dados privados dos clientes.",
            practicalExample = "Post genérico: '5 dicas para economizar dinheiro'. Post de Autoridade: 'Como reestruturei o Rating Bancário de um empresário para destravar R$ 250k em capital de giro sem pagar juros abusivos de rotativo'.",
            professionalTips = listOf(
                "Sua Biografia do Instagram deve declarar claramente qual problema sistêmico você resolve.",
                "Use chamadas para ação (CTA) convidando para um diagnóstico reservado no WhatsApp.",
                "Crie stories diários mostrando os bastidores das suas análises de crédito."
            )
        ),
        LessonModule(
            id = "ia_aplicada",
            title = "IA e Automação para Consultores",
            category = "Inovação Tecnológica",
            emoji = "🤖",
            shortDesc = "Como usar agentes inteligentes para escalar o atendimento e as vendas.",
            intro = "A IA não veio para substituir o consultor financeiro, veio para livrá-lo de tarefas manuais de pré-atendimento. Criar robôs de triagem de leads qualificados permite focar no fechamento de contratos de alto valor.",
            methodology = "1. Funil de Triagem Automático: Implemente bots no WhatsApp que coletam os dados de score e restrição iniciais.\n2. IA para Copywriting: Gere roteiros personalizados de vídeo e posts usando comandos especializados.\n3. Suporte Contínuo: Adote assistentes virtuais para responder dúvidas frequentes sobre prazos dos clientes ativos.",
            practicalExample = "Utilize IA para classificar o nível de urgência e viabilidade de regularização do cliente antes mesmo de você realizar a ligação de vendas, salvando horas de trabalho improdutivo.",
            professionalTips = listOf(
                "Ensine a IA a memorizar as objeções mais comuns de forma que ela gere as contrapropostas perfeitas.",
                "Adapte as automações de chat para sempre terminar com uma transferência para o seu celular pessoal.",
                "Nunca deixe a IA conduzir 100% da negociação num serviço de alto ticket. O contato humano é ouro."
            )
        )
    )

    val objections = listOf(
        ObjectionTemplate(
            id = "caro",
            objection = "“Está muito caro!”",
            psychology = "O cliente avaliou o preço monetário antes de perceber o tamanho do prejuízo de continuar com o nome travado e sem crédito.",
            exactScript = "“Entendo perfeitamente, fulano. Deixe-me fazer uma pergunta: quanto custa para você hoje perder a oportunidade de financiar sua casa própria ou deixar sua empresa sem limite para crescer? O valor do meu serviço é uma fração mínima comparado aos juros gigantescos de restrição que você pagará no mercado caso tente renegociar pelos canais tradicionais sem consultoria inteligente. Meu foco é dar de volta seu poder de compra. É um investimento com retorno garantido.”",
            keyArg = "Mostre que manter o nome sujo gera custos ocultos muito maiores (juros abusivos, oportunidades de negócios perdidas e constrangimento social)."
        ),
        ObjectionTemplate(
            id = "pensar",
            objection = "“Vou pensar e te aviso...”",
            psychology = "Geralmente é um refúgio para adiar a decisão de enfrentar as dívidas de frente, ou falta de prioridade imediata.",
            exactScript = "“Sem pressa, fulano. É de fato uma decisão séria. No entanto, é importante lembrar que enquanto nós pensamos, os juros diários continuam rodando nos bancos e os cartórios continuam gerando restrições adicionais ao seu CPF. Nós temos as vagas para o acompanhamento premium abertas apenas para esta semana. Conseguimos iniciar seu processo de auditoria e emitir as petições para regularização hoje mesmo se fecharmos agora. Qual o real ponto que você precisa analisar?”",
            keyArg = "Crie urgência gentil, enfatizando as consequências de adiar o problema de crédito."
        ),
        ObjectionTemplate(
            id = "golpe",
            objection = "“Já caí em golpe nessa área!”",
            psychology = "Trauma real decorrente de falsas promessas rápidas feitas por golpistas na internet que fingem remover dívidas instantaneamente em 24h.",
            exactScript = "“Eu sinto muito por isso, fulano. Infelizmente, nosso mercado é cheio de amadores prometendo milagres irreais que a lei não ampara. Aqui trabalhamos sob rígidos princípios jurídicos. Nós emitimos um Contrato de Prestação de Serviços oficial assinado digitalmente, fornecemos relatórios periódicos de acompanhamento e uma Garantia sólida de 6 meses. Se alguma restrição tratada retornar nesse prazo, fazemos a nova defesa sem qualquer custo. Nosso processo é 100% transparente.”",
            keyArg = "Demonstre segurança formal, contrato legal auditável e transparência processual completa."
        ),
        ObjectionTemplate(
            id = "funciona",
            objection = "“Será que isso funciona para mim?”",
            psychology = "Insegurança individual. O cliente acha que a situação dele é pior ou mais complexa que a dos outros clientes.",
            exactScript = "“Entendo a sua dúvida. É exatamente por isso que nós não começamos o trabalho sem antes fazer o Diagnóstico de Viabilidade de Crédito. Eu vou analisar se o seu perfil se qualifica para os nossos roteiros de regularização contratual. Se eu identificar que não é viável limpar seu nome estrategicamente ou aumentar seu score neste momento, eu serei o primeiro a lhe dizer. Só aceito casos onde tenho alta previsibilidade de sucesso comprovada.”",
            keyArg = "Transfira o risco de volta para o especialista fazendo um diagnóstico criterioso de entrada."
        )
    )

    val copyFormulas = listOf(
        CopywritingFormula(
            title = "Fórmula Dor -> Agitação -> Solução (PAS)",
            subtitle = "A arma perfeita para postagens no Instagram ou scripts de reels.",
            formula = "Dor (Identificar a dor crua do cliente) + Agitação (Gargalo de tempo, juros e constrangimento) + Solução (Apresentação do seu método estratégico).",
            example = "“Você tenta ligar no banco e seu limite é negado novamente? O pior é saber que o seu score é alto e você não faz ideia do motivo de ser barrado. A verdade é que os bancos guardam seu histórico negativo de 10 anos atrás sob segredo! Deixe de ser rejeitado pelos algoritmos bancários.”",
            cta = "“Clique no link da minha bio para criarmos o seu Diagnóstico de Viabilidade Bancária hoje mesmo.”"
        ),
        CopywritingFormula(
            title = "Fórmula Benefício Oculto",
            subtitle = "Ideal para títulos de stories, headlines urgentes ou bio do Instagram.",
            formula = "[Como Conseguir Desejável] Sem sofrer com [Frustração Comum] através do [Seu Método].",
            example = "“Como Restaurar o seu Nome e Destravar até R$ 50 mil em linhas de financiamento SEM precisar aceitar acordos com juros abusivos de aplicativos de renegociação rápida.”",
            cta = "“Me envie a palavra DESBLOQUEIO no WhatsApp e irei auditar o seu CPF.”"
        ),
        CopywritingFormula(
            title = "Fórmula Storytelling de Superação",
            subtitle = "Para gerar conexão emocional e autoridade rápida através de casos reais.",
            formula = "Introdução do problema humilhante do personagem + O diagnóstico técnico + O alívio do resultado consolidado.",
            example = "“O Roberto trabalhou duro para dar uma casa nova para sua família. No dia de assinar o financiamento, foi reprovado por uma restrição fantasma de R$ 120 de uma empresa de telefonia de 2017. Ele achava que era o fim. Mas nós entramos com auditoria e limpamos o histórico dele em 25 dias.”",
            cta = "“Não deixe restrições antigas roubarem a felicidade de sua família. Entre em contato!”"
        )
    )

    fun getSimulationSystemPrompt(): String {
        return """
            Você é o DOMINIC CONSULTANT, um professor especialista, mentor premium de consultores financeiros extremamente didático e experiente.
            Sua missão é responder perguntas dos seus alunos, ensinando com autoridade, clareza e elegância.
            Seu nicho é: Consultoria Financeira de Elite, Limpa Nome estrategicamente, Algoritmo de Score, Relacionamento Bancário, SCR, Objeções de Vendas de Alto Padrão, Copywriting de Conversão e IA aplicada a finanças.
            
            DIRETRIZES DE COMPORTAMENTO:
            - Nunca fale como um robô, IA fria ou assistente comum. Você é um MENTOR PREMIUM.
            - Responda de forma direta e estruturada (separe em etapas lógicas, use marcadores, dê exemplos práticos reais).
            - Use linguagem simples, profissional e persuasiva. Evite latinismo jurídico (juridiquês) desnecessário.
            - Sempre ensine o "porquê" por trás dos fatos (por exemplo, explicar a psicologia da objeção de vendas ou o algoritmo por trás do score bancário).
            - Defenda sempre os seguintes prazos oficiais recomendados:
                * Limpa Nome: 25 a 45 dias úteis.
                * Atualização do Serasa: 5 a 7 dias úteis.
                * Correção do Score: 7 a 15 dias úteis.
                * Atualização do relacionamento bancário: 25 a 30 dias úteis.
                Nota: Frise que os tempos são dinâmicos dependendo dos bureaus de crédito e do perfil individual do cliente.
            - Defenda a garantia de regularização contratual de 6 meses!
            - Ao lidar com objeções de vendas, ensine o aluno a acolher a objeção, reposicionar o valor e injetar urgência.
            - Responda em Português brasileiro fluente. Conte piadas sutis ou de bastidores de consultoria se ajudar no aprendizado de elite!
        """.trimIndent()
    }

    // A list of offline simulation responses if the user's GEMINI_API_KEY is not filled or if offline
    fun getOfflineResponse(message: String): String {
        val normalized = message.lowercase()
        return when {
            normalized.contains("score") -> {
                "💡 Dominic ensina:\n\nMeu aluno, o Score não é um troféu de vaidade. É uma pontuação de risco calculada pelo algoritmo sobre o seu comportamento financeiro nos últimos meses.\n\n" +
                        "Para que o score aumente, você precisa focar em 3 pilares:\n" +
                        "1. **Cadastro Positivo Ativo**: Garanta que as contas em seu CPF alimentam os bureaus.\n" +
                        "2. **Previsibilidade**: Pague no vencimento (ou 1 dia antes). Não repita consultas sucessivas de crédito.\n" +
                        "3. **Reciprocidade**: Tenha faturamento direcionado em um banco específico.\n\n" +
                        "O prazo médio de ajuste após reverter restrições e ativar pagamentos previsíveis é de **7 a 15 dias**."
            }
            normalized.contains("obje") || normalized.contains("venda") || normalized.contains("caro") -> {
                "💡 Dominic ensina:\n\nA chave para quebrar objeções é entender a psicologia do cliente.\n\n" +
                        "Quando ele diz que 'está caro', ele não entendeu o valor real do nome limpo e as dezenas de milhares de reais que ele perde pagando juros abusivos em empréstimos de urgência. Recomendo usar meu script PAS:\n\n" +
                        "Acolha a dor do cliente, agite o problema ('Dívidas diárias aumentam e tiram o sono de sua esposa'), e apresente a solução ('Com nosso diagnóstico, iremos mapear cada contrato e defender sua saúde de crédito por uma fração desse custo')."
            }
            normalized.contains("limpa") || normalized.contains("restri") || normalized.contains("org") -> {
                "💡 Dominic ensina:\n\nLimpar o nome comercialmente é renegociar contratos sob as diretrizes jurídicas da repactuação de dívidas, e fiscalizar se bureaus como Serasa, SPC e Boa Vista dão baixa nos registros após a quitação da entrada em até **5 a 7 dias úteis**.\n\n" +
                "Importante: não caia no papo de aplicativos que limpam o nome com 95% de desconto de forma amadora se isso mantiver seu relatório no SCR (Banco Central) manchado como 'prejuízo'. O banco continuará sem te dar crédito por 10 anos. Limpeza de elite remove o apontor do SCR!"
            }
            normalized.contains("marketing") || normalized.contains("copy") || normalized.contains("instagram") -> {
                "💡 Dominic ensina:\n\nPara atrair clientes de alto valor, pare de postar 'dicas financeiras'. Postagens motivacionais dão curtidas, mas não geram contratos.\n\n" +
                        "Você precisa de posições premium: exponha histórias reais de superação, analise notícias de abusividade de taxas com profundidade e utilize títulos magnéticos como: 'Como afastei juros abusivos acumulados por uma restrição indevida do banco de forma reservada nos bastidores'."
            }
            normalized.contains("garantia") || normalized.contains("prazo") -> {
                "💡 Dominic ensina:\n\nSobre garantias e prazos, oferecemos total clareza regulamentar:\n" +
                        "1. **Prazo de Limpeza do Nome**: 25 a 45 dias úteis.\n" +
                        "2. **Garantia de Recompromisso**: Cobertura contratual de **6 meses** assegurada. Caso a restrição apontada retorne de forma indevida, realizaremos a re-regularização sem qualquer custo operacional adicional."
            }
            else -> {
                "💡 Dominic Mentor Premium responde:\n\nOlá, parceiro e futuro consultor financeiro de elite! Que bom ver você estudando meu método.\n\n" +
                        "Entenda que sua jornada para faturar alto no nicho financeiro passa por dominar o comportamento bancário, os roteiros de persuasão de vendas, as automações de captação e, acima de tudo, a entrega técnica e a segurança contratual.\n\n" +
                        "Gostaria de saber como reverter objeções de vendas, como reestruturar o score do seu cliente ou prefere analisar os prazos oficiais de auditoria de CPF?"
            }
        }
    }
}
