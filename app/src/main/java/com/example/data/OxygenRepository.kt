package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class OxygenRepository(private val dao: OxygenDao) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stateAdapter = moshi.adapter(OxygenState::class.java)

    val snapshots: Flow<List<ProgressSnapshot>> = dao.observeSnapshots().map { list ->
        list.map { ProgressSnapshot(id = it.id, at = it.at, label = it.label, data = it.data) }
    }

    suspend fun loadState(): OxygenState = withContext(Dispatchers.IO) {
        val raw = dao.getState("primary")?.json ?: dao.getState("backup")?.json
        val parsed = raw?.let { runCatching { stateAdapter.fromJson(it) }.getOrNull() }
        val normalized = (parsed ?: OxygenState()).normalized()
        // Auto daily snapshot when returning with user data
        val existingSnaps = dao.getAllSnapshots()
        val today = todayStr()
        val latestDay = existingSnaps.firstOrNull()?.let { formatDate(java.util.Date(it.at)) }
        if (normalized.hasUserData() && latestDay != today) {
            saveSnapshot("Auto daily", normalized)
        }
        normalized
    }

    suspend fun saveState(state: OxygenState): OxygenState = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val updated = state.copy(savedAt = now, snaps = emptyList())
        val json = stateAdapter.toJson(updated)
        dao.putState(OxygenStateEntity(key = "primary", json = json, updatedAt = now))
        dao.putState(OxygenStateEntity(key = "backup", json = json, updatedAt = now))
        updated
    }

    suspend fun saveSnapshot(label: String, state: OxygenState): ProgressSnapshot =
        withContext(Dispatchers.IO) {
            val clean = state.copy(snaps = emptyList())
            val json = stateAdapter.toJson(clean)
            val snap = SnapshotEntity(
                id = newUid(),
                at = System.currentTimeMillis(),
                label = label.trim().ifBlank { "Manual save" },
                data = json,
            )
            dao.insertSnapshot(snap)
            dao.trimSnapshots()
            ProgressSnapshot(id = snap.id, at = snap.at, label = snap.label, data = snap.data)
        }

    suspend fun deleteSnapshot(id: String) = withContext(Dispatchers.IO) {
        dao.deleteSnapshot(id)
    }

    suspend fun parseSnapshotState(snapshot: ProgressSnapshot): OxygenState? =
        withContext(Dispatchers.IO) {
            runCatching { stateAdapter.fromJson(snapshot.data)?.normalized() }.getOrNull()
        }

    fun exportJson(state: OxygenState): String {
        val clean = state.copy(snaps = emptyList())
        return stateAdapter.indent("  ").toJson(clean)
    }

    fun parseBackupJson(json: String): OxygenState? =
        runCatching { stateAdapter.fromJson(json)?.normalized() }.getOrNull()

    fun snapshotSummary(json: String): String {
        val d = runCatching { stateAdapter.fromJson(json) }.getOrNull() ?: return ""
        val done = d.tasks.count { it.done }
        return "$done/${d.tasks.size} tasks · ${d.habits.size} habits · ${d.journal.size} journal · ${d.workouts.size} workouts"
    }
}
