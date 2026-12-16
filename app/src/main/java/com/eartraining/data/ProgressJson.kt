package com.eartraining.data

import com.eartraining.domain.EarProfile
import com.eartraining.domain.EvidenceEvent
import com.eartraining.domain.GameProgress
import com.eartraining.domain.Interval
import com.eartraining.domain.SessionMode
import com.eartraining.domain.SessionRecord
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.SkillStat
import com.eartraining.domain.TrainingAnswer
import org.json.JSONArray
import org.json.JSONObject

/**
 * Versioned JSON blob. Each section decodes independently: a corrupt history
 * must not erase progress, and a corrupt skill must not erase the rest.
 */
object ProgressJson {
    const val VERSION = 1
    private const val MAX_HISTORY = 50

    fun encode(snapshot: ProgressSnapshot): String = JSONObject().apply {
        put("version", VERSION)
        put("progress", snapshot.progress.toJson())
        put("history", JSONArray().apply {
            snapshot.history.takeLast(MAX_HISTORY).forEach { put(it.toJson()) }
        })
        put("lastSession", snapshot.lastSession?.toJson() ?: JSONObject.NULL)
        put("earProfile", snapshot.earProfile.toJson())
    }.toString()

    fun decode(raw: String?): ProgressSnapshot {
        if (raw.isNullOrBlank()) return ProgressSnapshot()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return ProgressSnapshot()
        return ProgressSnapshot(
            progress = runCatching { root.getJSONObject("progress").toGameProgress() }
                .getOrDefault(GameProgress()),
            history = runCatching { root.getJSONArray("history").toHistory() }
                .getOrDefault(emptyList()),
            lastSession = runCatching {
                if (root.isNull("lastSession")) null else root.getJSONObject("lastSession").toSummary()
            }.getOrNull(),
            earProfile = runCatching { root.getJSONObject("earProfile").toEarProfile() }
                .getOrDefault(EarProfile()),
        )
    }

    private fun GameProgress.toJson(): JSONObject = JSONObject().apply {
        put("streak", streak)
        put("xp", xp)
        put("hearts", hearts)
        put("level", level)
        put("dailyXp", dailyXp)
        put("dailyGoal", dailyGoal)
        put("completedLessons", completedLessons)
        put("totalLessons", totalLessons)
        put("lastActiveDay", lastActiveDay)
    }

    private fun JSONObject.toGameProgress(): GameProgress = GameProgress(
        streak = optInt("streak", 0),
        xp = optInt("xp", 0),
        hearts = optInt("hearts", 5),
        level = optInt("level", 1),
        dailyXp = optInt("dailyXp", 0),
        dailyGoal = optInt("dailyGoal", 50),
        completedLessons = optInt("completedLessons", 0),
        totalLessons = optInt("totalLessons", 15),
        lastActiveDay = optLong("lastActiveDay", 0),
    )

    private fun SessionRecord.toJson(): JSONObject = JSONObject().apply {
        put("mode", mode.name)
        put("title", title)
        put("correct", correct)
        put("total", total)
        put("atMillis", atMillis)
        put("answers", JSONArray().apply { answers.forEach { put(it.toJson()) } })
    }

    private fun JSONArray.toHistory(): List<SessionRecord> = buildList {
        for (i in 0 until length()) {
            val item = optJSONObject(i) ?: continue
            runCatching { item.toSessionRecord() }.getOrNull()?.let(::add)
        }
    }

    private fun JSONObject.toSessionRecord(): SessionRecord = SessionRecord(
        mode = SessionMode.valueOf(getString("mode")),
        title = optString("title", "Session"),
        correct = optInt("correct", 0),
        total = optInt("total", 0),
        atMillis = optLong("atMillis", 0),
        answers = optJSONArray("answers")?.toAnswers() ?: emptyList(),
    )

    private fun TrainingAnswer.toJson(): JSONObject = JSONObject().apply {
        put("selected", selected.name)
        put("correctInterval", correctInterval.name)
        put("isCorrect", isCorrect)
        put("latencyMs", latencyMs)
    }

    private fun JSONArray.toAnswers(): List<TrainingAnswer> = buildList {
        for (i in 0 until length()) {
            val item = optJSONObject(i) ?: continue
            runCatching {
                TrainingAnswer(
                    selected = Interval.valueOf(item.getString("selected")),
                    correctInterval = Interval.valueOf(item.getString("correctInterval")),
                    isCorrect = item.optBoolean("isCorrect", false),
                    latencyMs = item.optLong("latencyMs", 0),
                )
            }.getOrNull()?.let(::add)
        }
    }

    private fun SessionSummary.toJson(): JSONObject = JSONObject().apply {
        put("correct", correct)
        put("total", total)
    }

    private fun JSONObject.toSummary(): SessionSummary = SessionSummary(
        correct = optInt("correct", 0),
        total = optInt("total", 0),
    )

    private fun EarProfile.toJson(): JSONObject = JSONObject().apply {
        put("skills", JSONObject().apply {
            skills.forEach { (key, stat) -> put(key, stat.toJson()) }
        })
        put("recent", JSONArray().apply {
            recent.forEach { put(it.toJson()) }
        })
    }

    private fun SkillStat.toJson(): JSONObject = JSONObject().apply {
        put("attempts", attempts)
        put("correct", correct)
        put("totalLatencyMs", totalLatencyMs)
        put("lastSeenMillis", lastSeenMillis)
        put("confusions", JSONObject().apply {
            confusions.forEach { (key, value) -> put(key, value) }
        })
    }

    private fun JSONObject.toEarProfile(): EarProfile {
        val skills = mutableMapOf<String, SkillStat>()
        val skillJson = optJSONObject("skills")
        skillJson?.keys()?.forEach { key ->
            runCatching { skills[key] = skillJson.getJSONObject(key).toSkillStat() }
        }
        val recent = buildList {
            val array = optJSONArray("recent") ?: return@buildList
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                runCatching { add(item.toEvidence()) }
            }
        }
        return EarProfile(skills = skills, recent = recent)
    }

    private fun JSONObject.toSkillStat(): SkillStat {
        val confusions = mutableMapOf<String, Int>()
        optJSONObject("confusions")?.keys()?.forEach { key ->
            confusions[key] = optJSONObject("confusions")?.optInt(key, 0) ?: 0
        }
        return SkillStat(
            attempts = optInt("attempts", 0),
            correct = optInt("correct", 0),
            totalLatencyMs = optLong("totalLatencyMs", 0),
            lastSeenMillis = optLong("lastSeenMillis", 0),
            confusions = confusions,
        )
    }

    private fun EvidenceEvent.toJson(): JSONObject = JSONObject().apply {
        put("skill", skill)
        put("selected", selected)
        put("correct", correct)
        put("direction", direction)
        put("timbre", timbre)
        put("latencyMs", latencyMs)
        put("atMillis", atMillis)
    }

    private fun JSONObject.toEvidence(): EvidenceEvent = EvidenceEvent(
        skill = getString("skill"),
        selected = optString("selected", ""),
        correct = optBoolean("correct", false),
        direction = optString("direction", ""),
        timbre = optString("timbre", ""),
        latencyMs = optLong("latencyMs", 0),
        atMillis = optLong("atMillis", 0),
    )
}
