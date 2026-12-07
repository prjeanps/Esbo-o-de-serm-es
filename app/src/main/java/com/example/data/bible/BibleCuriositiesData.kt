package com.example.data.bible

data class BibleCuriosity(
    val number: Int,
    val text: String,
    val category: String
)

object BibleCuriositiesData {
    const val HEADER_TITLE = "80 curiosidades bíblicas surpreendentes que vão te deixar de boca aberta"

    val categories: List<String> = listOf(
        "Todas",
        "Estrutura & Textos",
        "Sobre Jesus",
        "Personagens & Fatos",
        "História & Curiosidades"
    )

    private const val CAT_TEXTS = "Estrutura & Textos"
    private const val CAT_JESUS = "Sobre Jesus"
    private const val CAT_CHARACTERS = "Personagens & Fatos"
    private const val CAT_HISTORY = "História & Curiosidades"

    val curiosities: List<BibleCuriosity> = listOf(
        BibleCuriosity(1, "Há um total de 1.189 capítulos na Bíblia. Aliás, o Antigo Testamento possui a maior parte, totalizando 929 capítulos.", CAT_TEXTS),
        BibleCuriosity(2, "O livro mais longo da Bíblia é Jeremias, que supera em extensão tanto o livro de Salmos quanto o de Isaías.", CAT_TEXTS),
        BibleCuriosity(3, "Já o versículo mais curto da Bíblia é João 11:35, que diz: “Jesus chorou”.", CAT_TEXTS),
        BibleCuriosity(4, "Encontrada em Isaías 8:3, “Mahershalalhashbaz” é a palavra mais longa da Bíblia.", CAT_TEXTS),
        BibleCuriosity(5, "O versículo mais longo é Ester 8:9.", CAT_TEXTS),
        BibleCuriosity(6, "Não há descrição física de Jesus na Bíblia, já que o objetivo central é dar ênfase aos seus ensinamentos.", CAT_JESUS),
        BibleCuriosity(7, "De acordo com um autor, Deus matou cerca de 25 milhões de pessoas na Bíblia. Em contraposição, Satanás mata cerca de 60 pessoas, 10 das quais Deus permitiu que Satanás matasse como parte de uma aposta no Livro de Jó.", CAT_CHARACTERS),
        BibleCuriosity(8, "A autoria de Hebreus permaneceu anônima por muitos séculos.", CAT_TEXTS),
        BibleCuriosity(9, "A palavra “Trindade” não é mencionada na Bíblia. Portanto, é um termo teológico desenvolvido posteriormente para descrever a doutrina cristã da unidade de Deus em três pessoas: Pai, Filho e Espírito Santo.", CAT_TEXTS),
        BibleCuriosity(10, "A Bíblia foi escrita em três línguas: hebraico, aramaico e grego.", CAT_TEXTS),
        BibleCuriosity(11, "O homem mais velho mencionado na Bíblia é Matusalém e ele tinha seus incríveis 969 anos.", CAT_CHARACTERS),
        BibleCuriosity(12, "Existem cerca de 185 canções na Bíblia.", CAT_TEXTS),
        BibleCuriosity(13, "Enoque e Elias são as únicas pessoas na Bíblia que não morreram de uma morte natural.", CAT_CHARACTERS),
        BibleCuriosity(14, "A palavra “cristã” ocorre 3 vezes no Novo Testamento.", CAT_TEXTS),
        BibleCuriosity(15, "Golias é descrito no livro bíblico de Samuel como um gigante filisteu.", CAT_CHARACTERS),
        BibleCuriosity(16, "Há um burro que fala na Bíblia. Ele conversa após ser impedido por um anjo de avançar, repreendendo Balaão por maltratá-lo.", CAT_CHARACTERS),
        BibleCuriosity(17, "O primeiro livro da Bíblia fala sobre uma serpente persuadindo Eva.", CAT_CHARACTERS),
        BibleCuriosity(18, "A Bíblia foi traduzida para o gótico no século IV.", CAT_HISTORY),
        BibleCuriosity(19, "O Antigo Testamento levou mais de 1.500 anos para ser escrito.", CAT_HISTORY),
        BibleCuriosity(20, "A menor bíblia do mundo cabe na ponta de uma caneta. Os cientistas gravaram 1,2 milhão de letras do Antigo Testamento em um minúsculo disco de silicone, que eles chamam de Nano Bíblia.", CAT_HISTORY),
        BibleCuriosity(21, "O Novo Testamento foi escrito dentro de um período estimado entre 50 e 75 anos.", CAT_HISTORY),
        BibleCuriosity(22, "O nome de Adão vem da palavra hebraica Adamah, que significa solo.", CAT_CHARACTERS),
        BibleCuriosity(23, "A Bíblia diz que Jesus é único, seja ele em sua pessoa, seja ele em seu propósito.", CAT_JESUS),
        BibleCuriosity(24, "Há um total de 188 mulheres nomeadas na Bíblia.", CAT_CHARACTERS),
        BibleCuriosity(25, "A palavra “Lúcifer” vem do latim lux “luz” + ferre “carregar” ou, literalmente, “trazendo luz”.", CAT_TEXTS),
        BibleCuriosity(26, "A última palavra da Bíblia é Amém.", CAT_TEXTS),
        BibleCuriosity(27, "A palavra “Cristo” vem do grego khristos, que significa “o ungido”, que é o substantivo do adjetivo verbal khriein, que significa “esfregar a unção”.", CAT_JESUS),
        BibleCuriosity(28, "O livro mais roubado em lojas do mundo é a Bíblia.", CAT_HISTORY),
        BibleCuriosity(29, "Em nenhum lugar da Bíblia diz que exatamente três magos vieram visitar o menino Jesus, nem que eram reis, ou andavam em camelos, ou que seus nomes eram Casper, Melchior e Balthazar.", CAT_JESUS),
        BibleCuriosity(30, "Satanás nunca foi chamado de “Lúcifer”. O único uso da palavra Lúcifer na Bíblia foi por Isaías, que se referia à queda da Babilônia, não Satanás.", CAT_TEXTS),
        BibleCuriosity(31, "Na Bíblia, o Novo Testamento menciona que do céu descerá uma enorme cidade chamada Nova Jerusalém feita de “ouro puro, como vidro transparente”.", CAT_TEXTS),
        BibleCuriosity(32, "O rei Davi, da Bíblia, ofereceu 200 prepúcios pela mão de sua esposa em casamento.", CAT_CHARACTERS),
        BibleCuriosity(33, "O inferno, nas traduções modernas da Bíblia, se refere à “Gehenna”, um lugar real fora de Jerusalém onde se pensa que eles costumavam queimar lixo e, portanto, sempre havia um fogo aceso ali.", CAT_HISTORY),
        BibleCuriosity(34, "Há um “Evangelho de Judas” não encontrado na Bíblia que fala de Judas como o único dos discípulos de Jesus que compreendeu plenamente seus ensinamentos. Ele entregou Jesus aos romanos porque Jesus pediu que o fizesse.", CAT_HISTORY),
        BibleCuriosity(35, "Deus enviou dois ursos para matar 42 crianças porque eles zombaram de um homem por ser careca.", CAT_CHARACTERS),
        BibleCuriosity(36, "A Bíblia diz que o diabo é bonito, mas não menciona nada sobre o aspecto físico de Jesus.", CAT_CHARACTERS),
        BibleCuriosity(37, "Serafim pode significar uma Serpente de Fogo porque a palavra “Serafim” é sinônimo de serpente.", CAT_TEXTS),
        BibleCuriosity(38, "Jurar sobre a Bíblia, na verdade, é contra a Bíblia.", CAT_HISTORY),
        BibleCuriosity(39, "As leis mencionadas exigiam que os fazendeiros deixassem partes de seus campos sem colheita para estranhos, uma prática que ainda existe em algumas partes do mundo.", CAT_HISTORY),
        BibleCuriosity(40, "O Novo Testamento foi originalmente escrito em grego.", CAT_TEXTS),
        BibleCuriosity(41, "Jesus recebeu seu nome de um anjo.", CAT_JESUS),
        BibleCuriosity(42, "O sobrenome de Jesus não era Cristo. No entanto, a gente ouve “Jesus Cristo” com tanta frequência que é fácil pensar que Cristo é o sobrenome de Jesus. Contudo, não é. Aliás, na Palestina do primeiro século, as pessoas não tinham sobrenomes. Sendo assim, as pessoas identificaram outras pessoas fazendo referência a seus pais “Jesus, filho de José.”", CAT_JESUS),
        BibleCuriosity(43, "Muitos estudiosos questionam a precisão desta data de nascimento de Jesus, em 25 de dezembro, e duvidam que os pastores saiam com as ovelhas à noite durante a época mais fria do ano.", CAT_JESUS),
        BibleCuriosity(44, "O nome real de Jesus era Josué ou pronunciado como Yeshua.", CAT_JESUS),
        BibleCuriosity(45, "Ao contrário do que acreditamos, os sábios ou magos visitaram Jesus quando ele tinha um ou dois anos de idade.", CAT_JESUS),
        BibleCuriosity(46, "O evangelho diz que Jesus tinha pelo menos quatro irmãos, os quais foram mencionados em Mateus 12:36, Lucas 8:19, Marcos 3:31.", CAT_JESUS),
        BibleCuriosity(47, "O primeiro milagre que Jesus realizou foi quando ele transformou água em vinho na festa de casamento em Caná.", CAT_JESUS),
        BibleCuriosity(48, "Os livros do Novo Testamento mostram que quando Jesus falou com Deus, ele usou a palavra Abbá, que significa pai.", CAT_JESUS),
        BibleCuriosity(49, "Os livros do Novo Testamento nos dizem que Jesus ressuscitou três pessoas dentre os mortos.", CAT_JESUS),
        BibleCuriosity(50, "Existem mais de 40 milagres registrados nos evangelhos. Embora a maioria deles ocorra em mais de um relato, há apenas um evento milagroso que pode ser encontrado em todos os quatro evangelhos.", CAT_JESUS),
        BibleCuriosity(51, "Em Colossenses 4:14, Paulo chamou Lucas de médico. Além disso, podemos confirmar a profissão de Lucas com base na linguagem médica que ele usava.", CAT_CHARACTERS),
        BibleCuriosity(52, "O Evangelho de Marcos é o mais curto entre os quatro evangelhos.", CAT_TEXTS),
        BibleCuriosity(53, "O nome da cidade onde Jesus nasceu se chama Belém. Em hebraico, são duas palavras. Beth significa “casa” e lehem significa “pão”, ou seja, ‘Casa do Pão’.", CAT_JESUS),
        BibleCuriosity(54, "José era conhecido como carpinteiro (Mateus 13:55), e Jesus deve ter aprendido o ofício com José.", CAT_JESUS),
        BibleCuriosity(55, "Números 4:3 nos diz que um homem deve ter pelo menos 30 anos para ocupar o cargo de sacerdote. Curiosamente, trata-se da idade de Jesus quando deu início ao seu ministério.", CAT_JESUS),
        BibleCuriosity(56, "O aramaico foi a principal língua falada pelos judeus na Palestina do primeiro século. E como a maioria dos judeus, Jesus deve ter aprendido a estudar a Torá em hebraico.", CAT_JESUS),
        BibleCuriosity(57, "Jesus não era vegetariano. A dieta na Palestina para judeus praticantes era bastante universal. Todos os evangelhos mostram Jesus comendo produtos de origem animal, como a maioria dos outros judeus.", CAT_JESUS),
        BibleCuriosity(58, "Uma das primeiras versões da Bíblia pode ser encontrada na Biblioteca do Vaticano e data do século 4.", CAT_HISTORY),
        BibleCuriosity(59, "Embora possa ser traduzido de maneira diferente, uma passagem da Bíblia descreve o mundo como redondo ou esférico. Esta passagem pode ser encontrada em Isaías 40:22 e diz: “Ele está sentado no trono acima do círculo da terra, e seu povo é como gafanhotos.”", CAT_TEXTS),
        BibleCuriosity(60, "Jesus foi traído por 30 moedas de prata.", CAT_JESUS),
        BibleCuriosity(61, "Alguns grupos sugerem que Jesus foi criado em um corpo espiritual e não físico. Porém, segundo a Bíblia, o corpo real de Jesus ressuscitou dos mortos.", CAT_JESUS),
        BibleCuriosity(62, "Os historiadores acreditam que o Gênesis é baseado em histórias populares transmitidas oralmente que foram compiladas entre os séculos 10 e 5 a.C.", CAT_HISTORY),
        BibleCuriosity(63, "O nome Jesus significa “Deus salva”.", CAT_JESUS),
        BibleCuriosity(64, "“Satanás” é a transliteração de uma palavra hebraica, que significa “adversário” ou “oponente”.", CAT_TEXTS),
        BibleCuriosity(65, "De acordo com o Evangelho de Lucas, Maria ainda era uma virgem que prometeu se casar com José quando ela concebeu e deu à luz a Jesus.", CAT_JESUS),
        BibleCuriosity(66, "Em nenhum lugar nos livros da Bíblia os animais são mencionados no nascimento de Jesus. Isso é simplesmente um acréscimo dos últimos dias pelos cristãos ocidentais às cenas da Natividade.", CAT_JESUS),
        BibleCuriosity(67, "A estrela de Belém era provavelmente uma conjunção astrológica de Marte, Saturno e Júpiter.", CAT_HISTORY),
        BibleCuriosity(68, "Depois que os magos não relataram a ele sobre o nascimento de Jesus, Herodes, o Grande, rei da Judeia ordenou que matasse todos os meninos com 2 anos ou menos nas vizinhanças de Belém.", CAT_CHARACTERS),
        BibleCuriosity(69, "José, o pai adotivo de Jesus, era um carpinteiro que vivia em Nazaré, morreu antes dele ser crucificado e hoje é lembrado por inúmeras pessoas.", CAT_CHARACTERS),
        BibleCuriosity(70, "Existem 21 menções ou referências a Maria nos livros da Bíblia.", CAT_CHARACTERS),
        BibleCuriosity(71, "Conforme os evangelhos, João Batista era primo em segundo grau de Jesus.", CAT_CHARACTERS),
        BibleCuriosity(72, "Segundo a crença cristã, Jesus permaneceu solteiro por toda a vida e não teve filhos, pois a Bíblia é totalmente silenciosa sobre sua vida pessoal e romântica.", CAT_JESUS),
        BibleCuriosity(73, "Jesus é frequentemente chamado de “Rabino”. A palavra Rabi origina-se do hebraico que significa “professor”.", CAT_JESUS),
        BibleCuriosity(74, "Jesus teria uma forte relação com o número 40: ele jejuou no deserto por 40 dias; pregou por cerca de 40 meses; 40 dias separam a Ascensão de Jesus de sua Ressurreição.", CAT_JESUS),
        BibleCuriosity(75, "As últimas palavras de Jesus antes de subir ao céu foram: “Estarei sempre convosco, até ao fim dos tempos”.", CAT_JESUS),
        BibleCuriosity(76, "Há uma sociedade bíblica em cada país.", CAT_HISTORY),
        BibleCuriosity(77, "A Bíblia foi o primeiro livro impresso do mundo.", CAT_HISTORY),
        BibleCuriosity(78, "A primeira Bíblia em português foi somente no século 18.", CAT_HISTORY),
        BibleCuriosity(79, "Existem livros com apenas 1 capítulo: Obadias, Filemom, 2ª João, 3ª João e Judas.", CAT_TEXTS),
        BibleCuriosity(80, "O dia da Bíblia é sempre comemorado no segundo domingo de dezembro.", CAT_HISTORY)
    )
}
