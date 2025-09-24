# Przewodnik współpracy

Dziękujemy za zainteresowanie współpracą nad projektem Rodzic Planer! Ten dokument zawiera wytyczne i informacje potrzebne do efektywnej współpracy.

## 🚀 Jak zacząć

### 1. Sforkuj repozytorium
```bash
git clone https://github.com/your-username/rodzic-planer.git
cd rodzic-planer
```

### 2. Skonfiguruj środowisko
```bash
# Zainstaluj zależności
./gradlew build

# Uruchom testy
./gradlew test
```

### 3. Utwórz branch
```bash
git checkout -b feature/your-feature-name
```

## 📋 Proces współpracy

### 1. Przed rozpoczęciem pracy
- [ ] Sprawdź istniejące Issues i Pull Requesty
- [ ] Upewnij się, że masz najnowszą wersję kodu
- [ ] Przeczytaj dokumentację projektu
- [ ] Zapoznaj się z kodem i architekturą

### 2. Podczas pracy
- [ ] Pisz czytelny i zrozumiały kod
- [ ] Dodawaj komentarze do złożonych fragmentów
- [ ] Pisz testy dla nowych funkcji
- [ ] Upewnij się, że kod przechodzi wszystkie testy
- [ ] Sprawdź, czy kod jest zgodny z wytycznymi

### 3. Przed wysłaniem PR
- [ ] Uruchom wszystkie testy
- [ ] Sprawdź kod pod kątem błędów
- [ ] Zaktualizuj dokumentację (jeśli potrzeba)
- [ ] Napisz opis zmian w PR

## 🎯 Wytyczne kodowania

### Kotlin
```kotlin
// ✅ Dobry kod
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val auditLogDao: AuditLogDao
) {
    suspend fun getUserById(id: String): User? {
        return try {
            userDao.getUserById(id)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error getting user", e)
            null
        }
    }
}

// ❌ Zły kod
class UserRepository(userDao: UserDao, auditLogDao: AuditLogDao) {
    fun getUserById(id: String): User? {
        return userDao.getUserById(id)
    }
}
```

### Jetpack Compose
```kotlin
// ✅ Dobry kod
@Composable
fun UserCard(
    user: User,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onEdit
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = user.name,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// ❌ Zły kod
@Composable
fun UserCard(user: User) {
    Card {
        Text(user.name)
        Text(user.email)
    }
}
```

### Testy
```kotlin
// ✅ Dobry test
@Test
fun `getUserById returns user when exists`() = runTest {
    // Given
    val userId = "1"
    val user = createTestUser(userId)
    whenever(userDao.getUserById(userId)).thenReturn(user)

    // When
    val result = userRepository.getUserById(userId)

    // Then
    assertThat(result).isEqualTo(user)
    verify(userDao).getUserById(userId)
}

// ❌ Zły test
@Test
fun testGetUser() {
    val result = userRepository.getUserById("1")
    assert(result != null)
}
```

## 🔒 Bezpieczeństwo

### Zasady bezpieczeństwa
1. **Nigdy nie commituj kluczy szyfrowania**
2. **Używaj zmiennych środowiskowych dla wrażliwych danych**
3. **Szyfruj wszystkie dane dzieci**
4. **Loguj wszystkie operacje na danych**
5. **Używaj bezpiecznych algorytmów szyfrowania**

### Przykład bezpiecznego kodu
```kotlin
// ✅ Bezpieczny kod
class EncryptionRepository @Inject constructor(
    private val context: Context
) {
    private val keyAlias = "app_encryption_key"
    
    fun encryptData(data: String): String {
        val key = getOrCreateKey()
        return encrypt(data, key)
    }
    
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)
        
        if (!keyStore.containsAlias(keyAlias)) {
            generateKey(keyAlias)
        }
        
        return keyStore.getKey(keyAlias, null) as SecretKey
    }
}

// ❌ Niebezpieczny kod
class EncryptionRepository {
    private val key = "hardcoded_key" // NIE RÓB TEGO!
    
    fun encryptData(data: String): String {
        return encrypt(data, key) // NIEBEZPIECZNE!
    }
}
```

## 📝 Dokumentacja

### Komentarze w kodzie
```kotlin
/**
 * Repository for managing child data with encryption and audit logging.
 * 
 * @param childDao Data access object for child operations
 * @param auditLogDao Data access object for audit logging
 * @param encryptionRepository Repository for encryption operations
 */
class ChildRepository @Inject constructor(
    private val childDao: ChildDao,
    private val auditLogDao: AuditLogDao,
    private val encryptionRepository: EncryptionRepository
) {
    /**
     * Retrieves all active children with decryption.
     * 
     * @return Flow of decrypted child entities
     */
    fun getAllActiveChildren(): Flow<List<Child>> {
        return childDao.getAllActiveChildren()
            .map { children ->
                children.map { child ->
                    decryptChild(child)
                }
            }
    }
}
```

### README dla nowych funkcji
```markdown
## Nowa funkcja: [Nazwa]

### Opis
Krótki opis funkcji i jej celu.

### Użycie
```kotlin
// Przykład użycia
val result = repository.newFunction()
```

### Testy
```kotlin
// Przykład testu
@Test
fun `newFunction returns expected result`() {
    // Test implementation
}
```

### Bezpieczeństwo
Opis aspektów bezpieczeństwa funkcji.
```

## 🧪 Testowanie

### Rodzaje testów
1. **Testy jednostkowe** - testują pojedyncze funkcje
2. **Testy integracyjne** - testują współpracę komponentów
3. **Testy UI** - testują interfejs użytkownika
4. **Testy bezpieczeństwa** - testują szyfrowanie i audyt

### Uruchomienie testów
```bash
# Wszystkie testy
./gradlew test

# Testy jednostkowe
./gradlew testDebugUnitTest

# Testy integracyjne
./gradlew connectedAndroidTest

# Testy bezpieczeństwa
./gradlew testSecurity
```

### Pokrycie testów
```bash
# Generuj raport pokrycia
./gradlew jacocoTestReport

# Otwórz raport
open app/build/reports/jacoco/jacocoTestReport/html/index.html
```

## 📊 Performance

### Monitoring wydajności
```kotlin
// Używaj PerformanceMonitor do mierzenia operacji
val executionTime = performanceMonitor.measureOperation("database_query") {
    database.query()
}

// Loguj wolne operacje
if (executionTime > 1000) {
    Log.w("Performance", "Slow operation: ${executionTime}ms")
}
```

### Optymalizacja pamięci
```kotlin
// Używaj MemoryManager do monitorowania pamięci
val memoryInfo = memoryManager.getMemoryInfo()
if (memoryInfo.lowMemory) {
    // Wykonaj optymalizację pamięci
    cacheManager.clearExpired()
}
```

## 🐛 Zgłaszanie błędów

### Przed zgłoszeniem
1. Sprawdź, czy błąd nie został już zgłoszony
2. Upewnij się, że używasz najnowszej wersji
3. Spróbuj odtworzyć błąd na innym urządzeniu

### Szablon zgłoszenia
```markdown
## Opis błędu
Krótki opis problemu.

## Kroki do odtworzenia
1. Przejdź do...
2. Kliknij...
3. Zobacz błąd...

## Oczekiwane zachowanie
Co powinno się stać.

## Rzeczywiste zachowanie
Co się dzieje.

## Logi
```
Logcat output:
```
[Paste logs here]
```

## Środowisko
- Android version: [e.g. 13]
- App version: [e.g. 1.0.0]
- Device: [e.g. Pixel 6]
```

## 💡 Proponowanie funkcji

### Przed propozycją
1. Sprawdź, czy funkcja nie została już zaproponowana
2. Upewnij się, że funkcja pasuje do celów projektu
3. Rozważ wpływ na bezpieczeństwo i prywatność

### Szablon propozycji
```markdown
## Opis funkcji
Krótki opis proponowanej funkcji.

## Problem, który rozwiązuje
Jaki problem rozwiązuje ta funkcja.

## Proponowane rozwiązanie
Jak chcesz to zaimplementować.

## Alternatywy
Jakie inne rozwiązania rozważyłeś.

## Dodatkowe informacje
Dodatkowe informacje, które mogą być pomocne.
```

## 📋 Checklist przed PR

### Kod
- [ ] Kod jest czytelny i zrozumiały
- [ ] Dodano komentarze do złożonych fragmentów
- [ ] Kod jest zgodny z wytycznymi projektu
- [ ] Usunięto nieużywany kod
- [ ] Zmienne i funkcje mają opisowe nazwy

### Testy
- [ ] Dodano testy dla nowych funkcji
- [ ] Wszystkie testy przechodzą
- [ ] Pokrycie testów jest odpowiednie
- [ ] Testy są czytelne i zrozumiałe

### Bezpieczeństwo
- [ ] Sprawdzono aspekty bezpieczeństwa
- [ ] Nie ma hardcoded kluczy lub haseł
- [ ] Dane są odpowiednio szyfrowane
- [ ] Dodano logowanie audytowe

### Dokumentacja
- [ ] Zaktualizowano README (jeśli potrzeba)
- [ ] Dodano komentarze do kodu
- [ ] Zaktualizowano changelog
- [ ] Dodano przykłady użycia

### Performance
- [ ] Sprawdzono wydajność kodu
- [ ] Nie ma memory leaks
- [ ] Operacje są optymalne
- [ ] Dodano monitoring (jeśli potrzeba)

## 🎉 Uznanie

Wszyscy współpracownicy są wymienieni w:
- [CONTRIBUTORS.md](CONTRIBUTORS.md)
- [README.md](README.md)
- Release notes

## 📞 Kontakt

Jeśli masz pytania lub potrzebujesz pomocy:
- **Email**: dev@rodzicplaner.pl
- **GitHub Issues**: [Issues](https://github.com/username/rodzic-planer/issues)
- **Discord**: [Discord Server](https://discord.gg/rodzic-planer)

---

**Dziękujemy za współpracę! 🚀**
