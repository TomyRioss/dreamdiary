package com.example.dreamerdiary.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dreamerdiary.data.Dream
import com.example.dreamerdiary.data.DreamStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class StreakData(val current: Int, val max: Int, val totalDays: Int)

class DreamViewModel(app: Application) : AndroidViewModel(app) {
    private val storage = DreamStorage(app)
    private val _dreams = MutableStateFlow<List<Dream>>(emptyList())
    val dreams: StateFlow<List<Dream>> = _dreams

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _dreams.value = storage.load()
        }
    }

    fun getById(id: Long): Dream? = storage.getById(id)

    fun save(dream: Dream) = viewModelScope.launch(Dispatchers.IO) {
        _dreams.value = if (storage.getById(dream.id) == null)
            storage.insert(dream) else storage.update(dream)
    }

    fun delete(id: Long) = viewModelScope.launch(Dispatchers.IO) {
        _dreams.value = storage.delete(id)
    }

    fun computeStreak(dreams: List<Dream>): StreakData {
        if (dreams.isEmpty()) return StreakData(0, 0, 0)
        val days = dreams.map { normalizeDay(it.date) }.toSortedSet(reverseOrder()).toList()
        val totalDays = days.size
        val today = normalizeDay(System.currentTimeMillis())
        val yesterday = today - 86_400_000L

        val current = if (days.first() < yesterday) 0 else {
            var streak = 0
            var expected = days.first()
            for (day in days) {
                if (day == expected) { streak++; expected -= 86_400_000L } else break
            }
            streak
        }

        var maxStreak = 1
        var running = 1
        for (i in 1 until days.size) {
            if (days[i - 1] - days[i] == 86_400_000L) {
                running++
                if (running > maxStreak) maxStreak = running
            } else running = 1
        }

        return StreakData(current, maxOf(maxStreak, current), totalDays)
    }

    fun topKeywords(dreams: List<Dream>, n: Int = 10): List<Pair<String, Int>> =
        dreams.flatMap { it.keywords.map { k -> k.trim().lowercase() } }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()
            .entries.sortedByDescending { it.value }
            .take(n)
            .map { it.key to it.value }

    fun sentimentDistribution(dreams: List<Dream>): Map<String, Int> =
        dreams.groupingBy { it.sentiment.ifEmpty { "Neutro" } }.eachCount()

    fun averageLucidity(dreams: List<Dream>): Int =
        if (dreams.isEmpty()) 0 else dreams.sumOf { it.lucidityPercent } / dreams.size

    private fun normalizeDay(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
