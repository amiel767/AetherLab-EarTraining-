package com.eartraining.data

import android.content.Context

interface ProgressStore {
    fun load(): ProgressSnapshot
    fun save(snapshot: ProgressSnapshot)
    fun clear()
}

/** One key, one writer, one apply per logical save. */
class AndroidProgressStore(
    context: Context,
    prefsName: String = "eartraining_progress",
) : ProgressStore {
    private val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    override fun load(): ProgressSnapshot = ProgressJson.decode(prefs.getString(KEY, null))

    override fun save(snapshot: ProgressSnapshot) {
        prefs.edit().putString(KEY, ProgressJson.encode(snapshot)).apply()
    }

    override fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private companion object {
        const val KEY = "snapshot_v1"
    }
}
