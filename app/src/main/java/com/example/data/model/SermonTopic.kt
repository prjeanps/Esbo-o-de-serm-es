package com.example.data.model

import java.util.UUID

data class SermonTopic(
    val id: String = UUID.randomUUID().toString(),
    var title: String = "",
    var content: String = ""
)
