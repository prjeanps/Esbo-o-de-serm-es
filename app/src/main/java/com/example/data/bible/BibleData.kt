package com.example.data.bible

import com.example.data.model.BibleBook
import com.example.data.model.BibleVerse
import com.example.data.model.Testament

object BibleData {

    val books: List<BibleBook> = listOf(
        // Antigo Testamento - Pentateuco
        BibleBook("GEN", "Gênesis", "Gn", Testament.OLD, 50, "Pentateuco"),
        BibleBook("EXO", "Êxodo", "Êx", Testament.OLD, 40, "Pentateuco"),
        BibleBook("LEV", "Levítico", "Lv", Testament.OLD, 27, "Pentateuco"),
        BibleBook("NUM", "Números", "Nm", Testament.OLD, 36, "Pentateuco"),
        BibleBook("DEU", "Deuteronômio", "Dt", Testament.OLD, 34, "Pentateuco"),

        // Históricos
        BibleBook("JOS", "Josué", "Js", Testament.OLD, 24, "Históricos"),
        BibleBook("JDG", "Juízes", "Jz", Testament.OLD, 21, "Históricos"),
        BibleBook("RUT", "Rute", "Rt", Testament.OLD, 4, "Históricos"),
        BibleBook("1SA", "1 Samuel", "1Sm", Testament.OLD, 31, "Históricos"),
        BibleBook("2SA", "2 Samuel", "2Sm", Testament.OLD, 24, "Históricos"),
        BibleBook("1KI", "1 Reis", "1Rs", Testament.OLD, 22, "Históricos"),
        BibleBook("2KI", "2 Reis", "2Rs", Testament.OLD, 25, "Históricos"),
        BibleBook("1CH", "1 Crônicas", "1Cr", Testament.OLD, 29, "Históricos"),
        BibleBook("2CH", "2 Crônicas", "2Cr", Testament.OLD, 36, "Históricos"),
        BibleBook("EZR", "Esdras", "Ed", Testament.OLD, 10, "Históricos"),
        BibleBook("NEH", "Neemias", "Ne", Testament.OLD, 13, "Históricos"),
        BibleBook("EST", "Ester", "Et", Testament.OLD, 10, "Históricos"),

        // Poéticos
        BibleBook("JOB", "Jó", "Jó", Testament.OLD, 42, "Poéticos"),
        BibleBook("PSA", "Salmos", "Sl", Testament.OLD, 150, "Poéticos"),
        BibleBook("PRO", "Provérbios", "Pv", Testament.OLD, 31, "Poéticos"),
        BibleBook("ECC", "Eclesiastes", "Ec", Testament.OLD, 12, "Poéticos"),
        BibleBook("SNG", "Cantares", "Ct", Testament.OLD, 8, "Poéticos"),

        // Profetas Maiores
        BibleBook("ISA", "Isaías", "Is", Testament.OLD, 66, "Profetas Maiores"),
        BibleBook("JER", "Jeremias", "Jr", Testament.OLD, 52, "Profetas Maiores"),
        BibleBook("LAM", "Lamentações", "Lm", Testament.OLD, 5, "Profetas Maiores"),
        BibleBook("EZK", "Ezequiel", "Ez", Testament.OLD, 48, "Profetas Maiores"),
        BibleBook("DAN", "Daniel", "Dn", Testament.OLD, 12, "Profetas Maiores"),

        // Profetas Menores
        BibleBook("HOS", "Oseias", "Os", Testament.OLD, 14, "Profetas Menores"),
        BibleBook("JOL", "Joel", "Jl", Testament.OLD, 3, "Profetas Menores"),
        BibleBook("AMO", "Amós", "Am", Testament.OLD, 9, "Profetas Menores"),
        BibleBook("OBA", "Obadias", "Ob", Testament.OLD, 1, "Profetas Menores"),
        BibleBook("JON", "Jonas", "Jn", Testament.OLD, 4, "Profetas Menores"),
        BibleBook("MIC", "Miqueias", "Mq", Testament.OLD, 7, "Profetas Menores"),
        BibleBook("NAM", "Naum", "Na", Testament.OLD, 3, "Profetas Menores"),
        BibleBook("HAB", "Habacuque", "Hc", Testament.OLD, 3, "Profetas Menores"),
        BibleBook("ZEP", "Sofonias", "Sf", Testament.OLD, 3, "Profetas Menores"),
        BibleBook("HAG", "Ageu", "Ag", Testament.OLD, 2, "Profetas Menores"),
        BibleBook("ZEC", "Zacarias", "Zc", Testament.OLD, 14, "Profetas Menores"),
        BibleBook("MAL", "Malaquias", "Ml", Testament.OLD, 4, "Profetas Menores"),

        // Novo Testamento - Evangelhos
        BibleBook("MAT", "Mateus", "Mt", Testament.NEW, 28, "Evangelhos"),
        BibleBook("MRK", "Marcos", "Mc", Testament.NEW, 16, "Evangelhos"),
        BibleBook("LUK", "Lucas", "Lc", Testament.NEW, 24, "Evangelhos"),
        BibleBook("JHN", "João", "Jo", Testament.NEW, 21, "Evangelhos"),

        // Histórico do NT
        BibleBook("ACT", "Atos dos Apóstolos", "At", Testament.NEW, 28, "Histórico"),

        // Epístolas Paulinas
        BibleBook("ROM", "Romanos", "Rm", Testament.NEW, 16, "Epístolas Paulinas"),
        BibleBook("1CO", "1 Coríntios", "1Co", Testament.NEW, 16, "Epístolas Paulinas"),
        BibleBook("2CO", "2 Coríntios", "2Co", Testament.NEW, 13, "Epístolas Paulinas"),
        BibleBook("GAL", "Gálatas", "Gl", Testament.NEW, 6, "Epístolas Paulinas"),
        BibleBook("EPH", "Efésios", "Ef", Testament.NEW, 6, "Epístolas Paulinas"),
        BibleBook("PHP", "Filipenses", "Fp", Testament.NEW, 4, "Epístolas Paulinas"),
        BibleBook("COL", "Colossenses", "Cl", Testament.NEW, 4, "Epístolas Paulinas"),
        BibleBook("1TH", "1 Tessalonicenses", "1Ts", Testament.NEW, 5, "Epístolas Paulinas"),
        BibleBook("2TH", "2 Tessalonicenses", "2Ts", Testament.NEW, 3, "Epístolas Paulinas"),
        BibleBook("1TI", "1 Timóteo", "1Tm", Testament.NEW, 6, "Epístolas Pastorais"),
        BibleBook("2TI", "2 Timóteo", "2Tm", Testament.NEW, 4, "Epístolas Pastorais"),
        BibleBook("TIT", "Tito", "Tt", Testament.NEW, 3, "Epístolas Pastorais"),
        BibleBook("PHM", "Filemom", "Fm", Testament.NEW, 1, "Epístolas Paulinas"),

        // Epístolas Gerais
        BibleBook("HEB", "Hebreus", "Hb", Testament.NEW, 13, "Epístolas Gerais"),
        BibleBook("JAS", "Tiago", "Tg", Testament.NEW, 5, "Epístolas Gerais"),
        BibleBook("1PE", "1 Pedro", "1Pe", Testament.NEW, 5, "Epístolas Gerais"),
        BibleBook("2PE", "2 Pedro", "2Pe", Testament.NEW, 3, "Epístolas Gerais"),
        BibleBook("1JN", "1 João", "1Jo", Testament.NEW, 5, "Epístolas Gerais"),
        BibleBook("2JN", "2 João", "2Jo", Testament.NEW, 1, "Epístolas Gerais"),
        BibleBook("3JN", "3 João", "3Jo", Testament.NEW, 1, "Epístolas Gerais"),
        BibleBook("JUD", "Judas", "Jd", Testament.NEW, 1, "Epístolas Gerais"),

        // Profético
        BibleBook("REV", "Apocalipse", "Ap", Testament.NEW, 22, "Profético")
    )

    // Key verses indexed by theme & book for instant preaching preparation & study
    val keyVerses: List<BibleVerse> = listOf(
        // Pregação e Ministério
        BibleVerse(
            "2 Timóteo", 4, 2,
            "Prega a palavra, insta a tempo e fora de tempo, redargue, repreende, exorta, com toda a longanimidade e doutrina.",
            "Pregação"
        ),
        BibleVerse(
            "2 Timóteo", 2, 15,
            "Procura apresentar-te a Deus aprovado, como obreiro que não tem de que se envergonhar, que maneja bem a palavra da verdade.",
            "Pregação"
        ),
        BibleVerse(
            "Romanos", 10, 14,
            "Como, pois, invocarão aquele em quem não creram? E como crerão naquele de quem não ouviram? E como ouvirão, se não há quem pregue?",
            "Pregação"
        ),
        BibleVerse(
            "Romanos", 10, 17,
            "De sorte que a fé é pelo ouvir, e o ouvir pela palavra de Deus.",
            "Fé"
        ),
        BibleVerse(
            "Jeremias", 1, 9,
            "E estendeu o Senhor a sua mão, e tocou-me na boca; e disse-me o Senhor: Eis que ponho as minhas palavras na tua boca!",
            "Ministério"
        ),
        BibleVerse(
            "1 Coríntios", 9, 16,
            "Porque, se anuncio o evangelho, não tenho de que me gloriar, pois me é imposta essa obrigação; e ai de mim, se não anunciar o evangelho!",
            "Pregação"
        ),

        // Salvação e Graça
        BibleVerse(
            "João", 3, 16,
            "Porque Deus amou o mundo de tal maneira que deu o seu Filho unigênito, para que todo aquele que nele crê não pereça, mas tenha a vida eterna.",
            "Salvação"
        ),
        BibleVerse(
            "Efésios", 2, 8,
            "Porque pela graça sois salvos, por meio da fé; e isto não vem de vós, é dom de Deus.",
            "Graça"
        ),
        BibleVerse(
            "Romanos", 5, 1,
            "Tendo sido, pois, justificados pela fé, temos paz com Deus, por nosso Senhor Jesus Cristo.",
            "Salvação"
        ),
        BibleVerse(
            "Romanos", 8, 1,
            "Portanto, agora nenhuma condenação há para os que estão em Cristo Jesus, que não andam segundo a carne, mas segundo o Espírito.",
            "Graça"
        ),
        BibleVerse(
            "Romanos", 8, 38,
            "Porque estou certo de que, nem a morte, nem a vida, nem os anjos, nem os principados, nem as potestades, nem o presente, nem o porvir nos poderá separar do amor de Deus.",
            "Amor de Deus"
        ),
        BibleVerse(
            "2 Coríntios", 5, 17,
            "Assim que, se alguém está em Cristo, nova criatura é; as coisas velhas já passaram; eis que tudo se fez novo.",
            "Nova Vida"
        ),
        BibleVerse(
            "Tito", 2, 11,
            "Porque a graça de Deus se há manifestado, trazendo salvação a todos os homens.",
            "Graça"
        ),

        // Oração e Dependência de Deus
        BibleVerse(
            "Filipenses", 4, 6,
            "Não estejais inquietos por coisa alguma; antes as vossas petições sejam em tudo conhecidas diante de Deus pela oração e súplica, com ação de graças.",
            "Oração"
        ),
        BibleVerse(
            "Jeremias", 33, 3,
            "Clama a mim, e responder-te-ei, e anunciar-te-ei coisas grandes e firmes que não sabes.",
            "Oração"
        ),
        BibleVerse(
            "Salmos", 91, 1,
            "Aquele que habita no esconderijo do Altíssimo, à sombra do Onipotente descansará.",
            "Confiança"
        ),
        BibleVerse(
            "Salmos", 23, 1,
            "O Senhor é o meu pastor, nada me faltará.",
            "Provisão"
        ),
        BibleVerse(
            "Salmos", 46, 1,
            "Deus é o nosso refúgio e fortaleza, socorro bem presente na angústia.",
            "Proteção"
        ),
        BibleVerse(
            "Salmos", 121, 1,
            "Levantarei os meus olhos para os montes, de onde vem o meu socorro. O meu socorro vem do Senhor que fez o céu e a terra.",
            "Socorro"
        ),
        BibleVerse(
            "1 Tessalonicenses", 5, 17,
            "Orai sem cessar. Em tudo dai graças, porque esta é a vontade de Deus em Cristo Jesus para convosco.",
            "Oração"
        ),

        // Fé e Esperança
        BibleVerse(
            "Hebreus", 11, 1,
            "Ora, a fé é o firme fundamento das coisas que se esperam, e a prova das coisas que se não veem.",
            "Fé"
        ),
        BibleVerse(
            "Hebreus", 11, 6,
            "Sem fé é impossível agradar-lhe; porque é necessário que aquele que se aproxima de Deus creia que ele existe, e que é galardoador dos que o buscam.",
            "Fé"
        ),
        BibleVerse(
            "Isaías", 40, 31,
            "Mas os que esperam no Senhor renovarão as forças, subirão com asas como águias; correrão, e não se cansarão; caminharão, e não se fatigarão.",
            "Esperança"
        ),
        BibleVerse(
            "Isaías", 41, 10,
            "Não temas, porque eu sou contigo; não te assombres, porque eu sou teu Deus; eu te fortaleço, e te ajudo, e te sustento com a destra da minha justiça.",
            "Encorajamento"
        ),
        BibleVerse(
            "Filipenses", 4, 13,
            "Posso todas as coisas naquele que me fortalece.",
            "Vitória"
        ),
        BibleVerse(
            "Josué", 1, 9,
            "Não to mandei eu? Esforça-te, e tem bom ânimo; não temas, nem te espantes; porque o Senhor teu Deus é contigo, por onde quer que andares.",
            "Coragem"
        ),

        // Santidade, Vida Cristã e Família
        BibleVerse(
            "1 Pedro", 1, 16,
            "Porquanto está escrito: Sede santos, porque eu sou santo.",
            "Santidade"
        ),
        BibleVerse(
            "Gálatas", 5, 22,
            "Mas o fruto do Espírito é: amor, gozo, paz, longanimidade, benignidade, bondade, fé, mansidão, temperança.",
            "Vida Cristã"
        ),
        BibleVerse(
            "Mateus", 5, 14,
            "Vós sois a luz do mundo; não se pode esconder uma cidade edificada sobre um monte.",
            "Testemunho"
        ),
        BibleVerse(
            "Mateus", 6, 33,
            "Mas, buscai primeiro o reino de Deus, e a sua justiça, e todas estas coisas vos serão acrescentadas.",
            "Prioridade"
        ),
        BibleVerse(
            "Provérbios", 3, 5,
            "Confia no Senhor de todo o teu coração, e não te estribes no teu próprio entendimento.",
            "Sabedoria"
        ),
        BibleVerse(
            "Provérbios", 22, 6,
            "Instrui o menino no caminho em que deve andar, e até quando envelhecer não se desviará dele.",
            "Família"
        ),
        BibleVerse(
            "Josué", 24, 15,
            "Porém eu e a minha casa serviremos ao Senhor.",
            "Família"
        ),

        // Apelo e Convite
        BibleVerse(
            "Mateus", 11, 28,
            "Vinde a mim, todos os que estais cansados e oprimidos, e eu vos aliviarei.",
            "Apelo"
        ),
        BibleVerse(
            "Apocalipse", 3, 20,
            "Eis que estou à porta, e bato; se alguém ouvir a minha voz, e abrir a porta, entrarei em sua casa, e com ele cearei, e ele comigo.",
            "Apelo"
        ),
        BibleVerse(
            "Isaías", 55, 6,
            "Buscai ao Senhor enquanto se pode achar, invocai-o enquanto está perto.",
            "Apelo"
        ),
        BibleVerse(
            "2 Coríntios", 6, 2,
            "Eis aqui agora o tempo aceitável, eis aqui agora o dia da salvação.",
            "Apelo"
        ),
        BibleVerse(
            "Lucas", 19, 10,
            "Porque o Filho do homem veio buscar e salvar o que se havia perdido.",
            "Salvação"
        ),
        BibleVerse(
            "Provérbios", 28, 13,
            "O que encobre as suas transgressões nunca prosperará, mas o que as confessa e deixa, alcançará misericórdia.",
            "Arrependimento"
        )
    )

    fun searchVerses(query: String): List<BibleVerse> {
        if (query.isBlank()) return keyVerses
        val q = query.trim().lowercase()
        return keyVerses.filter { verse ->
            verse.text.lowercase().contains(q) ||
            verse.book.lowercase().contains(q) ||
            verse.theme.lowercase().contains(q) ||
            verse.reference.lowercase().contains(q)
        }
    }

    val availableThemes: List<String> = listOf(
        "Todos", "Pregação", "Salvação", "Graça", "Oração", "Fé", "Esperança",
        "Amor de Deus", "Santidade", "Família", "Apelo", "Vida Cristã"
    )
}
