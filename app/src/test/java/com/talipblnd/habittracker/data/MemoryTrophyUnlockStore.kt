package com.talipblnd.habittracker.data

import com.talipblnd.habittracker.domain.TrophyUnlockStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MemoryTrophyUnlockStore : TrophyUnlockStore {
    private val keys = MutableStateFlow<Set<String>>(emptySet())

    override fun observeUnlocked(): Flow<Set<String>> = keys.asStateFlow()

    override suspend fun unlockedKeys(): Set<String> = keys.value

    override suspend fun addUnlocked(keys: Collection<String>) {
        this.keys.value = this.keys.value + keys
    }
}
