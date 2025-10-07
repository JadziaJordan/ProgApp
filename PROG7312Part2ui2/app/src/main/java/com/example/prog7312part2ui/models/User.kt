package com.example.prog7312part2ui.models

data class User(
    val uid: String = "",
    val email: String = "",
    val username: String = "",
    val firstName: String = "",
    val surname: String = "",
    val phone: String = "",
    val profileImageUrl: String = ""
) {
    constructor() : this("", "", "", "", "", "", "")
}