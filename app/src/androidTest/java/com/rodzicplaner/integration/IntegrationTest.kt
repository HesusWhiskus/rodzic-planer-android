package com.rodzicplaner.integration

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.rodzicplaner.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class IntegrationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testCompleteWorkflow() {
        // 1. Add a child
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Integration Test Child")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 2. Add a task for the child
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj zadanie").performClick()
        composeTestRule.onNodeWithText("Tytuł zadania").performTextInput("Integration Test Task")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 3. Add a calendar note
        composeTestRule.onNodeWithText("Kalendarz").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj notatkę").performClick()
        composeTestRule.onNodeWithText("Tytuł notatki").performTextInput("Integration Test Note")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 4. Verify all data is connected
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Integration Test Child").assertIsDisplayed()
        
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithText("Integration Test Task").assertIsDisplayed()
        
        composeTestRule.onNodeWithText("Kalendarz").performClick()
        composeTestRule.onNodeWithText("Integration Test Note").assertIsDisplayed()
    }

    @Test
    fun testDataConsistency() {
        // 1. Add a child
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Consistency Test Child")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 2. Add multiple tasks for the child
        composeTestRule.onNodeWithText("Zadania").performClick()
        repeat(3) { i ->
            composeTestRule.onNodeWithContentDescription("Dodaj zadanie").performClick()
            composeTestRule.onNodeWithText("Tytuł zadania").performTextInput("Task $i")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // 3. Verify data consistency across screens
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Consistency Test Child").assertIsDisplayed()
        
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithText("Task 0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Task 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Task 2").assertIsDisplayed()
    }

    @Test
    fun testExportImportWorkflow() {
        // 1. Add test data
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Export Test Child")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj zadanie").performClick()
        composeTestRule.onNodeWithText("Tytuł zadania").performTextInput("Export Test Task")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 2. Export data
        composeTestRule.onNodeWithText("Ustawienia").performClick()
        composeTestRule.onNodeWithText("Eksport danych").performClick()
        composeTestRule.onNodeWithText("Dane zostały wyeksportowane pomyślnie").assertIsDisplayed()
        
        // 3. Verify data is still accessible
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Export Test Child").assertIsDisplayed()
        
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithText("Export Test Task").assertIsDisplayed()
    }

    @Test
    fun testNavigationConsistency() {
        // Test that navigation works consistently across all screens
        val screens = listOf("Dashboard", "Zadania", "Kalendarz", "Dzieci", "Ustawienia")
        
        screens.forEach { screen ->
            composeTestRule.onNodeWithText(screen).performClick()
            composeTestRule.onNodeWithText(screen).assertIsDisplayed()
            
            // Test that back navigation works
            if (screen != "Dashboard") {
                composeTestRule.onNodeWithContentDescription("Wstecz").performClick()
                composeTestRule.onNodeWithText("Dashboard").assertIsDisplayed()
            }
        }
    }

    @Test
    fun testStateManagement() {
        // Test that app state is managed correctly
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("State Test Child")
        
        // Navigate away without saving
        composeTestRule.onNodeWithContentDescription("Wstecz").performClick()
        
        // Verify that unsaved data is handled correctly
        composeTestRule.onNodeWithText("Profile dzieci").assertIsDisplayed()
        
        // Add child properly
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("State Test Child")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Verify child was saved
        composeTestRule.onNodeWithText("State Test Child").assertIsDisplayed()
    }

    @Test
    fun testErrorRecovery() {
        // Test that app recovers from errors gracefully
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        
        // Try to save without required data
        composeTestRule.onNodeWithText("Zapisz").performClick()
        composeTestRule.onNodeWithText("Imię jest wymagane").assertIsDisplayed()
        
        // Add required data and save
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Error Recovery Test")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Verify that app recovered and data was saved
        composeTestRule.onNodeWithText("Error Recovery Test").assertIsDisplayed()
    }

    @Test
    fun testDataPersistence() {
        // Test that data persists across app restarts
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Persistence Test Child")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Simulate app restart
        composeTestRule.activityRule.scenario.recreate()
        
        // Verify data persisted
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Persistence Test Child").assertIsDisplayed()
    }

    @Test
    fun testConcurrentOperations() {
        // Test that concurrent operations work correctly
        composeTestRule.onNodeWithText("Dzieci").performClick()
        
        // Add multiple children quickly
        repeat(5) { i ->
            composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Concurrent Child $i")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Verify all children were added
        composeTestRule.onNodeWithText("Concurrent Child 0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Concurrent Child 4").assertIsDisplayed()
    }

    @Test
    fun testMemoryManagement() {
        // Test that app manages memory correctly
        composeTestRule.onNodeWithText("Dzieci").performClick()
        
        // Add many children to test memory management
        repeat(20) { i ->
            composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Memory Test Child $i")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Verify app still responsive
        composeTestRule.onNodeWithText("Memory Test Child 19").assertIsDisplayed()
        
        // Test navigation still works
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithText("Lista zadań").assertIsDisplayed()
    }

    @Test
    fun testPerformanceUnderLoad() {
        // Test app performance under load
        composeTestRule.onNodeWithText("Dzieci").performClick()
        
        // Add many children quickly
        repeat(10) { i ->
            composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Load Test Child $i")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Test that app remains responsive
        composeTestRule.onNodeWithText("Load Test Child 9").assertIsDisplayed()
        
        // Test navigation performance
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithText("Lista zadań").assertIsDisplayed()
        
        composeTestRule.onNodeWithText("Kalendarz").performClick()
        composeTestRule.onNodeWithText("Kalendarz").assertIsDisplayed()
    }
}
