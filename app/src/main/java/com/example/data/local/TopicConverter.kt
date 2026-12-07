package com.example.data.local

import com.example.data.model.SermonTopic
import org.json.JSONArray
import org.json.JSONObject

object TopicConverter {
    fun topicsToJson(topics: List<SermonTopic>): String {
        val array = JSONArray()
        topics.forEach { topic ->
            val obj = JSONObject().apply {
                put("id", topic.id)
                put("title", topic.title)
                put("content", topic.content)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun jsonToTopics(json: String?): List<SermonTopic> {
        if (json.isNullOrBlank()) return emptyList()
        val list = mutableListOf<SermonTopic>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    SermonTopic(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", ""),
                        content = obj.optString("content", "")
                    )
                )
            }
        } catch (e: Exception) {
            // Return empty or fallback
        }
        return list
    }
}
