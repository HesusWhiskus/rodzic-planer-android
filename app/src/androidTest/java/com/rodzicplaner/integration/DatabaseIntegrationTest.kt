package com.rodzicplaner.integration

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rodzicplaner.data.database.RodzicPlanerDatabase
import com.rodzicplaner.data.database.entities.Child
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.data.database.entities.CalendarNote
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@RunWith(AndroidJUnit4::class)
class DatabaseIntegrationTest {

    private lateinit var database: RodzicPlanerDatabase

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            RodzicPlanerDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `insert and retrieve child`() = runTest {
        // Given
        val child = createTestChild()

        // When
        database.childDao().insertChild(child)
        val retrievedChild = database.childDao().getChildById(child.id)

        // Then
        assertNotNull(retrievedChild)
        assertEquals(child.id, retrievedChild.id)
        assertEquals(child.name, retrievedChild.name)
    }

    @Test
    fun `insert and retrieve task`() = runTest {
        // Given
        val child = createTestChild()
        val task = createTestTask(child.id)

        // When
        database.childDao().insertChild(child)
        database.taskDao().insertTask(task)
        val retrievedTask = database.taskDao().getTaskById(task.id)

        // Then
        assertNotNull(retrievedTask)
        assertEquals(task.id, retrievedTask.id)
        assertEquals(task.title, retrievedTask.title)
        assertEquals(task.childId, retrievedTask.childId)
    }

    @Test
    fun `insert and retrieve calendar note`() = runTest {
        // Given
        val child = createTestChild()
        val note = createTestNote(child.id)

        // When
        database.childDao().insertChild(child)
        database.calendarNoteDao().insertNote(note)
        val retrievedNote = database.calendarNoteDao().getNoteById(note.id)

        // Then
        assertNotNull(retrievedNote)
        assertEquals(note.id, retrievedNote.id)
        assertEquals(note.title, retrievedNote.title)
        assertEquals(note.childId, retrievedNote.childId)
    }

    @Test
    fun `get tasks by child returns correct tasks`() = runTest {
        // Given
        val child1 = createTestChild("1", "Child 1")
        val child2 = createTestChild("2", "Child 2")
        val task1 = createTestTask("1", "Task 1", child1.id)
        val task2 = createTestTask("2", "Task 2", child1.id)
        val task3 = createTestTask("3", "Task 3", child2.id)

        // When
        database.childDao().insertChild(child1)
        database.childDao().insertChild(child2)
        database.taskDao().insertTask(task1)
        database.taskDao().insertTask(task2)
        database.taskDao().insertTask(task3)

        val child1Tasks = database.taskDao().getTasksByChild(child1.id)
        val child2Tasks = database.taskDao().getTasksByChild(child2.id)

        // Then
        assertEquals(2, child1Tasks.size)
        assertEquals(1, child2Tasks.size)
        assert(child1Tasks.all { it.childId == child1.id })
        assert(child2Tasks.all { it.childId == child2.id })
    }

    @Test
    fun `soft delete child marks as deleted`() = runTest {
        // Given
        val child = createTestChild()

        // When
        database.childDao().insertChild(child)
        database.childDao().softDeleteChild(child.id)
        val retrievedChild = database.childDao().getChildById(child.id)

        // Then
        assertNull(retrievedChild)
    }

    @Test
    fun `get active children excludes deleted`() = runTest {
        // Given
        val child1 = createTestChild("1", "Child 1")
        val child2 = createTestChild("2", "Child 2")

        // When
        database.childDao().insertChild(child1)
        database.childDao().insertChild(child2)
        database.childDao().softDeleteChild(child1.id)

        val activeChildren = database.childDao().getAllActiveChildren()

        // Then
        assertEquals(1, activeChildren.size)
        assertEquals(child2.id, activeChildren.first().id)
    }

    @Test
    fun `get pending tasks returns only pending`() = runTest {
        // Given
        val child = createTestChild()
        val pendingTask = createTestTask("1", "Pending Task", child.id, false)
        val completedTask = createTestTask("2", "Completed Task", child.id, true)

        // When
        database.childDao().insertChild(child)
        database.taskDao().insertTask(pendingTask)
        database.taskDao().insertTask(completedTask)

        val pendingTasks = database.taskDao().getPendingTasks()
        val completedTasks = database.taskDao().getCompletedTasks()

        // Then
        assertEquals(1, pendingTasks.size)
        assertEquals(1, completedTasks.size)
        assert(pendingTasks.all { !it.isCompleted })
        assert(completedTasks.all { it.isCompleted })
    }

    private fun createTestChild(
        id: String = UUID.randomUUID().toString(),
        name: String = "Test Child"
    ): Child {
        return Child(
            id = id,
            name = name,
            birthDate = Date(),
            ageInMonths = 24,
            ageInYears = 2,
            favoriteColor = "blue",
            preferredLanguage = "pl",
            isDeleted = false,
            createdAt = Date(),
            updatedAt = Date()
        )
    }

    private fun createTestTask(
        id: String = UUID.randomUUID().toString(),
        title: String = "Test Task",
        childId: String = "child1",
        isCompleted: Boolean = false
    ): Task {
        return Task(
            id = id,
            title = title,
            description = "Test description",
            category = "Test",
            priority = 2,
            childId = childId,
            isRecurring = false,
            isCompleted = isCompleted,
            createdAt = Date(),
            updatedAt = Date()
        )
    }

    private fun createTestNote(
        childId: String = "child1"
    ): CalendarNote {
        return CalendarNote(
            id = UUID.randomUUID().toString(),
            title = "Test Note",
            content = "Test content",
            date = Date(),
            childId = childId,
            category = "Test",
            isImportant = false,
            createdAt = Date(),
            updatedAt = Date()
        )
    }
}
