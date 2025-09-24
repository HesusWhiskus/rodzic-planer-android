package com.rodzicplaner

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule
import com.rodzicplaner.data.database.entities.Child
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.data.database.entities.CalendarNote
import java.util.*

object TestUtils {

    fun createTestChild(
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

    fun createTestTask(
        id: String = UUID.randomUUID().toString(),
        title: String = "Test Task",
        childId: String = "test-child-id"
    ): Task {
        return Task(
            id = id,
            title = title,
            description = "Test description",
            category = "Test",
            priority = 2,
            childId = childId,
            isRecurring = false,
            isCompleted = false,
            createdAt = Date(),
            updatedAt = Date()
        )
    }

    fun createTestNote(
        id: String = UUID.randomUUID().toString(),
        title: String = "Test Note",
        childId: String = "test-child-id"
    ): CalendarNote {
        return CalendarNote(
            id = id,
            title = title,
            content = "Test content",
            date = Date(),
            childId = childId,
            category = "Test",
            isImportant = false,
            createdAt = Date(),
            updatedAt = Date()
        )
    }

    fun ComposeTestRule.waitForElement(
        matcher: SemanticsMatcher,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForText(
        text: String,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForClickable(
        matcher: SemanticsMatcher,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(matcher and isClickable()).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForEnabled(
        matcher: SemanticsMatcher,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(matcher and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForDisplayed(
        matcher: SemanticsMatcher,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForNotDisplayed(
        matcher: SemanticsMatcher,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(matcher).fetchSemanticsNodes().isEmpty()
        }
    }

    fun ComposeTestRule.waitForTextToDisappear(
        text: String,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText(text)).fetchSemanticsNodes().isEmpty()
        }
    }

    fun ComposeTestRule.waitForLoadingToFinish(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Ładowanie...")).fetchSemanticsNodes().isEmpty()
        }
    }

    fun ComposeTestRule.waitForErrorToAppear(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Błąd")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForSuccessMessage(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Sukces")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForConfirmationDialog(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Potwierdź")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForFormValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("jest wymagane")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForNavigation(
        screenName: String,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText(screenName)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForDataToLoad(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Brak danych")).fetchSemanticsNodes().isEmpty()
        }
    }

    fun ComposeTestRule.waitForEmptyState(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Brak danych")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForListToLoad(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Lista")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForSearchResults(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Wyniki wyszukiwania")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForFilterResults(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Filtrowane wyniki")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForSortResults(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Posortowane wyniki")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForExportComplete(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Eksport zakończony")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForImportComplete(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Import zakończony")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForSyncComplete(
        timeoutMillis: Long = 15000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Synchronizacja zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForBackupComplete(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Kopia zapasowa zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForRestoreComplete(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Przywracanie zakończone")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForEncryptionComplete(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Szyfrowanie zakończone")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForDecryptionComplete(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Odszyfrowanie zakończone")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForAuthenticationComplete(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Uwierzytelnianie zakończone")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForAuthorizationComplete(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Autoryzacja zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForAuditLogComplete(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Log audytu zakończony")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForPerformanceComplete(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Optymalizacja zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForMemoryOptimization(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Optymalizacja pamięci zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForDatabaseOptimization(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Optymalizacja bazy danych zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForCacheOptimization(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Optymalizacja cache zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForNetworkOptimization(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Optymalizacja sieci zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForImageOptimization(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Optymalizacja obrazów zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForSecurityScan(
        timeoutMillis: Long = 15000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Skan bezpieczeństwa zakończony")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForComplianceCheck(
        timeoutMillis: Long = 10000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Sprawdzenie zgodności zakończone")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForDataValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja danych zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForIntegrityCheck(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Sprawdzenie integralności zakończone")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForBackupValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja kopii zapasowej zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForRestoreValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja przywracania zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForSyncValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja synchronizacji zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForExportValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja eksportu zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForImportValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja importu zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForEncryptionValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja szyfrowania zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForDecryptionValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja odszyfrowania zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForAuthenticationValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja uwierzytelniania zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForAuthorizationValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja autoryzacji zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForAuditLogValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja logu audytu zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForPerformanceValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja wydajności zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForMemoryValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja pamięci zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForDatabaseValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja bazy danych zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForCacheValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja cache zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForNetworkValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja sieci zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForImageValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja obrazów zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForSecurityValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja bezpieczeństwa zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun ComposeTestRule.waitForComplianceValidation(
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodes(hasText("Walidacja zgodności zakończona")).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
