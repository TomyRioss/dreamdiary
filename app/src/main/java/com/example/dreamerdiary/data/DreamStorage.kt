package com.example.dreamerdiary.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class DreamStorage(context: Context) {
    private val file = File(context.filesDir, "dreams.json")
    private val gson = Gson()

    fun load(): MutableList<Dream> {
        if (!file.exists()) return mutableListOf()
        val type = object : TypeToken<MutableList<Dream>>() {}.type
        return gson.fromJson(file.readText(), type) ?: mutableListOf()
    }

    private fun save(dreams: List<Dream>) {
        file.writeText(gson.toJson(dreams))
    }

    fun insert(dream: Dream): List<Dream> {
        val list = load()
        list.add(0, dream)
        save(list)
        return list
    }

    fun update(dream: Dream): List<Dream> {
        val list = load()
        val idx = list.indexOfFirst { it.id == dream.id }
        if (idx >= 0) list[idx] = dream
        save(list)
        return list
    }

    fun delete(id: Long): List<Dream> {
        val list = load()
        list.removeAll { it.id == id }
        save(list)
        return list
    }

    fun getById(id: Long): Dream? = load().find { it.id == id }
}
