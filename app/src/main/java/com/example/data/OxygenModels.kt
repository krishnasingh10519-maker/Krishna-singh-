package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OxygenTask(
    val id: String = newUid(),
    val t: String = "",
    val d: String = "",
    val cat: String = "Study",
    val p: String = "Medium",
    val done: Boolean = false,
    val doneOn: String? = null,
)

@JsonClass(generateAdapter = true)
data class OxygenHabit(
    val id: String = newUid(),
    val n: String = "",
    val log: Map<String, Int> = emptyMap(),
)

@JsonClass(generateAdapter = true)
data class OxygenEvent(
    val id: String = newUid(),
    val d: String = "",
    val t: String = "",
)

@JsonClass(generateAdapter = true)
data class OxygenWorkout(
    val id: String = newUid(),
    val d: String = "",
    val n: String = "",
    val m: Int = 0,
    val a: String = "Chest",
    val t: String = "Strength",
    val s: Int = 0,
    val r: Int = 0,
    val k: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class LovedOneLog(
    val d: String = "",
    val m: Int = 0,
)

@JsonClass(generateAdapter = true)
data class OxygenLovedOne(
    val id: String = newUid(),
    val n: String = "",
    val log: List<LovedOneLog> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CalisthenicsRoutine(
    val id: String = newUid(),
    val n: String = "New routine",
    val m: Int = 20,
    val a: String = "Abs",
    val items: List<String> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class WeeklyPlan(
    val id: String = newUid(),
    val n: String = "Week 1",
    val days: List<String> = List(7) { "" },
    val done: List<Boolean> = List(7) { false },
)

@JsonClass(generateAdapter = true)
data class ProgressSnapshot(
    val id: String = newUid(),
    val at: Long = System.currentTimeMillis(),
    val label: String = "Manual save",
    val data: String = "{}",
)

@JsonClass(generateAdapter = true)
data class OxygenState(
    val tasks: List<OxygenTask> = emptyList(),
    val habits: List<OxygenHabit> = emptyList(),
    val events: List<OxygenEvent> = emptyList(),
    val workouts: List<OxygenWorkout> = emptyList(),
    val loved: List<OxygenLovedOne> = emptyList(),
    val journal: Map<String, String> = emptyMap(),
    val phone: Map<String, Int> = emptyMap(),
    val mood: Map<String, Int> = emptyMap(),
    val goal: Int = 180,
    val wgoal: Int = 4,
    val rng: Int = 7,
    val name: String = "",
    val defCat: String = "Study",
    val defPri: String = "Medium",
    val cal: Map<String, Int> = emptyMap(),
    val routines: List<CalisthenicsRoutine> = defaultRoutines(),
    val plan: List<WeeklyPlan> = defaultPlans(),
    val pw: Int = 0,
    val theme: String? = "dark",
    val pal: String? = null,
    val anim: String = "smooth",
    val card: String = "glass",
    val conf: Boolean = true,
    val savedAt: Long = 0L,
    val lastBackup: String? = null,
    val snaps: List<ProgressSnapshot> = emptyList(),
) {
    fun hasUserData(): Boolean =
        tasks.isNotEmpty() || habits.isNotEmpty() || journal.isNotEmpty() ||
            workouts.isNotEmpty() || events.isNotEmpty() || loved.isNotEmpty()

    fun normalized(): OxygenState {
        val safePlans = plan.map { wp ->
            wp.copy(
                days = if (wp.days.size == 7) wp.days else List(7) { wp.days.getOrNull(it) ?: "" },
                done = if (wp.done.size == 7) wp.done else List(7) { wp.done.getOrNull(it) ?: false },
            )
        }
        return copy(
            goal = goal.coerceAtLeast(1),
            wgoal = wgoal.coerceIn(1, 7),
            rng = if (rng in listOf(7, 30, 90)) rng else 7,
            defCat = if (defCat in TASK_CATEGORIES) defCat else "Study",
            defPri = if (defPri in TASK_PRIORITIES) defPri else "Medium",
            routines = routines.ifEmpty { defaultRoutines() },
            plan = safePlans.ifEmpty { defaultPlans() },
            pw = pw.coerceIn(0, (safePlans.size - 1).coerceAtLeast(0)),
            anim = anim.lowercase().takeIf { it in ANIMATION_KEYS } ?: "smooth",
            card = card.lowercase().takeIf { it in CARD_KEYS } ?: "glass",
        )
    }
}
