package com.example.data.bible

import com.example.data.model.CanonFact
import com.example.data.model.CanonTextComparison
import com.example.data.model.CanonTimelineEvent
import com.example.data.model.CanonTopic
import com.example.data.model.HistoricalQuote

object CanonHistoryData {

    val topics: List<CanonTopic> = listOf(
        CanonTopic(
            id = "canon",
            title = "O Cânon Bíblico",
            subtitle = "A Coleção Normativa dos Livros Sagrados e Inspirados",
            era = "c. 1400 a.C. a 397 d.C.",
            originalLanguage = "Hebraico, Aramaico e Grego Koiné",
            keyFigures = "Moisés, Esdras, Atanásio de Alexandria, Concílio de Hipona e Cartago",
            summary = "O termo 'Cânon' deriva do hebraico 'qāneh' (junco/cana) e do grego 'kanōn' (vara de medir, régua ou padrão normativo). Na teologia cristã, o Cânon Bíblico designa a lista fechada e divinamente inspirada dos livros que constituem a regra infalível de fé e conduta para o povo de Deus.",
            keyFacts = listOf(
                CanonFact(
                    title = "Significado Etimológico e Teológico",
                    description = "Em Gálatas 6:16, Paulo utiliza a palavra 'kanōn' como 'regra de vida'. O cânon não conferiu autoridade aos livros; antes, a Igreja apenas reconheceu a autoridade inerente e a inspiração divina que esses livros já possuíam desde sua redação original pelo sopro do Espírito Santo (2 Tm 3:16)."
                ),
                CanonFact(
                    title = "O Cânon do Antigo Testamento (Tanakh)",
                    description = "O cânon judaico clássico é composto por 24 livros no cômputo hebraico (equivalentes aos nossos 39 livros), divididos na tríplice estrutura: Torá (A Lei), Nevi'im (Os Profetas) e Ketuvim (Os Escritos). Jesus autentica solenemente essa mesma divisão em Lucas 24:44: 'era necessário que se cumprisse tudo o que de mim estava escrito na Lei de Moisés, nos Profetas e nos Salmos'."
                ),
                CanonFact(
                    title = "Critérios Históricos de Canonicidade do NT",
                    description = "A Igreja Primitiva aplicou quatro critérios rigorosos: (1) Apostolicidade: escrito por um apóstolo ou associado apostólico direto; (2) Ortodoxia: conformidade absoluta com a regra da fé cristã; (3) Catolicidade e Uso Litúrgico: recepção e leitura contínua pelas congregações em todo o mundo mediterrâneo; (4) Inspiração e Eficácia Espiritual: o testemunho interno do Espírito Santo gerando poder transformador."
                ),
                CanonFact(
                    title = "Homologoumena vs. Antilegomena",
                    description = "Eusébio de Cesárea (séc. IV) categorizou os livros em: 'Homologoumena' (universalmente reconhecidos sem disputa: 4 Evangelhos, Atos, 13 cartas paulinas, 1 Pedro, 1 João) e 'Antilegomena' (inicialmente debatidos por cautela canônica: Hebreus, Tiago, 2 Pedro, 2 e 3 João, Judas e Apocalipse). Com o tempo e averiguação apostólica rigorosa, todos os 27 livros foram integralmente confirmados."
                ),
                CanonFact(
                    title = "A Fixação Definitiva dos 27 Livros",
                    description = "A 39ª Carta Festal de Atanásio de Alexandria (367 d.C.) é o primeiro documento histórico preservado que lista com exatidão os 27 livros do Novo Testamento como o cânon canônico exclusivo. Os Concílios de Hipona (393 d.C.) e Cartago (397 d.C.) ratificaram publicamente essa lista para todo o Ocidente cristão."
                ),
                CanonFact(
                    title = "Cânon Protestante vs. Cânon Católico e Ortodoxo",
                    description = "O Cânon Protestante contém 66 livros (39 do AT + 27 do NT), fundamentando-se estritamente no cânon hebraico reconhecido pelos judeus e por Jesus. A Igreja Católica Romana incluiu 7 livros deuterocanônicos (Tobias, Judite, 1 e 2 Macabeus, Sabedoria, Eclesiástico/Sirácida e Baruque, além de acréscimos a Daniel e Ester) formalmente no Concílio de Trento (1546)."
                )
            ),
            theologicalSignificance = "O cânon é a salvaguarda da revelação bíblica contra heresias e falsificações gnósticas. Garante ao pregador e à congregação que temos em mãos a Palavra completa, suficiente e inerrante de Deus, sem nada a acrescentar ou subtrair (Apocalipse 22:18-19).",
            quotes = listOf(
                HistoricalQuote(
                    author = "Atanásio de Alexandria",
                    source = "39ª Carta Festal (367 d.C.)",
                    text = "Nestes livros somente é proclamada a doutrina da piedade. Que ninguém acrescente nada a eles, nem tire nada deles."
                ),
                HistoricalQuote(
                    author = "F.F. Bruce",
                    source = "The Canon of Scripture",
                    text = "A Igreja não criou o cânon bíblico mais do que os astrônomos criaram as constelações. A Igreja meramente reconheceu aquilo que Deus já havia determinado."
                )
            ),
            practicalApplication = "Na pregação, enfatize a autoridade suprema e suficiente das Escrituras (Sola Scriptura). Ensine a congregação a confiar plenamente na integridade histórica e na preservação providencial do texto bíblico."
        ),

        CanonTopic(
            id = "septuagint",
            title = "A Septuaginta (LXX)",
            subtitle = "A Tradução Grega que Preparou o Caminho para o Evangelho",
            era = "c. 285 a.C. a 150 a.C.",
            originalLanguage = "Grego Koiné (traduzido do Hebraico antigo)",
            keyFigures = "Ptolomeu II Filadelfo, Demétrio de Faleros, os 72 eruditos judeus",
            summary = "A Septuaginta (abreviada pelos algarismos romanos 'LXX' - Setenta) é a tradução mais antiga e influente do Antigo Testamento hebraico para o grego Koiné, realizada em Alexandria, no Egito. Ela foi a Bíblia da Diáspora judaica, dos apóstolos, dos evangelistas e da Igreja Primitiva.",
            keyFacts = listOf(
                CanonFact(
                    title = "Origem Histórica em Alexandria",
                    description = "Com a conquista do Oriente Médio por Alexandre, o Grande, o grego Koiné tornou-se a língua franca internacional. Em Alexandria, onde vivia a maior comunidade judaica fora da Judeia, muitos judeus já não dominavam o hebraico. Sob o patrocínio do rei Ptolomeu II Filadelfo para a célebre Biblioteca de Alexandria, iniciou-se a tradução da Torá por volta de 285-250 a.C."
                ),
                CanonFact(
                    title = "A Tradição dos 70 Sábios (LXX)",
                    description = "Segundo a célebre 'Carta de Aristeias' e o historiador Flávio Josefo, 72 eruditos judeus (seis de cada uma das doze tribos de Israel) foram enviados pelo Sumo Sacerdote de Jerusalém para traduzir as Escrituras para o grego. O número foi arredondado para 'Setenta', gerando o nome Septuaginta e a sigla clássica 'LXX'."
                ),
                CanonFact(
                    title = "A Bíblia dos Escritores do Novo Testamento",
                    description = "A esmagadora maioria das citações do Antigo Testamento feitas no Novo Testamento (cerca de 80% das mais de 300 citações explícitas) coincide palavra por palavra com o texto da Septuaginta, e não com o Texto Massorético hebraico medieval. Os apóstolos pregaram aos gentios usando a LXX como texto sagrado compreensível."
                ),
                CanonFact(
                    title = "O Impacto do Vocabulário Messiânico e Cristológico",
                    description = "A Septuaginta forneceu o vocabulário teológico que o Novo Testamento usou para proclamar Cristo: traduziu o hebraico 'Mashiach' por 'Christos' (O Ungido); traduziu o tetragrama sagrado 'YHWH' por 'Kyrios' (Senhor); e traduziu o hebraico 'almah' (jovem mulher/donzela) de Isaías 7:14 pelo grego inequívoco 'parthenos' (virgem), citado diretamente em Mateus 1:23."
                ),
                CanonFact(
                    title = "Os Grandes Códices Manuscritos",
                    description = "A Septuaginta foi preservada nos mais majestosos manuscritos cristãos unciais da Antiguidade: o Códice Sinaítico (séc. IV), o Códice Vaticano (séc. IV) e o Códice Alexandrino (séc. V). Eles contêm todo o texto grego do Antigo e do Novo Testamento juntos."
                ),
                CanonFact(
                    title = "Diferenças em Relação ao Texto Massorético",
                    description = "A LXX inclui os livros deuterocanônicos preservados pelos judeus helenistas e apresenta algumas variações textuais de versículos (como em Jeremias, que é cerca de um oitavo mais curto na LXX). Com a descoberta dos Manuscritos do Mar Morto em Qumran (1947), descobriu-se que muitas dessas leituras da LXX refletem manuscritos hebraicos antiquíssimos anteriores ao século II a.C."
                )
            ),
            theologicalSignificance = "Deus usou a providência histórica da helenização e a Septuaginta para que a revelação messiânica estivesse disponível em escala global exatamente quando 'chegou a plenitude dos tempos' (Gálatas 4:4), permitindo que os apóstolos e missionários pregassem em qualquer sinagoga do Império Romano.",
            quotes = listOf(
                HistoricalQuote(
                    author = "Agostinho de Hipona",
                    source = "A Cidade de Deus (XVIII, 43)",
                    text = "A tradução da Septuaginta possui autoridade tão sublime que os próprios apóstolos a empregaram como Escritura canônica inspirada na propagação do Evangelho."
                ),
                HistoricalQuote(
                    author = "Emanuel Tov",
                    source = "Crítica Textual da Bíblia Hebraica",
                    text = "A Septuaginta é sem dúvida a testemunha textual mais importante do Antigo Testamento ao lado do Texto Massorético e dos Manuscritos de Qumran."
                )
            ),
            practicalApplication = "Ao expor passagens do Novo Testamento que citam profecias do Antigo Testamento, mostre como o Espírito Santo dirigiu o uso pastoral da Septuaginta para revelar Jesus Cristo como o cumprimento das promessas divinas a todas as nações."
        ),

        CanonTopic(
            id = "vulgate",
            title = "A Vulgata Latina",
            subtitle = "A Obra-Prima Monumental de Jerônimo e a Bíblia do Ocidente",
            era = "c. 382 d.C. a 405 d.C.",
            originalLanguage = "Latim (traduzido do Hebraico, Aramaico e Grego)",
            keyFigures = "Eusébio Sofrônio Jerônimo (São Jerônimo), Papa Dâmaso I",
            summary = "A Vulgata (do latim 'versio vulgata', 'versão comum/popular') é a magistral tradução latina da Bíblia produzida por Jerônimo. Foi a Bíblia oficial e texto padrão indiscutível da Cristandade ocidental por mais de mil anos, moldando a cultura, a teologia e a linguagem da civilização ocidental.",
            keyFacts = listOf(
                CanonFact(
                    title = "O Problema da 'Vetus Latina'",
                    description = "Antes de Jerônimo, existiam inúmeras traduções em latim antigo ('Vetus Latina' ou 'Itala'), produzidas por copistas locais sem rigor textual. O Papa Dâmaso I, preocupado com as imensas variações textuais que geravam confusão doutrinária em Roma, encomendou a Jerônimo em 382 d.C. uma revisão oficial e unificada das Escrituras."
                ),
                CanonFact(
                    title = "O Revolucionário Princípio da 'Hebraica Veritas'",
                    description = "Após revisar os Evangelhos em Roma com base em manuscritos gregos antigos, Jerônimo mudou-se para Belém da Judeia. Lá, tomou uma decisão sem precedentes na Igreja ocidental: recusou traduzir o Antigo Testamento da Septuaginta grega e decidiu ir diretamente aos textos originais hebraicos e aramaicos ('Hebraica Veritas' - a Verdade Hebraica), estudando com mestres judeus locais."
                ),
                CanonFact(
                    title = "A Distinção Pioneira sobre os Apócrifos",
                    description = "Ao traduzir dos manuscritos hebraicos, Jerônimo percebeu que livros como Tobias, Judite, Sabedoria e Macabeus não constavam no cânon hebraico de Israel. Em seus famosos prólogos ('Prologus Galeatus'), Jerônimo defendeu com veemência que esses livros eram 'apócrifos/eclesiásticos' — proveitosos para instrução moral do povo, mas inadequados para fundamentar dogmas de fé. Esse princípio de Jerônimo foi fundamental para os reformadores protestantes no século XVI."
                ),
                CanonFact(
                    title = "O Primeiro Livro Impresso da História da Humanidade",
                    description = "Quando Johannes Gutenberg inventou a prensa móvel em Mogúncia (Alemanha), o primeiro grande livro produzido na história da imprensa (1450-1455) foi precisamente a Bíblia Vulgata de Jerônimo, conhecida mundialmente como a 'Bíblia de Gutenberg' ou 'Bíblia de 42 linhas'."
                ),
                CanonFact(
                    title = "O Concílio de Trento e a Vulgata Clementina",
                    description = "Em 1546, o Concílio de Trento declarou a Vulgata Latina como o texto autêntico para uso público na Igreja Católica Romana. Em 1592, sob o Papa Clemente VIII, foi publicada a versão revisada 'Vulgata Clementina', que vigorou até a promulgação da 'Nova Vulgata' pelo Papa João Paulo II em 1979."
                ),
                CanonFact(
                    title = "Herança Linguística na Teologia Ocidental",
                    description = "Muitos dos termos teológicos que usamos hoje no português derivam diretamente do vocabulário latino cunhado ou popularizado por Jerônimo na Vulgata: 'salvator' (salvador), 'redemptio' (redenção), 'sanctificatio' (santificação), 'iustificatio' (justificação), 'gratia' (graça), 'trinitas' (trindade) e 'testamentum' (testamento/aliança)."
                )
            ),
            theologicalSignificance = "A busca incansável de Jerônimo pela 'Hebraica Veritas' estabeleceu para sempre o padrão de que a autoridade bíblica máxima repousa nos idiomas originais em que Deus inspirou seus autores. Foi um marco de honestidade acadêmica, sacrifício espiritual e fidelidade à Palavra de Deus.",
            quotes = listOf(
                HistoricalQuote(
                    author = "Jerônimo de Estridão (São Jerônimo)",
                    source = "Comentário sobre Isaías (Prólogo)",
                    text = "Ignorar as Escrituras é ignorar a Cristo. A verdade hebraica deve ser sempre buscada quando surgem divergências no texto sagrado."
                ),
                HistoricalQuote(
                    author = "Bruce M. Metzger",
                    source = "The Early Versions of the New Testament",
                    text = "A Vulgata de Jerônimo é o monumento mais duradouro da literatura latina cristã, exercendo influência sem paralelo sobre toda a civilização ocidental."
                )
            ),
            practicalApplication = "Ressalte aos ouvintes o compromisso inegociável com a pureza dos textos originais das Escrituras. Mostre como a Bíblia chegou até nós através de séculos de devoção, esforço erudito e providência divina."
        )
    )

    val timeline: List<CanonTimelineEvent> = listOf(
        CanonTimelineEvent(
            year = "c. 1440–1400 a.C.",
            title = "Moisés e a Torá Escrita",
            description = "Moisés registra o Pentateuco sob a inspiração do Espírito Santo. O Livro da Lei é guardado ao lado da Arca da Aliança (Dt 31:24-26).",
            tag = "Cânon"
        ),
        CanonTimelineEvent(
            year = "c. 450–400 a.C.",
            title = "Esdras e o Cânon do Antigo Testamento",
            description = "Esdras, sacerdote e escriba da Lei de Deus, juntamente com a Grande Sinagoga, preserva e compila os livros sagrados de Israel após o retorno do exílio babilônico.",
            tag = "Cânon"
        ),
        CanonTimelineEvent(
            year = "c. 285–250 a.C.",
            title = "Tradução da Septuaginta (LXX) em Alexandria",
            description = "Sob o reinado de Ptolomeu II Filadelfo, sábios judeus traduzem a Torá para o grego Koiné para a Biblioteca de Alexandria e a comunidade da Diáspora.",
            tag = "Septuaginta"
        ),
        CanonTimelineEvent(
            year = "c. 150 a.C.",
            title = "Conclusão de todo o Antigo Testamento Grego (LXX)",
            description = "Todos os livros proféticos, históricos e poéticos, além de escritos judaicos da época, estão disponíveis em grego em todo o Mediterrâneo.",
            tag = "Septuaginta"
        ),
        CanonTimelineEvent(
            year = "c. 30–33 d.C.",
            title = "Ministério de Jesus e Ratificação do Tanakh",
            description = "Jesus Cristo autentica o cânon do Antigo Testamento ao citar constantemente a 'Lei, os Profetas e os Salmos' (Lc 24:44; Mt 23:35).",
            tag = "Cânon"
        ),
        CanonTimelineEvent(
            year = "c. 50–95 d.C.",
            title = "Redação do Novo Testamento pelos Apóstolos",
            description = "Os apóstolos e evangelistas escrevem sob inspiração divina os 27 livros do NT, citando amplamente a Septuaginta como base profética.",
            tag = "Cânon"
        ),
        CanonTimelineEvent(
            year = "c. 90 d.C.",
            title = "Reconhecimento Hebraico dos 24 Livros",
            description = "Em Jâmnia (Yavneh), mestres judeus ratificam a santidade e o fechamento do cânon hebraico (os mesmos 39 livros do AT protestante).",
            tag = "Cânon"
        ),
        CanonTimelineEvent(
            year = "c. 170 d.C.",
            title = "O Fragmento Muratoriano",
            description = "Mais antiga lista canônica conservada em Roma, contendo quase a totalidade dos livros do Novo Testamento reconhecidos e rejeitando falsificações gnósticas.",
            tag = "Cânon"
        ),
        CanonTimelineEvent(
            year = "367 d.C.",
            title = "39ª Carta Festal de Santo Atanásio",
            description = "Atanásio de Alexandria registra a primeira lista histórica exatamente com os 27 livros do Novo Testamento, declarando-os a fonte única da doutrina de salvação.",
            tag = "Cânon"
        ),
        CanonTimelineEvent(
            year = "382 d.C.",
            title = "Papa Dâmaso I Encomenda a Vulgata a Jerônimo",
            description = "Jerônimo é comissionado para revisar a confusa e variada 'Vetus Latina' a partir dos manuscritos originais.",
            tag = "Vulgata"
        ),
        CanonTimelineEvent(
            year = "386–405 d.C.",
            title = "Jerônimo em Belém: O Retorno à 'Hebraica Veritas'",
            description = "Jerônimo traduz o Antigo Testamento diretamente do hebraico e aramaico em Belém, diferenciando os livros canônicos dos livros apócrifos/deuterocanônicos.",
            tag = "Vulgata"
        ),
        CanonTimelineEvent(
            year = "393 e 397 d.C.",
            title = "Concílios de Hipona e Cartago",
            description = "Com a liderança de Agostinho, a Igreja ocidental confirma e ratifica solenemente os 27 livros do Novo Testamento como inspirados e normativos.",
            tag = "Cânon"
        ),
        CanonTimelineEvent(
            year = "1455 d.C.",
            title = "A Bíblia de Gutenberg (Primeiro Livro Impresso)",
            description = "Gutenberg inaugura a era da imprensa moderna imprimindo a Vulgata Latina de Jerônimo em Mogúncia, na Alemanha.",
            tag = "Vulgata"
        ),
        CanonTimelineEvent(
            year = "1546 d.C.",
            title = "Concílio de Trento e o Cânon Católico",
            description = "Em resposta à Reforma Protestante, o Concílio de Trento declara a Vulgata autêntica e decreta o cânon católico estendido incluindo os deuterocanônicos.",
            tag = "Vulgata"
        )
    )

    val textualComparisons: List<CanonTextComparison> = listOf(
        CanonTextComparison(
            passage = "Isaías 7:14",
            title = "A Profecia da Virgem Mãe do Emanuel",
            context = "Profecia dada ao rei Acaz no cerco siro-efraimita, com cumprimento messiânico pleno na concepção milagrosa de Jesus por Maria.",
            hebrewText = "הִנֵּה הָעַלְמָה הָרָה וְיֹלֶדֶת בֵּן (hinnēh hā‘almāh hārāh wəyōledet bēn)",
            hebrewMeaning = "Usa o termo hebraico '‘almāh' (donzela, moça solteira em idade de casar, com forte conotação de pureza moral e virgindade no contexto do Antigo Oriente).",
            septuagintText = "ἰδοὺ ἡ παρθένος ἐν γαστρὶ ἕξει καὶ τέξεται υἱόν (idou hē parthenos en gastri hexei...)",
            septuagintMeaning = "Os tradutores judeus da LXX traduziram intencionalmente por 'parthenos', palavra grega técnica e inequívoca para 'virgem'. O evangelista Mateus cita exatamente essa leitura da LXX em Mt 1:23.",
            vulgateText = "Ecce virgo concipiet et pariet filium...",
            vulgateMeaning = "Jerônimo traduz por 'virgo' (virgem), reforçando a pureza doutrinária da encarnação virginal de nosso Senhor Jesus Cristo.",
            pastoralInsight = "Esta passagem demonstra como a Septuaginta (LXX) foi dirigida providencialmente por Deus três séculos antes de Cristo para preparar o vocabulário grego exato do nascimento virginal do Salvador."
        ),
        CanonTextComparison(
            passage = "Salmo 40:6 vs. Hebreus 10:5",
            title = "Ouvidos Abertos vs. Corpo Preparado",
            context = "A obediência sacrifical do Messias em contraste com a insuficiência dos sacrifícios de animais do Antigo Testamento.",
            hebrewText = "אָזְנַיִם כָּרִיתָ לִּי (‘āznayim kārîtā lî)",
            hebrewMeaning = "Literalmente: 'ouvidos abriste/cavaste para mim' — expressando prontidão devota para escutar e obedecer incondicionalmente a vontade de Deus.",
            septuagintText = "σῶμα δὲ κατηρτίσω μοι (sōma de katērtisō moi)",
            septuagintMeaning = "A Septuaginta verte poeticamente e teologicamente: 'mas um corpo me preparaste' (a totalidade da pessoa em obediência corporal, não apenas a audição).",
            vulgateText = "Corpus autem aptasti mihi...",
            vulgateMeaning = "Jerônimo preserva a tradição cristológica 'corpus autem aptasti mihi' em Hebreus 10:5, fundamentando a encarnação redentora.",
            pastoralInsight = "O autor de Hebreus inspirou-se na leitura da Septuaginta para proclamar a encarnação vicária: Cristo assumiu um corpo humano real para ofertar-se na cruz de uma vez por todas pelos nossos pecados."
        ),
        CanonTextComparison(
            passage = "Salmo 22:16",
            title = "A Crucificação Profética das Mãos e Pés",
            context = "A descrição profética dos sofrimentos do justo sofredor, cumprida fielmente na crucificação de Jesus no Gólgota.",
            hebrewText = "כָּאֲרִי יָדַי וְרַגְלָי (kā’arî yāday wərāglāy)",
            hebrewMeaning = "No Texto Massorético tardio, lê-se 'como um leão minhas mãos e meus pés' (kā’arî), leitura obscura e de difícil interpretação no contexto do versículo.",
            septuagintText = "ὤρυξαν χεῖράς μου καὶ πόδας (ōryxan cheiras mou kai podas)",
            septuagintMeaning = "A Septuaginta traduziu a partir de um texto hebraico arcaico com a raiz 'kārû': 'furaram/transpassaram as minhas mãos e os meus pés' — confirmado recentemente nos Manuscritos do Mar Morto (Qumran, 5/6HevPs).",
            vulgateText = "Foderunt manus meas et pedes meos...",
            vulgateMeaning = "A Vulgata de Jerônimo segue a tradição profética incontestável: 'Foderunt manus meas' (transpassaram minhas mãos e pés).",
            pastoralInsight = "Um testemunho sublime de profecia messiânica! Mil anos antes da invenção romana da crucificação, a Septuaginta e a Vulgata preservaram com nitidez os cravos transpassando as mãos e pés do Redentor."
        ),
        CanonTextComparison(
            passage = "Gênesis 3:15",
            title = "O Protoevangelho: A Vitória da Semente",
            context = "A primeira promessa messiânica da história da redenção após a queda no Jardim do Éden.",
            hebrewText = "הוּא יְשׁוּפְךָ רֹאשׁ (hû’ yəšûpəkā rō’š)",
            hebrewMeaning = "O pronome hebraico 'hû’' é estritamente masculino: 'Ele [o descendente/a semente da mulher] te ferirá a cabeça'.",
            septuagintText = "αὐτός σου τηρήσει κεφαλήν (autos sou tērēsei kephalēn)",
            septuagintMeaning = "A LXX traduz pelo pronome grego masculino 'autos' (Ele), personificando a descendência prometida como o Messias pessoal.",
            vulgateText = "Ipsa conteret caput tuum...",
            vulgateMeaning = "Algumas cópias latinas da Vulgata trouxeram o feminino 'ipsa' ('ela te esmagará a cabeça'), enquanto outras traziam 'ipse'. A exegese moderna e a Nova Vulgata restabeleceram 'ipsum/ipse', em perfeita harmonia com o hebraico original.",
            pastoralInsight = "Cristo Jesus é a Semente Prometida que na cruz do Calvário pisou e esmagou a cabeça da antiga serpente, garantindo nossa eterna vitória sobre o pecado e a morte."
        )
    )
}
