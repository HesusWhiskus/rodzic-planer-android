package com.rodzicplaner.data.repository

import com.rodzicplaner.data.database.dao.ChildDao
import com.rodzicplaner.data.database.dao.AuditLogDao
import com.rodzicplaner.data.database.entities.Child
import com.rodzicplaner.data.database.entities.AuditLog
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import java.util.*

@RunWith(MockitoJUnitRunner::class)
class ChildRepositoryTest {

    @Mock
    private lateinit var childDao: ChildDao

    @Mock
    private lateinit var auditLogDao: AuditLogDao

    private lateinit var childRepository: ChildRepository

    @Before
    fun setup() {
        childRepository = ChildRepository(childDao, auditLogDao)
    }

    @Test
    fun `getAllActiveChildren returns active children`() = runTest {
        // Given
        val children = listOf(
            createTestChild("1", "Jan", isDeleted = false),
            createTestChild("2", "Anna", isDeleted = false)
        )
        whenever(childDao.getAllActiveChildren()).thenReturn(flowOf(children))

        // When
        val result = childRepository.getAllActiveChildren().first()

        // Then
        assert(result.size == 2)
        assert(result.all { !it.isDeleted })
        verify(childDao).getAllActiveChildren()
    }

    @Test
    fun `getChildById returns child when exists`() = runTest {
        // Given
        val childId = "1"
        val child = createTestChild(childId, "Jan")
        whenever(childDao.getChildById(childId)).thenReturn(child)

        // When
        val result = childRepository.getChildById(childId)

        // Then
        assert(result == child)
        verify(childDao).getChildById(childId)
    }

    @Test
    fun `getChildById returns null when not exists`() = runTest {
        // Given
        val childId = "nonexistent"
        whenever(childDao.getChildById(childId)).thenReturn(null)

        // When
        val result = childRepository.getChildById(childId)

        // Then
        assert(result == null)
        verify(childDao).getChildById(childId)
    }

    @Test
    fun `insertChild saves child and logs audit`() = runTest {
        // Given
        val child = createTestChild("1", "Jan")
        val performedBy = "test_user"

        // When
        childRepository.insertChild(child, performedBy)

        // Then
        verify(childDao).insertChild(child)
        verify(auditLogDao).insertAuditLog(any())
    }

    @Test
    fun `updateChild updates child and logs audit`() = runTest {
        // Given
        val child = createTestChild("1", "Jan")
        val performedBy = "test_user"

        // When
        childRepository.updateChild(child, performedBy)

        // Then
        verify(childDao).updateChild(child)
        verify(auditLogDao).insertAuditLog(any())
    }

    @Test
    fun `softDeleteChild marks child as deleted and logs audit`() = runTest {
        // Given
        val childId = "1"
        val performedBy = "test_user"

        // When
        childRepository.softDeleteChild(childId, performedBy)

        // Then
        verify(childDao).softDeleteChild(childId)
        verify(auditLogDao).insertAuditLog(any())
    }

    @Test
    fun `getActiveChildrenCount returns correct count`() = runTest {
        // Given
        val count = 5
        whenever(childDao.getActiveChildrenCount()).thenReturn(count)

        // When
        val result = childRepository.getActiveChildrenCount()

        // Then
        assert(result == count)
        verify(childDao).getActiveChildrenCount()
    }

    @Test
    fun `searchChildren returns filtered children`() = runTest {
        // Given
        val searchQuery = "Jan"
        val children = listOf(createTestChild("1", "Jan"))
        whenever(childDao.searchChildren(searchQuery)).thenReturn(flowOf(children))

        // When
        val result = childRepository.searchChildren(searchQuery).first()

        // Then
        assert(result.size == 1)
        assert(result.first().name == "Jan")
        verify(childDao).searchChildren(searchQuery)
    }

    private fun createTestChild(
        id: String,
        name: String,
        isDeleted: Boolean = false
    ): Child {
        return Child(
            id = id,
            name = name,
            birthDate = Date(),
            ageInMonths = 24,
            ageInYears = 2,
            favoriteColor = "blue",
            preferredLanguage = "pl",
            isDeleted = isDeleted,
            createdAt = Date(),
            updatedAt = Date()
        )
    }
}
