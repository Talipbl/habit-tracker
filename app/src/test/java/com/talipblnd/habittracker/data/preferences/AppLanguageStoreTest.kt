package com.talipblnd.habittracker.data.preferences

import com.talipblnd.habittracker.domain.AppLanguageMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageStoreTest {

    @Test
    fun languageMode_defaultsToSystem() = runTest {
        val store = AppLanguageStore.inMemory()
        assertEquals(AppLanguageMode.SYSTEM, store.mode.first())
        assertEquals(AppLanguageMode.SYSTEM, store.current())
    }

    @Test
    fun setLanguageMode_persistsTurkishAndEnglish() = runTest {
        val store = AppLanguageStore.inMemory()

        store.setLanguageMode(AppLanguageMode.TURKISH)
        assertEquals(AppLanguageMode.TURKISH, store.current())
        assertEquals(AppLanguageMode.TURKISH, store.mode.first())

        store.setLanguageMode(AppLanguageMode.ENGLISH)
        assertEquals(AppLanguageMode.ENGLISH, store.mode.first())
    }
}
