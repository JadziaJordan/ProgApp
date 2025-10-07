package com.example.prog7312part2ui.models

data class Article(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val order: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", "", 0, 0)
}