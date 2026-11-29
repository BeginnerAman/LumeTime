package com.lumetime.app.data

import com.lumetime.app.model.ChecklistStep
import com.lumetime.app.model.CountdownCategory
import com.lumetime.app.model.CountdownIcon
import com.lumetime.app.model.CountdownItem
import com.lumetime.app.model.CountdownMode
import com.lumetime.app.model.RepeatRule
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight, dependency-free JSON codec for [CountdownItem] lists.
 */
object CountdownJsonCodec {

    fun encode(items: List<CountdownItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("targetEpochMillis", item.targetEpochMillis)
                put("startEpochMillis", item.startEpochMillis)
                put("createdAtMillis", item.createdAtMillis)
                put("mode", item.mode.name)
                put("repeatRule", item.repeatRule.name)
                put("category", item.category.name)
                put("accentHex", item.accentHex)
                put("isPinned", item.isPinned)
                put("emoji", item.emoji)
                put("reminderEnabled", item.reminderEnabled)
                put("note", item.note)
                put("checkInCount", item.checkInCount)
                put("lastCheckInDayKey", item.lastCheckInDayKey)
                val checklistJson = JSONArray()
                item.checklist.forEach { step ->
                    checklistJson.put(
                        JSONObject().apply {
                            put("id", step.id)
                            put("text", step.text)
                            put("done", step.done)
                        }
                    )
                }
                put("checklist", checklistJson)
                put("focusedMinutes", item.focusedMinutes.coerceAtLeast(0))
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(rawJson: String): List<CountdownItem> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return emptyList()
        val array = JSONArray(trimmed)
        val result = ArrayList<CountdownItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            val title = obj.optString("title", "").trim()
            if (id.isEmpty() || title.isEmpty()) continue

            val category = enumOrDefault(obj.optString("category"), CountdownCategory.GENERAL)
            val mode = enumOrDefault(obj.optString("mode"), CountdownMode.COUNTDOWN)
            val repeatRule = enumOrDefault(obj.optString("repeatRule"), RepeatRule.NONE)

            val checklistArray = obj.optJSONArray("checklist")
            val checklist = ArrayList<ChecklistStep>()
            if (checklistArray != null) {
                for (j in 0 until checklistArray.length()) {
                    val stepObj = checklistArray.optJSONObject(j) ?: continue
                    val stepId = stepObj.optString("id", "").trim()
                    val stepText = stepObj.optString("text", "").trim()
                    if (stepId.isNotEmpty() && stepText.isNotEmpty()) {
                        checklist.add(
                            ChecklistStep(
                                id = stepId,
                                text = stepText,
                                done = stepObj.optBoolean("done", false)
                            )
                        )
                    }
                }
            }

            result.add(
                CountdownItem(
                    id = id,
                    title = title,
                    targetEpochMillis = obj.optLong("targetEpochMillis", 0L),
                    startEpochMillis = obj.optLong("startEpochMillis", 0L),
                    createdAtMillis = obj.optLong("createdAtMillis", 0L),
                    mode = mode,
                    repeatRule = repeatRule,
                    category = category,
                    accentHex = obj.optString("accentHex", "#67E8F9"),
                    isPinned = obj.optBoolean("isPinned", false),
                    emoji = CountdownIcon.fromStored(
                        obj.optString("emoji", ""),
                        category
                    ).id,
                    reminderEnabled = obj.optBoolean("reminderEnabled", false),
                    note = obj.optString("note", "").trim(),
                    checkInCount = obj.optInt("checkInCount", 0).coerceAtLeast(0),
                    lastCheckInDayKey = obj.optString("lastCheckInDayKey", "").trim(),
                    checklist = checklist,
                    focusedMinutes = obj.optInt("focusedMinutes", 0).coerceAtLeast(0)
                )
            )
        }
        return result
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T {
        if (name.isNullOrBlank()) return fallback
        return enumValues<T>().firstOrNull { it.name == name } ?: fallback
    }
}
