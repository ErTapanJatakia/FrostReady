package com.frostready.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FrostDashboardTest {
    private val today = LocalDate.parse("2026-12-23")

    @Test fun snapshotCountsCompletionAndOnlyValidIncompleteDueTasks() {
        val tasks = listOf(
            ChecklistTask(1, "Overdue", "Heating", "2026-12-22", false),
            ChecklistTask(2, "Today", "Safety", "2026-12-23", false),
            ChecklistTask(3, "Future", "Supplies", "2026-12-24", false),
            ChecklistTask(4, "Completed", "Heating", "2026-12-20", true),
            ChecklistTask(5, "Invalid", "Safety", "2026-02-30", false),
            ChecklistTask(6, "No date", "Insulation", null, false),
            ChecklistTask(7, "Blank date", "Insulation", "  ", false)
        )

        val snapshot = FrostDashboardSnapshot.from(tasks, today)

        assertEquals(7, snapshot.totalTasks)
        assertEquals(1, snapshot.completedTasks)
        assertEquals(6, snapshot.pendingTasks)
        assertEquals(1, snapshot.overdueTasks)
        assertEquals(listOf(1L, 2L, 3L), snapshot.dueTasks.map { it.id })
    }

    @Test fun dueItemsAreSortedByDateThenStableId() {
        val tasks = listOf(
            ChecklistTask(9, "Later", "Safety", "2026-12-24", false),
            ChecklistTask(8, "Same date higher id", "Safety", "2026-12-23", false),
            ChecklistTask(2, "Same date lower id", "Heating", "2026-12-23", false)
        )

        val snapshot = FrostDashboardSnapshot.from(tasks, today)

        assertEquals(listOf(2L, 8L, 9L), snapshot.dueTasks.map { it.id })
    }

    @Test fun emptyTasksProduceZeroedSnapshot() {
        val snapshot = FrostDashboardSnapshot.from(emptyList(), today)

        assertEquals(0, snapshot.totalTasks)
        assertEquals(0, snapshot.completedTasks)
        assertEquals(0, snapshot.pendingTasks)
        assertEquals(0, snapshot.overdueTasks)
        assertTrue(snapshot.dueTasks.isEmpty())
    }
}
