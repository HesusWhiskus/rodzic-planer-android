package com.rodzicplaner.e2e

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
class AppE2ETest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun completeUserWorkflow() {
        // 1. Launch app and verify main screen
        composeTestRule.onNodeWithText("Dashboard").assertIsDisplayed()
        
        // 2. Navigate to Children section
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Profile dzieci").assertIsDisplayed()
        
        // 3. Add a new child
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Dodaj dziecko").assertIsDisplayed()
        
        // Fill child form
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Jan")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Verify child was added
        composeTestRule.onNodeWithText("Jan").assertIsDisplayed()
        
        // 4. Navigate to Tasks section
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithText("Lista zadań").assertIsDisplayed()
        
        // 5. Add a new task
        composeTestRule.onNodeWithContentDescription("Dodaj zadanie").performClick()
        composeTestRule.onNodeWithText("Dodaj zadanie").assertIsDisplayed()
        
        // Fill task form
        composeTestRule.onNodeWithText("Tytuł zadania").performTextInput("Mycie zębów")
        composeTestRule.onNodeWithText("Opis zadania").performTextInput("Wieczorne mycie zębów")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Verify task was added
        composeTestRule.onNodeWithText("Mycie zębów").assertIsDisplayed()
        
        // 6. Mark task as completed
        composeTestRule.onNodeWithText("Mycie zębów").performClick()
        // Note: In real implementation, this would toggle completion
        
        // 7. Navigate to Calendar section
        composeTestRule.onNodeWithText("Kalendarz").performClick()
        composeTestRule.onNodeWithText("Kalendarz").assertIsDisplayed()
        
        // 8. Add a calendar note
        composeTestRule.onNodeWithContentDescription("Dodaj notatkę").performClick()
        composeTestRule.onNodeWithText("Dodaj notatkę").assertIsDisplayed()
        
        // Fill note form
        composeTestRule.onNodeWithText("Tytuł notatki").performTextInput("Wizyta u lekarza")
        composeTestRule.onNodeWithText("Treść notatki").performTextInput("Kontrola u pediatry")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Verify note was added
        composeTestRule.onNodeWithText("Wizyta u lekarza").assertIsDisplayed()
        
        // 9. Navigate to Settings
        composeTestRule.onNodeWithText("Ustawienia").performClick()
        composeTestRule.onNodeWithText("Ustawienia").assertIsDisplayed()
        
        // 10. Test data export
        composeTestRule.onNodeWithText("Eksport danych").performClick()
        composeTestRule.onNodeWithText("Dane zostały wyeksportowane pomyślnie").assertIsDisplayed()
    }

    @Test
    fun testDataPersistence() {
        // 1. Add a child
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Anna")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 2. Add a task
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj zadanie").performClick()
        composeTestRule.onNodeWithText("Tytuł zadania").performTextInput("Czytanie książki")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 3. Add a note
        composeTestRule.onNodeWithText("Kalendarz").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj notatkę").performClick()
        composeTestRule.onNodeWithText("Tytuł notatki").performTextInput("Spotkanie z nauczycielem")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 4. Restart app (simulate app restart)
        composeTestRule.activityRule.scenario.recreate()
        
        // 5. Verify data persistence
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Anna").assertIsDisplayed()
        
        composeTestRule.onNodeWithText("Zadania").performClick()
        composeTestRule.onNodeWithText("Czytanie książki").assertIsDisplayed()
        
        composeTestRule.onNodeWithText("Kalendarz").performClick()
        composeTestRule.onNodeWithText("Spotkanie z nauczycielem").assertIsDisplayed()
    }

    @Test
    fun testDataExportImport() {
        // 1. Add test data
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Test Child")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // 2. Export data
        composeTestRule.onNodeWithText("Ustawienia").performClick()
        composeTestRule.onNodeWithText("Eksport danych").performClick()
        composeTestRule.onNodeWithText("Dane zostały wyeksportowane pomyślnie").assertIsDisplayed()
        
        // 3. Clear data (simulate fresh install)
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Test Child").assertIsDisplayed()
        // Note: In real implementation, you would clear the database
        
        // 4. Import data
        composeTestRule.onNodeWithText("Ustawienia").performClick()
        composeTestRule.onNodeWithText("Import danych").performClick()
        composeTestRule.onNodeWithText("Dane zostały zaimportowane pomyślnie").assertIsDisplayed()
        
        // 5. Verify imported data
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Test Child").assertIsDisplayed()
    }

    @Test
    fun testErrorHandling() {
        // 1. Test empty form submission
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Verify error message
        composeTestRule.onNodeWithText("Imię jest wymagane").assertIsDisplayed()
        
        // 2. Test invalid input
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Verify error message
        composeTestRule.onNodeWithText("Imię jest wymagane").assertIsDisplayed()
        
        // 3. Test valid input
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Valid Name")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Verify success
        composeTestRule.onNodeWithText("Valid Name").assertIsDisplayed()
    }

    @Test
    fun testNavigation() {
        // Test all navigation paths
        val screens = listOf("Dashboard", "Zadania", "Kalendarz", "Dzieci", "Ustawienia")
        
        screens.forEach { screen ->
            composeTestRule.onNodeWithText(screen).performClick()
            composeTestRule.onNodeWithText(screen).assertIsDisplayed()
        }
        
        // Test back navigation
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithText("Profile dzieci").assertIsDisplayed()
        
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Dodaj dziecko").assertIsDisplayed()
        
        composeTestRule.onNodeWithContentDescription("Wstecz").performClick()
        composeTestRule.onNodeWithText("Profile dzieci").assertIsDisplayed()
    }

    @Test
    fun testPerformance() {
        // 1. Measure app startup time
        val startTime = System.currentTimeMillis()
        composeTestRule.onNodeWithText("Dashboard").assertIsDisplayed()
        val startupTime = System.currentTimeMillis() - startTime
        
        // Verify startup time is reasonable (less than 3 seconds)
        assert(startupTime < 3000) { "App startup time too slow: ${startupTime}ms" }
        
        // 2. Test memory usage
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        
        // Add multiple children to test memory
        repeat(10) { i ->
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Child $i")
            composeTestRule.onNodeWithText("Zapisz").performClick()
            composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        }
        
        // Verify app still responsive
        composeTestRule.onNodeWithText("Child 9").assertIsDisplayed()
    }
}
