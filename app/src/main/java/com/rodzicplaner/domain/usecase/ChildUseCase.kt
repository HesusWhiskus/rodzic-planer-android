package com.rodzicplaner.domain.usecase

import com.rodzicplaner.data.database.entities.Child
import com.rodzicplaner.data.repository.ChildRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChildUseCase @Inject constructor(
    private val childRepository: ChildRepository
) {
    fun getAllChildren(): Flow<List<Child>> = childRepository.getAllActiveChildren()

    suspend fun getChildById(childId: String): Child? = childRepository.getChildById(childId)

    fun getChildByIdFlow(childId: String): Flow<Child?> = childRepository.getChildByIdFlow(childId)

    suspend fun insertChild(child: Child, performedBy: String = "user") {
        childRepository.insertChild(child, performedBy)
    }

    suspend fun updateChild(child: Child, performedBy: String = "user") {
        childRepository.updateChild(child, performedBy)
    }

    suspend fun deleteChild(childId: String, performedBy: String = "user") {
        childRepository.softDeleteChild(childId, performedBy)
    }

    suspend fun selectChild(childId: String) {
        // TODO: Implement child selection logic
        // This could involve updating a preference or setting a current child
    }

    suspend fun getActiveChildrenCount(): Int = childRepository.getActiveChildrenCount()

    fun searchChildren(searchQuery: String): Flow<List<Child>> = 
        childRepository.searchChildren(searchQuery)
}
