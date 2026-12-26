package com.studyflow.planner.data

enum class Priority(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    companion object {
        fun fromName(name: String): Priority =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MEDIUM
    }
}

data class Task(
    val id: String,
    val title: String,
    val subject: String,
    val description: String,
    val dueDate: String,
    val priority: Priority,
    val completed: Boolean,
    val createdAt: Long
)
