package com.example.prog7312part2ui.models

import com.google.firebase.firestore.IgnoreExtraProperties
import java.io.Serializable

data class Classroom(
    val title: String = "",
    val teacher: String = "",
    val location: String = "",
    val description: String = "",
    val isAllYear: Boolean = false,
    val isRecurring: Boolean = false,
    val semester: String = "",
    val attachmentUri: String = ""
) : java.io.Serializable
