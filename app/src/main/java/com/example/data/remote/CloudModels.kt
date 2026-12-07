package com.example.data.remote

import androidx.annotation.Keep
import com.example.data.local.TopicConverter
import com.example.data.model.SermonEntity
import com.example.data.model.SermonTopic
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudSermonTopic(
    val id: String = "",
    val title: String = "",
    val content: String = ""
) {
    fun toDomain(): SermonTopic = SermonTopic(
        id = id,
        title = title,
        content = content
    )

    fun toMap(): Map<String, Any> = mapOf(
        "id" to id.take(128),
        "title" to title.take(300),
        "content" to content.take(20000)
    )
}

@Keep
@IgnoreExtraProperties
data class CloudSermon(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val church: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val scriptureText: String = "",
    val introduction: String = "",
    val topics: List<CloudSermonTopic> = emptyList(),
    val conclusion: String = "",
    val appeal: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toSermonEntity(): SermonEntity {
        val domainTopics = topics.map { it.toDomain() }
        return SermonEntity(
            id = id.hashCode().toLong(),
            title = title,
            church = church,
            date = date,
            time = time,
            location = location,
            scriptureText = scriptureText,
            introduction = introduction,
            topicsJson = TopicConverter.topicsToJson(domainTopics),
            conclusion = conclusion,
            appeal = appeal,
            createdAt = (createdAt ?: Timestamp.now()).toDate().time,
            updatedAt = (updatedAt ?: createdAt ?: Timestamp.now()).toDate().time
        )
    }

    fun domainTopics(): List<SermonTopic> = topics.map { it.toDomain() }

    fun updatedAtMillis(): Long = (updatedAt ?: createdAt ?: Timestamp.now()).toDate().time
}

@Keep
@IgnoreExtraProperties
data class SecuritySettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lockEnabled: Boolean = false,
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val hint: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkspaceState(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activeSermonId: String = "",
    val selectedNavIndex: Int = 0,
    val bibleTab: Int = 0,
    val bibleSearchQuery: String = "",
    val bibleSelectedTheme: String = "Todos",
    val bibleSelectedBookId: String = "",
    val bibleSelectedChapter: Int = 0,
    val selectedPortalId: String = "pregue_a_palavra",
    val portalCurrentUrl: String = "https://pregueapalavra.simdif.com",
    val timerMinutes: Int = 35,
    val deviceSessionId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
