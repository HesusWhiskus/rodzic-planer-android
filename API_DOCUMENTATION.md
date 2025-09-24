# API Documentation

This document describes the internal API of the Rodzic Planer application.

## Table of Contents

- [Architecture Overview](#architecture-overview)
- [Data Layer](#data-layer)
- [Domain Layer](#domain-layer)
- [Presentation Layer](#presentation-layer)
- [Security Layer](#security-layer)
- [Repository Pattern](#repository-pattern)
- [Use Cases](#use-cases)
- [ViewModels](#viewmodels)
- [Database Schema](#database-schema)
- [Error Handling](#error-handling)
- [Testing](#testing)

## Architecture Overview

The application follows Clean Architecture principles with the following layers:

```
┌─────────────────────────────────────┐
│           Presentation Layer        │
│  (UI, ViewModels, Navigation)       │
├─────────────────────────────────────┤
│            Domain Layer             │
│     (Use Cases, Entities)           │
├─────────────────────────────────────┤
│             Data Layer              │
│  (Repository, DAO, Database)        │
├─────────────────────────────────────┤
│           Security Layer            │
│    (Encryption, Authentication)     │
└─────────────────────────────────────┘
```

## Data Layer

### Repository Interfaces

#### ChildRepository
```kotlin
interface ChildRepository {
    fun getAllActiveChildren(): Flow<List<Child>>
    fun getChildById(id: String): Child?
    suspend fun insertChild(child: Child, performedBy: String)
    suspend fun updateChild(child: Child, performedBy: String)
    suspend fun softDeleteChild(id: String, performedBy: String)
    fun getActiveChildrenCount(): Int
    fun searchChildren(query: String): Flow<List<Child>>
}
```

#### TaskRepository
```kotlin
interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    fun getTasksByChild(childId: String): Flow<List<Task>>
    fun getPendingTasks(): Flow<List<Task>>
    fun getCompletedTasks(): Flow<List<Task>>
    fun getTaskById(id: String): Task?
    suspend fun insertTask(task: Task, performedBy: String)
    suspend fun updateTask(task: Task, performedBy: String)
    suspend fun updateTaskCompletion(id: String, isCompleted: Boolean, performedBy: String)
    suspend fun softDeleteTask(id: String, performedBy: String)
    fun getTasksCountForTaskList(taskListId: String): Int
    fun getCompletedTasksCountForTaskList(taskListId: String): Int
}
```

#### CalendarRepository
```kotlin
interface CalendarRepository {
    fun getNotesByDate(date: Date): Flow<List<CalendarNote>>
    fun getNotesByChild(childId: String): Flow<List<CalendarNote>>
    fun getNoteById(id: String): CalendarNote?
    suspend fun insertNote(note: CalendarNote, performedBy: String)
    suspend fun updateNote(note: CalendarNote, performedBy: String)
    suspend fun deleteNote(id: String, performedBy: String)
    fun getNotesCount(): Int
    fun searchNotes(query: String): Flow<List<CalendarNote>>
}
```

### Database Entities

#### Child Entity
```kotlin
@Entity(tableName = "children")
data class Child(
    @PrimaryKey val id: String,
    val name: String,
    val birthDate: Date,
    val ageInMonths: Int,
    val ageInYears: Int,
    val favoriteColor: String?,
    val preferredLanguage: String?,
    val isDeleted: Boolean = false,
    val createdAt: Date,
    val updatedAt: Date
)
```

#### Task Entity
```kotlin
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey val id: String,
    val title: String,
    val description: String?,
    val category: String,
    val priority: Int,
    val childId: String,
    val isRecurring: Boolean,
    val isCompleted: Boolean = false,
    val createdAt: Date,
    val updatedAt: Date
)
```

#### CalendarNote Entity
```kotlin
@Entity(tableName = "calendar_notes")
data class CalendarNote(
    @PrimaryKey val id: String,
    val title: String,
    val content: String?,
    val date: Date,
    val childId: String,
    val category: String,
    val isImportant: Boolean = false,
    val createdAt: Date,
    val updatedAt: Date
)
```

## Domain Layer

### Use Cases

#### ChildUseCase
```kotlin
class ChildUseCase @Inject constructor(
    private val childRepository: ChildRepository
) {
    fun getAllChildren(): Flow<List<Child>> = childRepository.getAllActiveChildren()
    fun getChildById(id: String): Child? = childRepository.getChildById(id)
    suspend fun insertChild(child: Child) = childRepository.insertChild(child, "current_user")
    suspend fun updateChild(child: Child) = childRepository.updateChild(child, "current_user")
    suspend fun deleteChild(id: String) = childRepository.softDeleteChild(id, "current_user")
    fun getChildrenCount(): Int = childRepository.getActiveChildrenCount()
    fun searchChildren(query: String): Flow<List<Child>> = childRepository.searchChildren(query)
}
```

#### TaskUseCase
```kotlin
class TaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    fun getAllTasks(): Flow<List<Task>> = taskRepository.getAllTasks()
    fun getTasksByChild(childId: String): Flow<List<Task>> = taskRepository.getTasksByChild(childId)
    fun getTaskById(id: String): Task? = taskRepository.getTaskById(id)
    suspend fun insertTask(task: Task) = taskRepository.insertTask(task, "current_user")
    suspend fun updateTask(task: Task) = taskRepository.updateTask(task, "current_user")
    suspend fun toggleTaskCompletion(id: String) = taskRepository.updateTaskCompletion(id, true, "current_user")
    suspend fun deleteTask(id: String) = taskRepository.softDeleteTask(id, "current_user")
    fun getTasksCountForTaskList(taskListId: String): Int = taskRepository.getTasksCountForTaskList(taskListId)
    fun getCompletedTasksCountForTaskList(taskListId: String): Int = taskRepository.getCompletedTasksCountForTaskList(taskListId)
}
```

#### CalendarUseCase
```kotlin
class CalendarUseCase @Inject constructor(
    private val calendarRepository: CalendarRepository
) {
    fun getNotesByDate(date: Date): Flow<List<CalendarNote>> = calendarRepository.getNotesByDate(date)
    fun getNotesByChild(childId: String): Flow<List<CalendarNote>> = calendarRepository.getNotesByChild(childId)
    fun getNoteById(id: String): CalendarNote? = calendarRepository.getNoteById(id)
    suspend fun insertNote(note: CalendarNote) = calendarRepository.insertNote(note, "current_user")
    suspend fun updateNote(note: CalendarNote) = calendarRepository.updateNote(note, "current_user")
    suspend fun deleteNote(id: String) = calendarRepository.deleteNote(id, "current_user")
    fun getNotesCount(): Int = calendarRepository.getNotesCount()
    fun searchNotes(query: String): Flow<List<CalendarNote>> = calendarRepository.searchNotes(query)
}
```

## Presentation Layer

### ViewModels

#### ChildProfileViewModel
```kotlin
@HiltViewModel
class ChildProfileViewModel @Inject constructor(
    private val childUseCase: ChildUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ChildProfileUiState())
    val uiState: StateFlow<ChildProfileUiState> = _uiState.asStateFlow()

    fun loadChildren() {
        viewModelScope.launch {
            childUseCase.getAllChildren().collect { children ->
                _uiState.value = _uiState.value.copy(children = children)
            }
        }
    }

    fun deleteChild(childId: String) {
        viewModelScope.launch {
            try {
                childUseCase.deleteChild(childId)
                loadChildren() // Refresh list
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd usuwania: ${e.message}"
                )
            }
        }
    }
}
```

#### TaskListViewModel
```kotlin
@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskUseCase: TaskUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    fun loadTasks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val tasks = taskUseCase.getAllTasks()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    tasks = tasks
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Błąd ładowania: ${e.message}"
                )
            }
        }
    }

    fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch {
            try {
                taskUseCase.toggleTaskCompletion(taskId)
                loadTasks() // Refresh tasks
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd aktualizacji: ${e.message}"
                )
            }
        }
    }
}
```

### UI State Classes

#### ChildProfileUiState
```kotlin
data class ChildProfileUiState(
    val children: List<Child> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

#### TaskListUiState
```kotlin
data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val selectedFilter: String = "all",
    val isLoading: Boolean = false,
    val error: String? = null
)
```

## Security Layer

### Encryption Repository
```kotlin
interface EncryptionRepository {
    fun encryptData(data: String): String
    fun decryptData(encryptedData: String): String
    fun encryptChildData(data: String): String
    fun decryptChildData(encryptedData: String): String
    fun generateDatabasePassphrase(): String
    fun generateEncryptionKey(): String
    fun encryptExportData(data: String): String
    fun decryptImportData(encryptedData: String): String
    fun generateHMAC(data: String): String
    fun verifyHMAC(data: String, hmac: String): Boolean
}
```

### Audit Repository
```kotlin
interface AuditRepository {
    suspend fun logOperation(
        entityType: String,
        entityId: String,
        operation: String,
        performedBy: String,
        oldValues: String?,
        newValues: String?
    )
    fun getAuditLogs(entityType: String? = null, entityId: String? = null): Flow<List<AuditLog>>
    suspend fun cleanupOldAuditLogs(daysToKeep: Int)
}
```

## Database Schema

### Tables

#### children
```sql
CREATE TABLE children (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    birth_date INTEGER NOT NULL,
    age_in_months INTEGER NOT NULL,
    age_in_years INTEGER NOT NULL,
    favorite_color TEXT,
    preferred_language TEXT,
    is_deleted INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);
```

#### tasks
```sql
CREATE TABLE tasks (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT,
    category TEXT NOT NULL,
    priority INTEGER NOT NULL,
    child_id TEXT NOT NULL,
    is_recurring INTEGER NOT NULL DEFAULT 0,
    is_completed INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    FOREIGN KEY (child_id) REFERENCES children (id)
);
```

#### calendar_notes
```sql
CREATE TABLE calendar_notes (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    content TEXT,
    date INTEGER NOT NULL,
    child_id TEXT NOT NULL,
    category TEXT NOT NULL,
    is_important INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    FOREIGN KEY (child_id) REFERENCES children (id)
);
```

### Indexes
```sql
CREATE INDEX idx_children_is_deleted ON children (is_deleted);
CREATE INDEX idx_tasks_child_id ON tasks (child_id);
CREATE INDEX idx_tasks_is_completed ON tasks (is_completed);
CREATE INDEX idx_calendar_notes_date ON calendar_notes (date);
CREATE INDEX idx_calendar_notes_child_id ON calendar_notes (child_id);
```

## Error Handling

### Error Types
```kotlin
sealed class AppError : Exception() {
    object NetworkError : AppError()
    object DatabaseError : AppError()
    object EncryptionError : AppError()
    object ValidationError : AppError()
    object AuthenticationError : AppError()
    data class GenericError(val message: String) : AppError()
}
```

### Error Handling in ViewModels
```kotlin
fun handleError(error: Throwable) {
    val errorMessage = when (error) {
        is AppError.NetworkError -> "Błąd sieci"
        is AppError.DatabaseError -> "Błąd bazy danych"
        is AppError.EncryptionError -> "Błąd szyfrowania"
        is AppError.ValidationError -> "Błąd walidacji"
        is AppError.AuthenticationError -> "Błąd uwierzytelniania"
        is AppError.GenericError -> error.message
        else -> "Nieznany błąd"
    }
    
    _uiState.value = _uiState.value.copy(error = errorMessage)
}
```

## Testing

### Unit Tests
```kotlin
@RunWith(MockitoJUnitRunner::class)
class ChildRepositoryTest {
    @Mock
    private lateinit var childDao: ChildDao
    
    @Mock
    private lateinit var auditLogDao: AuditLogDao
    
    private lateinit var childRepository: ChildRepository

    @Test
    fun `getAllActiveChildren returns active children`() = runTest {
        // Given
        val children = listOf(createTestChild())
        whenever(childDao.getAllActiveChildren()).thenReturn(flowOf(children))

        // When
        val result = childRepository.getAllActiveChildren().first()

        // Then
        assertThat(result).isEqualTo(children)
        verify(childDao).getAllActiveChildren()
    }
}
```

### Integration Tests
```kotlin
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

    @Test
    fun `insert and retrieve child`() = runTest {
        // Given
        val child = createTestChild()

        // When
        database.childDao().insertChild(child)
        val retrievedChild = database.childDao().getChildById(child.id)

        // Then
        assertThat(retrievedChild).isEqualTo(child)
    }
}
```

## API Usage Examples

### Creating a Child
```kotlin
val child = Child(
    id = UUID.randomUUID().toString(),
    name = "Jan Kowalski",
    birthDate = Date(),
    ageInMonths = 24,
    ageInYears = 2,
    favoriteColor = "blue",
    preferredLanguage = "pl",
    isDeleted = false,
    createdAt = Date(),
    updatedAt = Date()
)

childUseCase.insertChild(child)
```

### Creating a Task
```kotlin
val task = Task(
    id = UUID.randomUUID().toString(),
    title = "Mycie zębów",
    description = "Wieczorne mycie zębów",
    category = "Codzienne",
    priority = 2,
    childId = child.id,
    isRecurring = true,
    isCompleted = false,
    createdAt = Date(),
    updatedAt = Date()
)

taskUseCase.insertTask(task)
```

### Creating a Calendar Note
```kotlin
val note = CalendarNote(
    id = UUID.randomUUID().toString(),
    title = "Wizyta u lekarza",
    content = "Kontrola u pediatry",
    date = Date(),
    childId = child.id,
    category = "Zdrowie",
    isImportant = true,
    createdAt = Date(),
    updatedAt = Date()
)

calendarUseCase.insertNote(note)
```

---

**Last updated**: January 1, 2024
**Version**: 1.0.0
