package com.example.utilities

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class StreakStatus(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val weeklyStreakCount: Int,
    val restDayShieldUsed: Boolean,
    val restDayShieldAvailable: Boolean,
    val weekDayCompletion: List<Pair<String, Boolean>>
)

object DateUtils {
    private val keyFormatter = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    }

    private fun formatKey(timeMillis: Long): String =
        requireNotNull(keyFormatter.get()).format(Date(timeMillis))

    private fun parseDayIndex(key: String): Long? {
        val parsed = runCatching { requireNotNull(keyFormatter.get()).parse(key) }.getOrNull() ?: return null
        val cal = Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis / (24L * 60L * 60L * 1000L)
    }

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String = formatKey(nowMillis)

    fun dayKeyDaysAgo(daysAgo: Int, nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return formatKey(cal.timeInMillis)
    }

    fun shortDayLabel(
        daysAgo: Int,
        nowMillis: Long = System.currentTimeMillis(),
        locale: Locale = Locale.getDefault()
    ): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return SimpleDateFormat("EEE", locale).format(cal.time)
    }

    fun currentWeekKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            firstDayOfWeek = Calendar.MONDAY
        }
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return "%04d-W%02d".format(Locale.US, year, week)
    }

    fun currentWeekDayKeys(
        nowMillis: Long = System.currentTimeMillis(),
        locale: Locale = Locale.US
    ): List<Pair<String, String>> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        val fmt = SimpleDateFormat("EEEEE", locale)
        return (0 until 7).map { idx ->
            if (idx > 0) cal.add(Calendar.DAY_OF_YEAR, 1)
            val label = fmt.format(cal.time).ifBlank { listOf("M", "T", "W", "T", "F", "S", "S")[idx] }
            label to formatKey(cal.timeInMillis)
        }
    }

    fun computeStreaks(
        activeDateKeys: Set<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<Int, Int> {
        val status = computeFlexibleStreak(activeDateKeys, restDayRecoveryEnabled = false, nowMillis = nowMillis)
        return status.currentStreakDays to status.longestStreakDays
    }

    fun computeFlexibleStreak(
        activeDateKeys: Set<String>,
        restDayRecoveryEnabled: Boolean = true,
        nowMillis: Long = System.currentTimeMillis(),
        locale: Locale = Locale.US
    ): StreakStatus {
        val weekDays = currentWeekDayKeys(nowMillis, locale)
        val weekCompletion = weekDays.map { (label, key) -> label to activeDateKeys.contains(key) }
        val activeThisWeek = weekCompletion.count { it.second }

        if (activeDateKeys.isEmpty()) {
            return StreakStatus(
                currentStreakDays = 0,
                longestStreakDays = 0,
                weeklyStreakCount = 0,
                restDayShieldUsed = false,
                restDayShieldAvailable = restDayRecoveryEnabled,
                weekDayCompletion = weekCompletion
            )
        }

        val sortedDays = activeDateKeys.mapNotNull(::parseDayIndex).distinct().sorted()
        if (sortedDays.isEmpty()) {
            return StreakStatus(0, 0, activeThisWeek, false, restDayRecoveryEnabled, weekCompletion)
        }

        var longest = 1
        var running = 1
        for (i in 1 until sortedDays.size) {
            val diff = (sortedDays[i] - sortedDays[i - 1]).toInt()
            if (diff == 1) {
                running += 1
                if (running > longest) longest = running
            } else {
                running = 1
            }
        }

        var current = 0
        var shieldUsed = false
        var gapsRemaining = if (restDayRecoveryEnabled) 1 else 0
        val startOffset = if (activeDateKeys.contains(todayKey(nowMillis))) 0 else 1
        var offset = startOffset
        var lookbackSteps = 0

        while (lookbackSteps < 365) {
            val key = dayKeyDaysAgo(offset, nowMillis)
            if (activeDateKeys.contains(key)) {
                current += 1
                offset += 1
                lookbackSteps += 1
            } else if (gapsRemaining > 0 && current > 0 && activeDateKeys.contains(dayKeyDaysAgo(offset + 1, nowMillis))) {
                gapsRemaining -= 1
                shieldUsed = true
                offset += 1
                lookbackSteps += 1
            } else {
                break
            }
        }

        return StreakStatus(
            currentStreakDays = current,
            longestStreakDays = maxOf(longest, current),
            weeklyStreakCount = activeThisWeek,
            restDayShieldUsed = shieldUsed,
            restDayShieldAvailable = restDayRecoveryEnabled && !shieldUsed,
            weekDayCompletion = weekCompletion
        )
    }
}
