package com.example.data

import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

fun newUid(): String = UUID.randomUUID().toString().replace("-", "").take(8)

val MUSCLE_AREAS = listOf(
    "Chest", "Shoulders", "Traps", "Biceps", "Triceps", "Forearms",
    "Abs", "Obliques", "Lats", "Lower back", "Glutes", "Quads", "Hamstrings", "Calves"
)

private val LEGACY_AREA_MAP = mapOf(
    "Arms" to listOf("Biceps", "Triceps", "Forearms"),
    "Core" to listOf("Abs", "Obliques"),
    "Legs" to listOf("Quads", "Hamstrings", "Calves", "Glutes"),
)

fun hitArea(workoutArea: String, targetArea: String): Boolean {
    val expanded = LEGACY_AREA_MAP[workoutArea]
    return if (expanded != null) targetArea in expanded else workoutArea == targetArea
}

val EXERCISES_BY_AREA: Map<String, List<String>> = mapOf(
    "Chest" to listOf("Bench press", "Push-ups", "Incline dumbbell press", "Cable fly"),
    "Shoulders" to listOf("Overhead press", "Lateral raise", "Face pull"),
    "Traps" to listOf("Shrugs", "Face pull", "Farmer’s walk"),
    "Biceps" to listOf("Barbell curl", "Hammer curl", "Chin-ups"),
    "Triceps" to listOf("Dips", "Triceps pushdown", "Skull crushers"),
    "Forearms" to listOf("Wrist curl", "Farmer’s walk", "Dead hang"),
    "Abs" to listOf("Crunches", "Plank", "Leg raises"),
    "Obliques" to listOf("Russian twist", "Side plank", "Woodchop"),
    "Lats" to listOf("Pull-ups", "Lat pulldown", "Bent-over row"),
    "Lower back" to listOf("Deadlift", "Back extension", "Superman"),
    "Glutes" to listOf("Hip thrust", "Squat", "Glute bridge"),
    "Quads" to listOf("Squat", "Leg press", "Lunges"),
    "Hamstrings" to listOf("Romanian deadlift", "Leg curl", "Good morning"),
    "Calves" to listOf("Calf raise", "Jump rope", "Seated calf raise"),
)

data class CalisthenicsSkill(
    val name: String,
    val steps: List<String>,
)

val CALISTHENICS_SKILLS = listOf(
    CalisthenicsSkill("Push-up", listOf("Wall", "Incline", "Knee", "Full", "Diamond", "Archer", "One-arm")),
    CalisthenicsSkill("Pull-up", listOf("Dead hang", "Scap pull", "Negatives", "Full", "Archer", "One-arm")),
    CalisthenicsSkill("Dip", listOf("Bench dip", "Negatives", "Full", "Weighted")),
    CalisthenicsSkill("Squat", listOf("Assisted", "Full", "Split", "Shrimp", "Pistol")),
    CalisthenicsSkill("Plank hold", listOf("10s", "30s", "60s", "2 min", "Long-lever")),
    CalisthenicsSkill("Handstand", listOf("Wall plank", "Wall hold", "Kick-up", "Freestanding", "Push-up")),
    CalisthenicsSkill("Elbow lever", listOf("Tuck", "Single leg", "Straddle", "Full")),
    CalisthenicsSkill("Planche", listOf("Lean", "Tuck", "Adv. tuck", "Straddle", "Full")),
    CalisthenicsSkill("Front lever", listOf("Tuck", "Adv. tuck", "Straddle", "Full")),
    CalisthenicsSkill("L-sit", listOf("Tuck", "One leg", "Full", "V-sit")),
    CalisthenicsSkill("Muscle-up", listOf("High pull", "Negative", "Banded", "Full")),
    CalisthenicsSkill("Scapular control", listOf("Retraction", "Protraction", "Push-up plus", "Scap pull-up")),
)

fun defaultRoutines(): List<CalisthenicsRoutine> = listOf(
    CalisthenicsRoutine(
        id = "r_beginner",
        n = "Beginner full body",
        m = 30,
        a = "Chest",
        items = listOf("Push-ups 3×8", "Inverted rows 3×8", "Squats 3×12", "Plank hold 3×30s"),
    ),
    CalisthenicsRoutine(
        id = "r_skills",
        n = "Skills day",
        m = 40,
        a = "Shoulders",
        items = listOf(
            "Wrist warm-up 2 min",
            "Scapular push-ups 3×10",
            "Planche lean 4×15s",
            "Elbow lever tuck 4×10s",
            "L-sit 4×10s",
        ),
    ),
    CalisthenicsRoutine(
        id = "r_pull",
        n = "Pull day",
        m = 35,
        a = "Lats",
        items = listOf("Dead hang 3×30s", "Scapular pull-ups 3×8", "Pull-ups 4×5", "Hanging leg raises 3×8"),
    ),
)

fun defaultPlans(): List<WeeklyPlan> = listOf(
    WeeklyPlan(
        id = "p_week1",
        n = "Week 1",
        days = listOf("Beginner full body", "Skills day", "Rest", "Pull day", "Beginner full body", "Skills day", "Rest"),
        done = List(7) { false },
    ),
)

val WEEK_DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
val TASK_CATEGORIES = listOf("Study", "Work", "Personal", "Health")
val TASK_PRIORITIES = listOf("High", "Medium", "Low")
val WORKOUT_TYPES = listOf("Strength", "Cardio", "Flexibility", "Sport")
val THEME_MODES = listOf("auto", "light", "dark")
val ANIMATION_STYLES = listOf("Smooth", "Bounce", "Slide", "Zoom", "Minimal", "Off")
val ANIMATION_KEYS = ANIMATION_STYLES.map { it.lowercase() }
val CARD_STYLES = listOf("Soft", "Glass", "Flat", "Outline")
val CARD_KEYS = CARD_STYLES.map { it.lowercase() }
val MOOD_EMOJIS = listOf("😞", "🙁", "😐", "🙂", "😄")

data class OxygenPalette(
    val name: String,
    val primaryDark: Color,
    val primaryLight: Color,
    val secondary: Color,
)

val OXYGEN_PALETTES = listOf(
    OxygenPalette("Maroon", Color(0xFFE0507A), Color(0xFFC2335A), Color(0xFF8C1D40)),
    OxygenPalette("Ocean", Color(0xFF38BDF8), Color(0xFF0EA5E9), Color(0xFF2563EB)),
    OxygenPalette("Forest", Color(0xFF22C55E), Color(0xFF16A34A), Color(0xFF0D9488)),
    OxygenPalette("Sunset", Color(0xFFFB923C), Color(0xFFF97316), Color(0xFFE11D48)),
    OxygenPalette("Rose", Color(0xFFF472B6), Color(0xFFEC4899), Color(0xFFA855F7)),
)

fun paletteByName(name: String?): OxygenPalette =
    OXYGEN_PALETTES.find { it.name.equals(name, ignoreCase = true) } ?: OXYGEN_PALETTES.first()

// Thread-safe date helpers (using yyyy-MM-dd format matching HTML app)
private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

fun formatDate(date: Date): String = dateFormat().format(date)

fun todayStr(): String = formatDate(Date())

fun parseDate(dateStr: String): Date? = runCatching { dateFormat().parse(dateStr) }.getOrNull()

fun lastNDays(n: Int): List<String> {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -(n - 1))
    return List(n) {
        val str = formatDate(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        str
    }
}

fun shortDayLabel(dateStr: String): String = dateStr.takeLast(2)
fun monthDayLabel(dateStr: String): String = if (dateStr.length >= 10) dateStr.substring(5) else dateStr

fun daysBetween(olderDate: String, newerDate: String = todayStr()): Int {
    val d1 = parseDate(olderDate) ?: return 0
    val d2 = parseDate(newerDate) ?: return 0
    return TimeUnit.MILLISECONDS.toDays(d2.time - d1.time).toInt()
}

fun dayOfWeekIndex(dateStr: String): Int {
    val d = parseDate(dateStr) ?: return 0
    val cal = Calendar.getInstance().apply { time = d }
    return cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..6=Sat
}

fun displayTodayHeader(): String =
    SimpleDateFormat("EEE MMM dd yyyy", Locale.US).format(Date())

fun formatTimeShort(millis: Long): String =
    if (millis <= 0L) "–" else SimpleDateFormat("HH:mm", Locale.US).format(Date(millis))

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(millis))

fun calcHabitStreak(habit: OxygenHabit): Int {
    val cal = Calendar.getInstance()
    if ((habit.log[formatDate(cal.time)] ?: 0) == 0) {
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    var count = 0
    while ((habit.log[formatDate(cal.time)] ?: 0) > 0) {
        count++
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return count
}

fun calcWorkoutStreak(workouts: List<OxygenWorkout>): Int {
    val trainedDays = workouts.map { it.d }.toSet()
    val cal = Calendar.getInstance()
    if (formatDate(cal.time) !in trainedDays) {
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    var count = 0
    while (formatDate(cal.time) in trainedDays) {
        count++
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return count
}

fun daysSinceLast(lovedOne: OxygenLovedOne): Int? {
    val latest = lovedOne.log.maxOfOrNull { it.d } ?: return null
    return daysBetween(latest, todayStr()).coerceAtLeast(0)
}

data class AssistantTip(
    val isWarning: Boolean,
    val message: String,
    val category: String,
)

fun generateAssistantTips(state: OxygenState): List<AssistantTip> {
    val tips = mutableListOf<AssistantTip>()
    val today = todayStr()
    val w7 = lastNDays(7).toSet()
    val w14 = lastNDays(14).toSet()

    val overdue = state.tasks.count { !it.done && it.d.isNotBlank() && it.d < today }
    if (overdue > 0) {
        tips += AssistantTip(
            isWarning = true,
            message = "You have $overdue overdue task${if (overdue > 1) "s" else ""}. Reschedule or finish the oldest first.",
            category = "Tasks",
        )
    }

    val topTasks = state.tasks.filter { !it.done }
        .sortedBy { it.d.ifBlank { "9999-99-99" } }
        .take(3)
    if (topTasks.isNotEmpty()) {
        tips += AssistantTip(
            isWarning = false,
            message = "Plan for today: ${topTasks.joinToString(" → ") { it.t }}",
            category = "Focus",
        )
    }

    if (state.habits.isNotEmpty()) {
        val weakest = state.habits.minByOrNull { h -> w7.count { (h.log[it] ?: 0) > 0 } }
        if (weakest != null) {
            val doneCount = w7.count { (weakest.log[it] ?: 0) > 0 }
            if (doneCount < 4) {
                tips += AssistantTip(
                    isWarning = true,
                    message = "“${weakest.n}” was done only $doneCount/7 days this week. Try attaching it to something you already do daily.",
                    category = "Habits",
                )
            }
        }
    }

    val phoneLogs = w7.mapNotNull { state.phone[it] }
    if (phoneLogs.isNotEmpty()) {
        val avg = phoneLogs.average().toInt()
        if (avg > state.goal) {
            tips += AssistantTip(
                isWarning = true,
                message = "Phone use averages $avg min vs your ${state.goal} min goal. Pick one app to limit this week.",
                category = "Phone",
            )
        } else {
            tips += AssistantTip(
                isWarning = false,
                message = "Phone use averages $avg min, within your goal. Nice.",
                category = "Phone",
            )
        }
    }

    if (state.workouts.isEmpty()) {
        tips += AssistantTip(
            isWarning = false,
            message = "Log your first workout to unlock body-map insights.",
            category = "Fitness",
        )
    } else {
        val missed = MUSCLE_AREAS.filter { area ->
            state.workouts.none { hitArea(it.a, area) && it.d in w14 }
        }
        if (missed.isNotEmpty()) {
            val shown = missed.take(5).joinToString(", ")
            val extra = if (missed.size > 5) " and ${missed.size - 5} more" else ""
            tips += AssistantTip(
                isWarning = false,
                message = "No training logged for $shown$extra in 14 days.",
                category = "Fitness",
            )
        }
        val weekSessions = state.workouts.filter { it.d in w7 }.map { it.d }.toSet().size
        if (weekSessions < state.wgoal) {
            tips += AssistantTip(
                isWarning = false,
                message = "$weekSessions/${state.wgoal} workouts this week, ${state.wgoal - weekSessions} to go.",
                category = "Fitness",
            )
        }
    }

    state.loved.forEach { person ->
        val d = daysSinceLast(person)
        if (d == null || d >= 7) {
            val msg = if (d == null) "nothing logged yet" else "$d days ago"
            tips += AssistantTip(
                isWarning = true,
                message = "Time with ${person.n}: $msg. Maybe call or plan something.",
                category = "Loved ones",
            )
        }
    }

    if (state.journal[today].isNullOrBlank()) {
        tips += AssistantTip(
            isWarning = false,
            message = "No journal entry today. Even two sentences count.",
            category = "Journal",
        )
    }

    if (tips.isEmpty()) {
        tips += AssistantTip(
            isWarning = false,
            message = "Everything looks balanced today. Keep going steady!",
            category = "Overview",
        )
    }

    return tips
}
