package com.studyflow.planner.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class TaskRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getTasks(): List<Task> {
        val raw = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        return parseTasks(raw)
    }

    fun saveTasks(tasks: List<Task>) {
        val array = JSONArray()
        tasks.forEach { task ->
            array.put(
                JSONObject()
                    .put("id", task.id)
                    .put("title", task.title)
                    .put("subject", task.subject)
                    .put("description", task.description)
                    .put("dueDate", task.dueDate)
                    .put("priority", task.priority.name)
                    .put("completed", task.completed)
                    .put("createdAt", task.createdAt)
            )
        }
        prefs.edit().putString(KEY_TASKS, array.toString()).commit()
    }

    fun getSubjects(): List<String> {
        if (!prefs.contains(KEY_SUBJECTS)) {
            saveSubjects(DEFAULT_SUBJECTS)
            return DEFAULT_SUBJECTS
        }
        val raw = prefs.getString(KEY_SUBJECTS, null) ?: return DEFAULT_SUBJECTS
        return parseSubjects(raw)
    }

    fun saveSubjects(subjects: List<String>) {
        val array = JSONArray()
        subjects.forEach { array.put(it) }
        prefs.edit().putString(KEY_SUBJECTS, array.toString()).commit()
    }

    fun newId(): String = UUID.randomUUID().toString()

    private fun parseTasks(raw: String): List<Task> {
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val id = item.optString("id")
                    val title = item.optString("title")
                    val subject = item.optString("subject")
                    val dueDate = item.optString("dueDate")
                    if (id.isBlank() || title.isBlank() || subject.isBlank() || dueDate.isBlank()) {
                        continue
                    }
                    add(
                        Task(
                            id = id,
                            title = title,
                            subject = subject,
                            description = item.optString("description"),
                            dueDate = dueDate,
                            priority = Priority.fromName(item.optString("priority")),
                            completed = item.optBoolean("completed", false),
                            createdAt = item.optLong("createdAt", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseSubjects(raw: String): List<String> {
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val name = array.optString(index).trim()
                    if (name.isNotEmpty()) add(name)
                }
            }
        } catch (_: Exception) {
            DEFAULT_SUBJECTS
        }
    }

    companion object {
        private const val PREFS_NAME = "studyflow_prefs"
        private const val KEY_TASKS = "tasks_json"
        private const val KEY_SUBJECTS = "subjects_json"

        val DEFAULT_SUBJECTS = listOf(
            "Mathematics",
            "Physics",
            "English",
            "Computer Science",
            "History"
        )
    }
}
