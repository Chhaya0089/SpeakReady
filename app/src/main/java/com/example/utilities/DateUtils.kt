package com.example.utilities

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayLabelFormat = SimpleDateFormat("EEE", Locale.US)

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String =
        keyFormat.format(Date(nowMillis))

    fun dayKeyDaysAgo(daysAgo: Int, nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return keyFormat.format(cal.time)
    }

    fun shortDayLabel(daysAgo: Int, nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return dayLabelFormat.format(cal.time)
    }

    fun computeStreaks(activeDateKeys: Set<String>, nowMillis: Long = System.currentTimeMillis()): Pair<Int, Int> {
        if (activeDateKeys.isEmpty()) return 0 to 0

        val sortedDates = activeDateKeys.mapNotNull { key ->
            runCatching { keyFormat.parse(key)?.time }.getOrNull()
        }.sorted()

        if (sortedDates.isEmpty()) return 0 to 0

        val oneDayMs = 24L * 60L * 60L * 1000L
        var longest = 1
        var running = 1
        for (i in 1 until sortedDates.size) {
            val diffDays = ((sortedDates[i] - sortedDates[i - 1]) / oneDayMs).toInt()
            if (diffDays == 1) {
                running += 1
                if (running > longest) longest = running
            } else if (diffDays > 1) {
                running = 1
            }
        }

        // Current streak checks consecutive days ending today or yesterday
        var current = 0
        val startOffset = if (activeDateKeys.contains(todayKey(nowMillis))) 0 else 1
        var offset = startOffset
        while (activeDateKeys.contains(dayKeyDaysAgo(offset, nowMillis))) {
            current += 1
            offset += 1
        }

        return current to maxOf(longest, current)
    }
}
