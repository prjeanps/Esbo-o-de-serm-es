package com.example.data.manual

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector

enum class ManualActionTarget {
    TAB_EDITOR,
    TAB_BIBLE_STUDY,
    TAB_SAVED_SERMONS,
    TAB_HOMILETICS,
    TAB_PORTALS,
    TAB_PARTNERS,
    DIALOG_ACCOUNT_SYNC,
    DIALOG_SHARE_APK
}

data class ManualSection(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val steps: List<String>,
    val quickTip: String,
    val actionLabel: String,
    val actionTarget: ManualActionTarget
)

object ManualData {
    val sections: List<ManualSection> = listOf(
        ManualSection(
            id = "editor",
            title = "1. Editor de Sermão & Púlpito",
            subtitle = "Monte, cronometre, ouça e exporte seu esboço",
            icon = Icons.Default.EditNote,
            steps = listOf(
                "Preencha o título, igreja, data, horário, local e o texto bíblico base do sermão.",
                "Escreva a Introdução, adicione quantos Tópicos desejar em '+ Adicionar Tópico' e conclua com a Conclusão e o Apelo.",
                "Use os botões Desfazer e Refazer no topo do editor caso queira voltar ou restaurar uma alteração.",
                "Configure o Cronômetro de Púlpito (em minutos) para controlar seu tempo de pregação com alerta ao encerrar.",
                "Toque em Visualizar / PDF para ler em modo púlpito, ouvir com narração em voz alta ou salvar/compartilhar em PDF."
            ),
            quickTip = "Tudo o que você digita é salvo automaticamente na nuvem em instantes.",
            actionLabel = "Ir para Meu Sermão",
            actionTarget = ManualActionTarget.TAB_EDITOR
        ),
        ManualSection(
            id = "bible_study",
            title = "2. Estudo Bíblico (66 Livros)",
            subtitle = "Versículos por tema, Bíblia completa e Cânon",
            icon = Icons.Default.AutoStories,
            steps = listOf(
                "Na aba Versículos & Temas, pesquise palavras-chave ou filtre por temas (Fé, Graça, Oração, etc.).",
                "Na aba Livros da Bíblia (66), escolha o livro, depois o capítulo e leia todos os versículos com navegação rápida de voltar.",
                "Na aba ao lado, Curiosidades Bíblicas, explore 80 fatos bíblicos pesquisáveis, sorteie destaques e copie ou insira qualquer curiosidade no sermão.",
                "Toque em 'Inserir no Sermão' em qualquer versículo para enviá-lo direto ao Texto Base, Introdução, Tópico, Conclusão ou Apelo.",
                "Consulte a aba Cânon, Septuaginta & Vulgata para acessar notas históricas e inseri-las no esboço."
            ),
            quickTip = "A trilha no topo da Bíblia permite voltar para Capítulos ou para os 66 Livros com apenas um toque.",
            actionLabel = "Abrir Estudo Bíblico",
            actionTarget = ManualActionTarget.TAB_BIBLE_STUDY
        ),
        ManualSection(
            id = "saved_sermons",
            title = "3. Sermões Salvos & Organização",
            subtitle = "Crie, duplique e alterne entre seus esboços",
            icon = Icons.Default.Bookmark,
            steps = listOf(
                "Acesse a aba Salvos para visualizar todos os seus sermões ordenados pela edição mais recente.",
                "Toque em qualquer card para abrir o esboço no editor imediatamente.",
                "Use 'Novo Sermão' para começar em branco, ou 'Duplicar' para criar uma nova mensagem a partir de um modelo pronto."
            ),
            quickTip = "Você também pode trocar rapidamente de sermão pelo seletor no topo da aba Sermão.",
            actionLabel = "Ver Sermões Salvos",
            actionTarget = ManualActionTarget.TAB_SAVED_SERMONS
        ),
        ManualSection(
            id = "homiletics",
            title = "4. Guia de Homilética",
            subtitle = "Estruturas e princípios para pregação bíblica",
            icon = Icons.Default.Lightbulb,
            steps = listOf(
                "Consulte modelos práticos de sermão Expositivo, Temático e Textual.",
                "Veja recomendações claras de como elaborar introdução cativante, divisão lógica de tópicos e apelo fiel às Escrituras."
            ),
            quickTip = "Ideal para revisar a estrutura do esboço antes de subir ao púlpito.",
            actionLabel = "Abrir Homilética",
            actionTarget = ManualActionTarget.TAB_HOMILETICS
        ),
        ManualSection(
            id = "portals",
            title = "5. Portais Pregue a Palavra & Rec Online",
            subtitle = "Navegue nos dois sites dentro do próprio app",
            icon = Icons.Default.Public,
            steps = listOf(
                "Na aba Portais, escolha no topo entre 'Pregue a Palavra' (pregueapalavra.simdif.com) e 'Rec Online' (reconline.simdif.com).",
                "Utilize a barra superior do navegador interno para voltar, avançar, retornar à página inicial, recarregar ou abrir no navegador externo."
            ),
            quickTip = "O último portal e página abertos também ficam sincronizados entre seu celular e computador.",
            actionLabel = "Abrir Portais",
            actionTarget = ManualActionTarget.TAB_PORTALS
        ),
        ManualSection(
            id = "cloud_password",
            title = "6. Nuvem, Computador & Senha",
            subtitle = "Sincronização automática em tempo real e proteção",
            icon = Icons.Default.CloudDone,
            steps = listOf(
                "Ao entrar com a mesma Conta Google no celular e no computador, sermões, livro bíblico aberto, portal, cronômetro e aba atualizam automaticamente.",
                "Toque no botão 'Nuvem' (ou 'Senha') no cabeçalho para configurar uma Senha de Acesso pessoal sincronizada.",
                "No mesmo painel, copie o link para abrir o app no computador, bloqueie a tela manualmente ou troque de conta.",
                "Toque no selo 'Nuvem' no rodapé sempre que desejar confirmar ou atualizar a sincronização na hora."
            ),
            quickTip = "Alterações feitas antes de fechar ou trocar de aba são enviadas automaticamente para a nuvem.",
            actionLabel = "Abrir Nuvem & Senha",
            actionTarget = ManualActionTarget.DIALOG_ACCOUNT_SYNC
        ),
        ManualSection(
            id = "share_apk",
            title = "7. Compartilhar & Instalar (APK)",
            subtitle = "Leve o aplicativo para outro celular Android",
            icon = Icons.Default.Android,
            steps = listOf(
                "Toque no botão 'APK' no canto superior direito do cabeçalho.",
                "Compartilhe o instalador diretamente pelo WhatsApp, Bluetooth ou outros aplicativos com obreiros e parceiros."
            ),
            quickTip = "Quem instalar o app em outro aparelho terá acesso gratuito completo e sua própria conta na nuvem.",
            actionLabel = "Abrir Compartilhar APK",
            actionTarget = ManualActionTarget.DIALOG_SHARE_APK
        ),
        ManualSection(
            id = "partners_pix",
            title = "8. Contribuição Voluntária (PIX)",
            subtitle = "Apoio espontâneo aos parceiros e novos projetos",
            icon = Icons.Default.VolunteerActivism,
            steps = listOf(
                "Acesse a aba Parceiros para copiar a chave PIX oficial (prjeanps89@gmail.com) com um toque.",
                "Se preferir, escolha um valor sugerido (ou Valor livre) e copie o código 'PIX Copia e Cola' pronto para colar no aplicativo do banco."
            ),
            quickTip = "O apoio é 100% voluntário; todos os recursos do aplicativo permanecem sempre liberados.",
            actionLabel = "Abrir Aba Parceiros",
            actionTarget = ManualActionTarget.TAB_PARTNERS
        )
    )
}
