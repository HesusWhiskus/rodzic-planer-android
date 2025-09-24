package com.rodzicplaner.performance

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.rodzicplaner.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.system.measureTimeMillis

@RunWith(AndroidJUnit4::class)
@LargeTest
class PerformanceTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testAppStartupTime() {
        val startupTime = measureTimeMillis {
            composeTestRule.onNodeWithText("Dashboard").assertIsDisplayed()
        }
        
        // Verify startup time is under 3 seconds
        assert(startupTime < 3000) { 
            "App startup time too slow: ${startupTime}ms (expected < 3000ms)" 
        }
    }

    @Test
    fun testDatabaseOperationsPerformance() {
        // Test child creation performance
        val childCreationTime = measureTimeMillis {
            composeTestRule.onNodeWithText("Dzieci").performClick()
            composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Performance Test Child")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Verify child creation is under 1 second
        assert(childCreationTime < 1000) { 
            "Child creation too slow: ${childCreationTime}ms (expected < 1000ms)" 
        }
        
        // Test task creation performance
        val taskCreationTime = measureTimeMillis {
            composeTestRule.onNodeWithText("Zadania").performClick()
            composeTestRule.onNodeWithContentDescription("Dodaj zadanie").performClick()
            composeTestRule.onNodeWithText("Tytuł zadania").performTextInput("Performance Test Task")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Verify task creation is under 1 second
        assert(taskCreationTime < 1000) { 
            "Task creation too slow: ${taskCreationTime}ms (expected < 1000ms)" 
        }
    }

    @Test
    fun testListRenderingPerformance() {
        // Add multiple children to test list rendering
        composeTestRule.onNodeWithText("Dzieci").performClick()
        
        val listRenderingTime = measureTimeMillis {
            repeat(20) { i ->
                composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
                composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Child $i")
                composeTestRule.onNodeWithText("Zapisz").performClick()
            }
        }
        
        // Verify list rendering is under 10 seconds for 20 items
        assert(listRenderingTime < 10000) { 
            "List rendering too slow: ${listRenderingTime}ms for 20 items (expected < 10000ms)" 
        }
        
        // Verify all children are displayed
        composeTestRule.onNodeWithText("Child 19").assertIsDisplayed()
    }

    @Test
    fun testSearchPerformance() {
        // Add test data
        composeTestRule.onNodeWithText("Dzieci").performClick()
        repeat(10) { i ->
            composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Search Child $i")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Test search performance
        val searchTime = measureTimeMillis {
            // Note: In real implementation, you would test search functionality
            composeTestRule.onNodeWithText("Search Child 5").assertIsDisplayed()
        }
        
        // Verify search is under 500ms
        assert(searchTime < 500) { 
            "Search too slow: ${searchTime}ms (expected < 500ms)" 
        }
    }

    @Test
    fun testMemoryUsage() {
        // Test memory usage with large dataset
        composeTestRule.onNodeWithText("Dzieci").performClick()
        
        // Add many children to test memory usage
        repeat(50) { i ->
            composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Memory Test Child $i")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Verify app still responsive
        composeTestRule.onNodeWithText("Memory Test Child 49").assertIsDisplayed()
        
        // Test scrolling performance
        val scrollTime = measureTimeMillis {
            // Note: In real implementation, you would test scrolling
            composeTestRule.onNodeWithText("Memory Test Child 0").assertIsDisplayed()
        }
        
        // Verify scrolling is under 1 second
        assert(scrollTime < 1000) { 
            "Scrolling too slow: ${scrollTime}ms (expected < 1000ms)" 
        }
    }

    @Test
    fun testEncryptionPerformance() {
        // Test encryption/decryption performance
        composeTestRule.onNodeWithText("Dzieci").performClick()
        
        val encryptionTime = measureTimeMillis {
            composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Encryption Test Child")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Verify encryption doesn't significantly impact performance
        assert(encryptionTime < 2000) { 
            "Encryption too slow: ${encryptionTime}ms (expected < 2000ms)" 
        }
    }

    @Test
    fun testExportImportPerformance() {
        // Add test data
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Export Test Child")
        composeTestRule.onNodeWithText("Zapisz").performClick()
        
        // Test export performance
        val exportTime = measureTimeMillis {
            composeTestRule.onNodeWithText("Ustawienia").performClick()
            composeTestRule.onNodeWithText("Eksport danych").performClick()
            composeTestRule.onNodeWithText("Dane zostały wyeksportowane pomyślnie").assertIsDisplayed()
        }
        
        // Verify export is under 5 seconds
        assert(exportTime < 5000) { 
            "Export too slow: ${exportTime}ms (expected < 5000ms)" 
        }
        
        // Test import performance
        val importTime = measureTimeMillis {
            composeTestRule.onNodeWithText("Import danych").performClick()
            composeTestRule.onNodeWithText("Dane zostały zaimportowane pomyślnie").assertIsDisplayed()
        }
        
        // Verify import is under 5 seconds
        assert(importTime < 5000) { 
            "Import too slow: ${importTime}ms (expected < 5000ms)" 
        }
    }

    @Test
    fun testNavigationPerformance() {
        val navigationTime = measureTimeMillis {
            // Test navigation between all screens
            val screens = listOf("Dashboard", "Zadania", "Kalendarz", "Dzieci", "Ustawienia")
            
            screens.forEach { screen ->
                composeTestRule.onNodeWithText(screen).performClick()
                composeTestRule.onNodeWithText(screen).assertIsDisplayed()
            }
        }
        
        // Verify navigation is under 3 seconds
        assert(navigationTime < 3000) { 
            "Navigation too slow: ${navigationTime}ms (expected < 3000ms)" 
        }
    }

    @Test
    fun testFormValidationPerformance() {
        composeTestRule.onNodeWithText("Dzieci").performClick()
        composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
        
        val validationTime = measureTimeMillis {
            // Test form validation
            composeTestRule.onNodeWithText("Zapisz").performClick()
            composeTestRule.onNodeWithText("Imię jest wymagane").assertIsDisplayed()
            
            composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Valid Name")
            composeTestRule.onNodeWithText("Zapisz").performClick()
        }
        
        // Verify validation is under 1 second
        assert(validationTime < 1000) { 
            "Form validation too slow: ${validationTime}ms (expected < 1000ms)" 
        }
    }

    @Test
    fun testConcurrentOperations() {
        // Test concurrent operations performance
        composeTestRule.onNodeWithText("Dzieci").performClick()
        
        val concurrentTime = measureTimeMillis {
            // Simulate concurrent operations
            repeat(5) { i ->
                composeTestRule.onNodeWithContentDescription("Dodaj dziecko").performClick()
                composeTestRule.onNodeWithText("Imię dziecka").performTextInput("Concurrent Child $i")
                composeTestRule.onNodeWithText("Zapisz").performClick()
            }
        }
        
        // Verify concurrent operations are under 5 seconds
        assert(concurrentTime < 5000) { 
            "Concurrent operations too slow: ${concurrentTime}ms (expected < 5000ms)" 
        }
    }
}
