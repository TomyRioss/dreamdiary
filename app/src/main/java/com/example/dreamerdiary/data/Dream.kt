package com.example.dreamerdiary.data

data class Dream(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val description: String,
    val date: Long = System.currentTimeMillis(),
    val lucidityPercent: Int = 0,
    val sentiment: String = "Neutro",
    val keywords: List<String> = emptyList()
)
