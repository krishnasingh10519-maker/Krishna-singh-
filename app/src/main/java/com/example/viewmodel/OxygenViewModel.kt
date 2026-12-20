package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalisthenicsRoutine
import com.example.data.LovedOneLog
import com.example.data.OxygenDatabase
import com.example.data.OxygenEvent
import com.example.data.OxygenHabit
import com.example.data.OxygenLovedOne
import com.example.data.OxygenRepository
import com.example.data.OxygenState
import com.example.data.OxygenTask
import com.example.data.OxygenWorkout
import com.example.data.ProgressSnapshot
import com.example.data.WeeklyPlan
import com.example.data.newUid
import com.example.data.todayStr
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class OxygenRoute(val label: String, val shortLabel: String) {
    DASHBOARD("Dashboard", "Home"),
    TASKS("Tasks", "Tasks"),
    HABITS("Habits", "Habits"),
    CALENDAR("Calendar", "Calendar"),
    JOURNAL("Journal", "Journal"),
    FITNESS("Fitness", "Fitness"),
    CALISTHENICS("Calisthenics", "Skills"),
    PHONE("Phone", "Phone"),
    LOVED("Loved ones", "Loved"),
    ANALYTICS("Analytics", "Stats"),
    ASSISTANT("Assistant", "Tips"),
    SAVES("Saves", "Saves"),
    SETTINGS("Settings", "Settings"),
}

data class OxygenEffect(
    val message: String,
    val confetti: Boolean = false,
)

data class RestTimerState(
    val secondsLeft: Int = 0,
    val totalSeconds: Int = 0,
    val finished: Boolean = false,
    val running: Boolean = false,
)

data class OxygenUiState(
    val state: OxygenState = OxygenState(),
    val snapshots: List<ProgressSnapshot> = emptyList(),
    val route: OxygenRoute = OxygenRoute.DASHBOARD,
    val isLoading: Boolean = true,
    val showSplash: Boolean = true,
    val selectedDay: String = todayStr(),
    val calendarYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val calendarMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val journalDate: String = todayStr(),
    val selectedArea: String = "Chest",
    val bodyView: String = "front",
    val flexMuscle: String? = null,
    val confirmKey: String? = null,
    val backupMessage: String = "",
    val animTrigger: Int = 0,
)

class OxygenViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = OxygenRepository(OxygenDatabase.getInstance(application).oxygenDao())

    private val _uiState = MutableStateFlow(OxygenUiState())
    val uiState: StateFlow<OxygenUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<OxygenEffect>(extraBufferCapacity = 8)
    val effects: SharedFlow<OxygenEffect> = _effects.asSharedFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private var timerJob: Job? = null
    private var flexJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = repository.loadState()
            _uiState.update { it.copy(state = loaded, isLoading = false) }
            if (loaded.anim == "off") {
                _uiState.update { it.copy(showSplash = false) }
            } else {
                delay(950)
                _uiState.update { it.copy(showSplash = false) }
            }
        }
        viewModelScope.launch {
            repository.snapshots.collect { snaps ->
                _uiState.update { it.copy(snapshots = snaps) }
            }
        }
    }

    private fun commit(transform: (OxygenState) -> OxygenState) {
        val next = transform(_uiState.value.state).normalized()
        _uiState.update { it.copy(state = next.copy(savedAt = System.currentTimeMillis()), confirmKey = null) }
        viewModelScope.launch {
            val saved = repository.saveState(next)
            _uiState.update { it.copy(state = saved) }
        }
    }

    private fun emitFx(message: String, confetti: Boolean = false) {
        val allowConfetti = confetti && _uiState.value.state.conf &&
            _uiState.value.state.anim !in listOf("off", "minimal")
        _effects.tryEmit(OxygenEffect(message = message, confetti = allowConfetti))
    }

    private fun triggerMuscleFlex(area: String) {
        flexJob?.cancel()
        _uiState.update { it.copy(flexMuscle = area) }
        flexJob = viewModelScope.launch {
            delay(2000)
            _uiState.update { it.copy(flexMuscle = null) }
        }
    }

    fun navigate(route: OxygenRoute) {
        _uiState.update {
            it.copy(route = route, confirmKey = null, animTrigger = it.animTrigger + 1)
        }
    }

    fun replayAnimations() {
        _uiState.update { it.copy(animTrigger = it.animTrigger + 1) }
        emitFx("Animations replayed", confetti = true)
    }

    // ---- Theme & Settings ----
    fun setPalette(name: String) = commit { it.copy(pal = if (name == "Maroon") null else name) }
    fun setThemeMode(mode: String) = commit { it.copy(theme = if (mode == "auto") null else mode) }
    fun toggleTheme() = commit {
        val next = if ((it.theme ?: "dark") == "dark") "light" else "dark"
        it.copy(theme = next)
    }
    fun setAnimStyle(style: String) {
        commit { it.copy(anim = style.lowercase()) }
        _uiState.update { it.copy(animTrigger = it.animTrigger + 1) }
    }
    fun setCardStyle(style: String) = commit { it.copy(card = style.lowercase()) }
    fun setCelebrations(on: Boolean) = commit { it.copy(conf = on) }
    fun setName(name: String) = commit { it.copy(name = name.trim().take(30)) }
    fun setPhoneGoal(goal: Int) = commit { it.copy(goal = goal.coerceAtLeast(1)) }
    fun setWorkoutGoal(wgoal: Int) = commit { it.copy(wgoal = wgoal.coerceIn(1, 7)) }
    fun setRange(days: Int) = commit { it.copy(rng = days) }
    fun setDefaultCategory(cat: String) = commit { it.copy(defCat = cat) }
    fun setDefaultPriority(pri: String) = commit { it.copy(defPri = pri) }

    // ---- Tasks ----
    fun addTask(title: String, date: String = todayStr(), cat: String = _uiState.value.state.defCat, priority: String = _uiState.value.state.defPri) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        commit {
            it.copy(
                tasks = it.tasks + OxygenTask(
                    id = newUid(),
                    t = clean,
                    d = date.ifBlank { todayStr() },
                    cat = cat,
                    p = priority,
                ),
            )
        }
        emitFx("Task added")
    }

    fun toggleTask(id: String) {
        var becameDone = false
        commit { s ->
            s.copy(
                tasks = s.tasks.map { task ->
                    if (task.id == id) {
                        val nowDone = !task.done
                        becameDone = nowDone
                        task.copy(done = nowDone, doneOn = if (nowDone) todayStr() else null)
                    } else task
                },
            )
        }
        if (becameDone) emitFx("Task done ✓", confetti = true)
    }

    fun deleteTask(id: String) = commit { s -> s.copy(tasks = s.tasks.filterNot { it.id == id }) }
    fun clearCompletedTasks() {
        commit { s -> s.copy(tasks = s.tasks.filterNot { it.done }) }
        emitFx("Completed tasks cleared")
    }

    // ---- Habits ----
    fun addHabit(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        commit { it.copy(habits = it.habits + OxygenHabit(id = newUid(), n = clean)) }
        emitFx("Habit added")
    }

    fun toggleHabitToday(id: String) {
        val today = todayStr()
        var markedDone = false
        var allDone = false
        commit { s ->
            val updated = s.habits.map { habit ->
                if (habit.id == id) {
                    val newLog = habit.log.toMutableMap()
                    if ((newLog[today] ?: 0) > 0) {
                        newLog.remove(today)
                    } else {
                        newLog[today] = 1
                        markedDone = true
                    }
                    habit.copy(log = newLog)
                } else habit
            }
            allDone = updated.isNotEmpty() && updated.all { (it.log[today] ?: 0) > 0 }
            s.copy(habits = updated)
        }
        if (markedDone) emitFx("Habit done 🔥", confetti = allDone)
    }

    fun deleteHabit(id: String) = commit { s -> s.copy(habits = s.habits.filterNot { it.id == id }) }

    // ---- Calendar ----
    fun selectDay(dateStr: String) {
        _uiState.update { it.copy(selectedDay = dateStr) }
    }

    fun shiftCalendarMonth(delta: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, _uiState.value.calendarYear)
            set(Calendar.MONTH, _uiState.value.calendarMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        _uiState.update {
            it.copy(
                calendarYear = cal.get(Calendar.YEAR),
                calendarMonth = cal.get(Calendar.MONTH),
            )
        }
    }

    fun addEvent(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val day = _uiState.value.selectedDay
        commit { it.copy(events = it.events + OxygenEvent(id = newUid(), d = day, t = clean)) }
        emitFx("Event added")
    }

    fun deleteEvent(id: String) = commit { s -> s.copy(events = s.events.filterNot { it.id == id }) }

    // ---- Journal ----
    fun openJournalDate(dateStr: String) {
        _uiState.update { it.copy(journalDate = dateStr) }
    }

    fun saveJournal(text: String, dateStr: String = _uiState.value.journalDate) {
        commit { s ->
            val next = s.journal.toMutableMap()
            if (text.isBlank()) next.remove(dateStr) else next[dateStr] = text
            s.copy(journal = next)
        }
        emitFx("Journal saved")
    }

    fun setMood(moodValue: Int, draftText: String? = null) {
        val jd = _uiState.value.journalDate
        commit { s ->
            val moods = s.mood.toMutableMap()
            if (moods[jd] == moodValue) moods.remove(jd) else moods[jd] = moodValue
            val j = s.journal.toMutableMap()
            if (!draftText.isNullOrBlank()) j[jd] = draftText
            s.copy(mood = moods, journal = j)
        }
    }

    // ---- Fitness ----
    fun selectArea(area: String) {
        _uiState.update { it.copy(selectedArea = area) }
    }

    fun setBodyView(view: String) {
        _uiState.update { it.copy(bodyView = view) }
    }

    fun addWorkout(
        name: String,
        minutes: Int,
        area: String,
        type: String,
        sets: Int,
        reps: Int,
        kg: Double,
        date: String,
    ) {
        val clean = name.trim()
        if (clean.isEmpty() || minutes <= 0) return
        commit { s ->
            s.copy(
                workouts = s.workouts + OxygenWorkout(
                    id = newUid(),
                    d = date.ifBlank { todayStr() },
                    n = clean,
                    m = minutes,
                    a = area,
                    t = type,
                    s = sets.coerceAtLeast(0),
                    r = reps.coerceAtLeast(0),
                    k = kg.coerceAtLeast(0.0),
                ),
            )
        }
        triggerMuscleFlex(area)
        emitFx("Workout logged 💪", confetti = true)
    }

    fun deleteWorkout(id: String) = commit { s -> s.copy(workouts = s.workouts.filterNot { it.id == id }) }

    fun startRestTimer(seconds: Int) {
        timerJob?.cancel()
        _restTimer.value = RestTimerState(secondsLeft = seconds, totalSeconds = seconds, finished = false, running = true)
        timerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1000)
                remaining--
                _restTimer.value = RestTimerState(
                    secondsLeft = remaining,
                    totalSeconds = seconds,
                    finished = remaining == 0,
                    running = remaining > 0,
                )
            }
            vibrateFinished()
            emitFx("Rest finished! Go! 💪")
        }
    }

    fun stopRestTimer() {
        timerJob?.cancel()
        _restTimer.value = RestTimerState()
    }

    private fun vibrateFinished() {
        runCatching {
            val ctx = getApplication<Application>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(300)
                }
            }
        }
    }

    // ---- Calisthenics ----
    fun toggleCalisthenicsStep(skillName: String, stepIndex: Int) {
        commit { s ->
            val current = s.cal[skillName] ?: 0
            val nextLevel = if (current == stepIndex + 1) stepIndex else stepIndex + 1
            val map = s.cal.toMutableMap()
            map[skillName] = nextLevel
            s.copy(cal = map)
        }
    }

    fun selectPlanWeek(index: Int) = commit { s -> s.copy(pw = index.coerceIn(0, (s.plan.size - 1).coerceAtLeast(0))) }

    fun addPlanWeek(copyCurrent: Boolean = false) {
        commit { s ->
            val current = s.plan.getOrNull(s.pw)
            val newWeek = if (copyCurrent && current != null) {
                WeeklyPlan(
                    id = newUid(),
                    n = "${current.n} copy",
                    days = current.days.toList(),
                    done = List(7) { false },
                )
            } else {
                WeeklyPlan(
                    id = newUid(),
                    n = "Week ${s.plan.size + 1}",
                    days = List(7) { "" },
                    done = List(7) { false },
                )
            }
            val nextList = s.plan + newWeek
            s.copy(plan = nextList, pw = nextList.lastIndex)
        }
    }

    fun renamePlanWeek(name: String) = commit { s ->
        val idx = s.pw.coerceIn(0, (s.plan.size - 1).coerceAtLeast(0))
        val updated = s.plan.mapIndexed { i, wp ->
            if (i == idx) wp.copy(n = name.trim().take(30).ifBlank { "Week" }) else wp
        }
        s.copy(plan = updated)
    }

    fun setPlanDayText(dayIdx: Int, text: String) = commit { s ->
        val idx = s.pw.coerceIn(0, (s.plan.size - 1).coerceAtLeast(0))
        val updated = s.plan.mapIndexed { i, wp ->
            if (i == idx) {
                val days = wp.days.toMutableList()
                days[dayIdx] = text
                wp.copy(days = days)
            } else wp
        }
        s.copy(plan = updated)
    }

    fun togglePlanDayDone(dayIdx: Int) = commit { s ->
        val idx = s.pw.coerceIn(0, (s.plan.size - 1).coerceAtLeast(0))
        val updated = s.plan.mapIndexed { i, wp ->
            if (i == idx) {
                val done = wp.done.toMutableList()
                done[dayIdx] = !done[dayIdx]
                wp.copy(done = done)
            } else wp
        }
        s.copy(plan = updated)
    }

    fun deleteCurrentPlanWeek() = commit { s ->
        if (s.plan.size <= 1) {
            s.copy(plan = listOf(WeeklyPlan(id = newUid(), n = "Week 1")), pw = 0)
        } else {
            val idx = s.pw.coerceIn(0, s.plan.lastIndex)
            val next = s.plan.filterIndexed { i, _ -> i != idx }
            s.copy(plan = next, pw = 0)
        }
    }

    fun addRoutine() = commit { s ->
        s.copy(routines = s.routines + CalisthenicsRoutine(id = newUid(), n = "New routine", m = 20, a = "Abs", items = emptyList()))
    }

    fun updateRoutine(id: String, name: String? = null, minutes: Int? = null, area: String? = null) = commit { s ->
        s.copy(
            routines = s.routines.map { r ->
                if (r.id == id) {
                    r.copy(
                        n = name?.trim()?.take(40)?.ifBlank { "Routine" } ?: r.n,
                        m = minutes?.coerceAtLeast(1) ?: r.m,
                        a = area ?: r.a,
                    )
                } else r
            },
        )
    }

    fun addRoutineItem(id: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        commit { s ->
            s.copy(routines = s.routines.map { if (it.id == id) it.copy(items = it.items + clean) else it })
        }
    }

    fun deleteRoutineItem(id: String, index: Int) = commit { s ->
        s.copy(
            routines = s.routines.map { r ->
                if (r.id == id) r.copy(items = r.items.filterIndexed { i, _ -> i != index }) else r
            },
        )
    }

    fun deleteRoutine(id: String) = commit { s ->
        s.copy(routines = s.routines.filterNot { it.id == id })
    }

    fun logRoutine(routine: CalisthenicsRoutine) {
        commit { s ->
            s.copy(
                workouts = s.workouts + OxygenWorkout(
                    id = newUid(),
                    d = todayStr(),
                    n = routine.n,
                    m = routine.m,
                    a = routine.a,
                    t = "Strength",
                ),
            )
        }
        triggerMuscleFlex(routine.a)
        emitFx("Routine logged 💪", confetti = true)
    }

    // ---- Phone Usage ----
    fun savePhoneUsage(minutes: Int?, goal: Int?) = commit { s ->
        val nextPhone = s.phone.toMutableMap()
        if (minutes != null && minutes >= 0) nextPhone[todayStr()] = minutes
        s.copy(phone = nextPhone, goal = goal?.coerceAtLeast(1) ?: s.goal)
    }.also { emitFx("Phone usage saved") }

    // ---- Loved Ones ----
    fun addLovedOne(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        commit { s -> s.copy(loved = s.loved + OxygenLovedOne(id = newUid(), n = clean)) }
        emitFx("Added $clean")
    }

    fun logLovedOneTime(id: String, minutes: Int) {
        if (minutes <= 0) return
        commit { s ->
            s.copy(
                loved = s.loved.map { person ->
                    if (person.id == id) person.copy(log = person.log + LovedOneLog(d = todayStr(), m = minutes))
                    else person
                },
            )
        }
        emitFx("Time logged ♡")
    }

    fun deleteLovedOne(id: String) = commit { s -> s.copy(loved = s.loved.filterNot { it.id == id }) }

    // ---- Snapshots & Backups ----
    fun saveProgressSnapshot(label: String = "") {
        viewModelScope.launch {
            repository.saveSnapshot(label.ifBlank { "Manual save" }, _uiState.value.state)
            emitFx("Progress saved ✓", confetti = true)
        }
    }

    fun restoreSnapshot(snapshot: ProgressSnapshot) {
        val key = "snap_${snapshot.id}"
        if (_uiState.value.confirmKey != key) {
            _uiState.update { it.copy(confirmKey = key) }
            return
        }
        viewModelScope.launch {
            val current = _uiState.value.state
            repository.saveSnapshot("Before restore", current)
            val restored = repository.parseSnapshotState(snapshot)
            if (restored != null) {
                val merged = restored.copy(theme = current.theme, pal = current.pal)
                val saved = repository.saveState(merged)
                _uiState.update { it.copy(state = saved, confirmKey = null) }
                emitFx("Snapshot restored ✓", confetti = true)
            } else {
                _uiState.update { it.copy(confirmKey = null) }
                emitFx("Could not restore snapshot")
            }
        }
    }

    fun deleteSnapshot(id: String) {
        viewModelScope.launch { repository.deleteSnapshot(id) }
    }

    fun snapshotSummary(json: String): String = repository.snapshotSummary(json)

    fun exportBackupJson(): String {
        val json = repository.exportJson(_uiState.value.state)
        commit { it.copy(lastBackup = todayStr()) }
        return json
    }

    fun restoreFromBackupJson(json: String): Boolean {
        val parsed = repository.parseBackupJson(json)
        if (parsed == null) {
            _uiState.update { it.copy(backupMessage = "That doesn’t look like a valid backup.") }
            return false
        }
        commit { parsed }
        _uiState.update { it.copy(backupMessage = "Backup restored successfully!") }
        emitFx("Backup restored ✓", confetti = true)
        return true
    }

    fun clearConfirm() {
        _uiState.update { it.copy(confirmKey = null) }
    }

    fun resetAllData() {
        if (_uiState.value.confirmKey != "reset") {
            _uiState.update { it.copy(confirmKey = "reset") }
            return
        }
        val th = _uiState.value.state.theme
        val pl = _uiState.value.state.pal
        commit { OxygenState(theme = th, pal = pl).normalized() }
        emitFx("All data erased")
    }
}
