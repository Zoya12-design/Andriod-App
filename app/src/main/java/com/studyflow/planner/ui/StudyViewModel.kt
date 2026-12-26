package com.studyflow.planner.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.studyflow.planner.data.Priority
import com.studyflow.planner.data.Task
import com.studyflow.planner.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository(application)

    private val _tasks = MutableStateFlow(sortTasks(repository.getTasks()))
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _subjects = MutableStateFlow(repository.getSubjects())
    val subjects: StateFlow<List<String>> = _subjects.asStateFlow()

    fun addTask(
        title: String,
        subject: String,
        description: String,
        dueDate: String,
        priority: Priority
    ) {
        val task = Task(
            id = repository.newId(),
            title = title.trim(),
            subject = subject.trim(),
            description = description.trim(),
            dueDate = dueDate,
            priority = priority,
            completed = false,
            createdAt = System.currentTimeMillis()
        )
        persistTasks(_tasks.value + task)
        ensureSubject(task.subject)
    }

    fun updateTask(
        id: String,
        title: String,
        subject: String,
        description: String,
        dueDate: String,
        priority: Priority
    ): Boolean {
        val current = _tasks.value
        val existing = current.firstOrNull { it.id == id } ?: return false
        val updated = existing.copy(
            title = title.trim(),
            subject = subject.trim(),
            description = description.trim(),
            dueDate = dueDate,
            priority = priority
        )
        persistTasks(current.map { if (it.id == id) updated else it })
        ensureSubject(updated.subject)
        return true
    }

    fun toggleTask(id: String, completed: Boolean) {
        val updated = _tasks.value.map { task ->
            if (task.id == id) task.copy(completed = completed) else task
        }
        persistTasks(updated)
    }

    fun deleteTask(id: String) {
        persistTasks(_tasks.value.filterNot { it.id == id })
    }

    fun addSubject(rawName: String): String? {
        val name = rawName.trim()
        if (name.isEmpty()) return "Please enter a subject name."
        if (name.length > 40) return "Use 40 characters or fewer."
        if (_subjects.value.any { it.equals(name, ignoreCase = true) }) {
            return "This subject already exists."
        }
        val updated = _subjects.value + name
        _subjects.value = updated
        repository.saveSubjects(updated)
        return null
    }

    fun deleteSubject(name: String): String? {
        val inUse = _tasks.value.any { it.subject.equals(name, ignoreCase = true) }
        if (inUse) {
            return "This subject still has tasks. Delete or move those tasks first."
        }
        val updated = _subjects.value.filterNot { it.equals(name, ignoreCase = true) }
        _subjects.value = updated
        repository.saveSubjects(updated)
        return null
    }

    fun resetTasks() {
        _tasks.value = emptyList()
        repository.saveTasks(emptyList())
    }

    private fun ensureSubject(name: String) {
        if (_subjects.value.any { it.equals(name, ignoreCase = true) }) return
        val updated = _subjects.value + name
        _subjects.value = updated
        repository.saveSubjects(updated)
    }

    private fun persistTasks(tasks: List<Task>) {
        val sorted = sortTasks(tasks)
        _tasks.value = sorted
        repository.saveTasks(sorted)
    }

    private fun sortTasks(tasks: List<Task>): List<Task> {
        return tasks.sortedWith(
            compareBy<Task> { it.completed }
                .thenBy { it.dueDate }
                .thenBy { it.priority.ordinal }
                .thenByDescending { it.createdAt }
        )
    }
}
