package com.eartraining.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.eartraining.domain.GameProgress
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProgressStoreTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun saveLoadAndClear() {
        val store = AndroidProgressStore(context, "test_progress")
        store.clear()
        store.save(ProgressSnapshot(progress = GameProgress(xp = 42, completedLessons = 1)))

        val loaded = store.load()
        assertEquals(42, loaded.progress.xp)
        assertEquals(1, loaded.progress.completedLessons)

        store.clear()
        assertEquals(GameProgress(), store.load().progress)
    }

    @Test
    fun corruptValueIsIgnored() {
        val prefs = context.getSharedPreferences("test_corrupt", Context.MODE_PRIVATE)
        prefs.edit().putString("snapshot_v1", "{broken").commit()
        val store = AndroidProgressStore(context, "test_corrupt")
        assertEquals(GameProgress(), store.load().progress)
    }
}
