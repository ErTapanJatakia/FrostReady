package com.frostready.app

import java.time.LocalDate

/** Pure dashboard projection; keeps date filtering and ordering out of Android views. */
internal data class FrostDashboardSnapshot(
    val totalTasks: Int,
    val completedTasks: Int,
    val pendingTasks: Int,
    val overdueTasks: Int,
    val dueTasks: List<ChecklistTask>
) {
    companion object {
        fun from(tasks: List<ChecklistTask>, today: LocalDate): FrostDashboardSnapshot {
            val completed = tasks.count { it.completed }
            val due = tasks.asSequence()
                .filter { !it.completed }
                .mapNotNull { task ->
                    val date = task.dueDate
                        ?.takeIf { it.isNotBlank() }
                        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                        ?: return@mapNotNull null
                    task to date
                }
                .sortedWith(compareBy<Pair<ChecklistTask, LocalDate>> { it.second }.thenBy { it.first.id })
                .toList()

            return FrostDashboardSnapshot(
                totalTasks = tasks.size,
                completedTasks = completed,
                pendingTasks = tasks.size - completed,
                overdueTasks = due.count { it.second.isBefore(today) },
                dueTasks = due.map { it.first }
            )
        }
    }
}
