package com.example.data.homiletics

import com.example.data.model.HomileticGuide

object HomileticsData {

    val guides: List<HomileticGuide> = listOf(
        HomileticGuide(
            title = "Sermão Expositivo",
            category = "Estruturas Homiléticas",
            description = "O sermão expositivo extrai a mensagem principal e os tópicos diretamente de uma passagem contínua da Escritura, respeitando o contexto bíblico original.",
            outlineExample = listOf(
                "1. O Contexto Histórico e Espiritual da Passagem",
                "2. A Verdade Central Revelada no Texto",
                "3. A Aplicação Prática para a Vida da Igreja Hoje"
            )
        ),
        HomileticGuide(
            title = "Sermão Temático",
            category = "Estruturas Homiléticas",
            description = "Desenvolve um tema bíblico específico (como a Fé, a Oração ou o Perdão) utilizando diversas referências das Escrituras que convergem para o mesmo propósito.",
            outlineExample = listOf(
                "1. A Definição Bíblica do Tema",
                "2. As Consequências e Desafios Revelados na Palavra",
                "3. A Promessa de Deus e os Passos para a Vitória"
            )
        ),
        HomileticGuide(
            title = "Sermão Textual",
            category = "Estruturas Homiléticas",
            description = "Baseia-se em um ou dois versículos curtos, onde cada cláusula ou frase do versículo se torna um dos tópicos principais do sermão.",
            outlineExample = listOf(
                "1. Primeira parte do versículo (O Mandamento ou Diagnóstico)",
                "2. Segunda parte do versículo (A Causa ou O Meio da Graça)",
                "3. Terceira parte do versículo (A Recompensa ou Promessa Eterna)"
            )
        ),
        HomileticGuide(
            title = "Oração, Conclusão e Apelo Eficaz",
            category = "Prática Ministerial",
            description = "A conclusão deve recapitular o coração da mensagem com fervor. O apelo convida os ouvintes a uma decisão prática, arrependimento, entrega ou renovação espiritual.",
            outlineExample = listOf(
                "• Recapitulação: Reforce a ideia principal em uma frase impactante.",
                "• Apelo aos Corações: Convide para entrega, batismo ou consagração.",
                "• Oração Pastoral: Ore especificamente sobre a necessidade exposta."
            )
        ),
        HomileticGuide(
            title = "Exegese e Uso de Versões Históricas (LXX e Vulgata)",
            category = "Pesquisa e Hermenêutica",
            description = "Como enriquecer a pregação expositiva recorrendo à Septuaginta (LXX), à Vulgata Latina de Jerônimo e à canonicidade dos textos sagrados sem sobrecarregar a congregação.",
            outlineExample = listOf(
                "1. Ilumine termos-chave: Mostre como a Septuaginta verteu conceitos messiânicos (ex: 'parthenos' em Is 7:14 ou 'Kyrios' para YHWH).",
                "2. Conecte com o NT: Explique como os apóstolos citaram a Septuaginta para evangelizar o mundo gentílico de fala grega.",
                "3. Ressalte a providência divina: Testemunhe a fidelidade de Deus na preservação inerrante do Cânon e no zelo erudito de Jerônimo ('Hebraica Veritas').",
                "4. Simplicidade pastoral: Use as informações históricas para fortalecer a fé e a reverência pela Palavra, evitando tecnicismos áridos."
            )
        )
    )
}
