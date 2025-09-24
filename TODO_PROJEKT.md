# TODO - Aplikacja Rodzic Planer

## Zasady Pracy
- **Rozmiar segmentu:** Pojedynczy segment = 1-2 godziny pracy
- **Podejście:** Praca segmentami z zachowaniem kontekstu
- **Testowanie:** Każdy segment testowany przed przejściem do następnego

---

## FAZA 1: WERSJA TESTOWA (LOKALNA) - ZAKOŃCZONA ✅

### Segment 1: Konfiguracja Projektu Android + Bezpieczeństwo ✅
- [x] Utworzenie nowego projektu Android Studio
- [x] Konfiguracja Kotlin + Jetpack Compose
- [x] Dodanie zależności bezpieczeństwa:
  - [x] SQLCipher (szyfrowanie bazy danych)
  - [x] Tink (kryptografia Google)
  - [x] Biometric (uwierzytelnianie biometryczne)
  - [x] Room, WorkManager, DataStore
- [x] Konfiguracja Material Design 3
- [x] Podstawowa struktura modułów (data, domain, presentation)
- [x] Konfiguracja ProGuard/R8 dla obfuskacji kodu

### Segment 2: Baza Danych - Modele i Szyfrowanie ✅
- [x] Utworzenie encji Room:
  - [x] Child (profil dziecka) - z szyfrowaniem
  - [x] TaskList (lista zadań) - z szyfrowaniem
  - [x] Task (pojedyncze zadanie) - z szyfrowaniem
  - [x] Alarm (ustawienia alarmów) - z szyfrowaniem
  - [x] CalendarNote (notatki w kalendarzu) - z szyfrowaniem
  - [x] Completion (historia wykonanych zadań) - z szyfrowaniem
  - [x] SyncLog (logi synchronizacji)
  - [x] EncryptionKey (klucze szyfrowania)
  - [x] AuditLog (logi audytu operacji)
- [x] Konfiguracja Room Database z SQLCipher
- [x] Utworzenie DAO interfejsów z szyfrowaniem
- [x] Implementacja Android Keystore dla kluczy

### Segment 3: Baza Danych - Repository i Bezpieczeństwo ✅
- [x] Implementacja Repository Pattern z szyfrowaniem
- [x] ChildRepository - zarządzanie profilami dzieci (szyfrowane)
- [x] TaskRepository - zarządzanie zadaniami (szyfrowane)
- [x] CalendarRepository - zarządzanie notatkami (szyfrowane)
- [x] SyncRepository - zarządzanie synchronizacją
- [x] EncryptionRepository - zarządzanie kluczami szyfrowania
- [x] AuditRepository - logowanie operacji na danych dziecka

### Segment 4: System Eksportu/Importu (JSON) - Bezpieczny
- [ ] Utworzenie modeli JSON dla eksportu (szyfrowane)
- [ ] JsonExporter - eksport list zadań do JSON z szyfrowaniem
- [ ] JsonImporter - import list zadań z JSON z weryfikacją
- [ ] Walidacja danych podczas importu (integralność HMAC)
- [ ] Obsługa błędów importu/eksportu
- [ ] Audit log dla operacji eksportu/importu
- [ ] Weryfikacja tożsamości przed importem

### Segment 5: Podstawowy UI - Nawigacja
- [ ] Konfiguracja Navigation Component
- [ ] Utworzenie głównych ekranów (pustych):
  - [ ] DashboardScreen
  - [ ] TaskListScreen
  - [ ] CalendarScreen
  - [ ] ChildProfileScreen
  - [ ] SettingsScreen
- [ ] Bottom Navigation Bar
- [ ] Podstawowa nawigacja między ekranami

### Segment 6: UI - Dashboard
- [ ] Layout Dashboard z Material Design 3
- [ ] Wyświetlanie dzisiejszych zadań
- [ ] Liczniki wykonanych/pozostałych zadań
- [ ] Szybki dostęp do najważniejszych funkcji
- [ ] Integracja z ViewModel

### Segment 7: UI - Zarządzanie Profilami Dzieci
- [ ] Ekran dodawania/edycji profilu dziecka
- [ ] Formularz z walidacją (imię, wiek, data urodzenia)
- [ ] Wybór zdjęcia profilowego
- [ ] Lista profili dzieci
- [ ] Przełączanie między profilami

### Segment 8: UI - Listy Zadań (Podstawowe)
- [ ] Ekran listy zadań
- [ ] Dodawanie nowych zadań
- [ ] Edycja istniejących zadań
- [ ] Oznaczanie zadań jako wykonane
- [ ] Usuwanie zadań
- [ ] Podstawowe kategorie zadań

### Segment 9: UI - System Alarmów
- [ ] Interfejs ustawiania alarmów
- [ ] Wybór typu alarmu (konkretna godzina/przedział/bez czasu)
- [ ] Konfiguracja powtarzalności
- [ ] Wybór dźwięku alarmu
- [ ] Integracja z WorkManager

### Segment 10: UI - Kalendarz z Notatkami
- [ ] Widok kalendarza miesięcznego
- [ ] Wyświetlanie zadań na kalendarzu
- [ ] Dodawanie notatek do dat
- [ ] Edycja notatek
- [ ] Wyszukiwanie w notatkach

### Segment 11: WorkManager - Alarmy
- [ ] Konfiguracja WorkManager
- [ ] Worker dla alarmów zadań
- [ ] System powiadomień push
- [ ] Obsługa różnych typów alarmów
- [ ] Anulowanie/odkładanie alarmów

### Segment 12: Synchronizacja Lokalna
- [ ] System wykrywania zmian w danych
- [ ] Generowanie plików eksportu JSON
- [ ] Import i walidacja plików JSON
- [ ] Rozwiązywanie konfliktów synchronizacji
- [ ] Historia zmian (kto, kiedy, co)

### Segment 13: UI - Eksport/Import
- [ ] Ekran ustawień synchronizacji
- [ ] Przycisk eksportu danych
- [ ] Przycisk importu danych
- [ ] Wybór pliku JSON
- [ ] Podgląd danych przed importem
- [ ] Potwierdzenie operacji

### Segment 14: UI - Ustawienia
- [ ] Ekran ustawień aplikacji
- [ ] Konfiguracja powiadomień
- [ ] Ustawienia alarmów
- [ ] Zarządzanie danymi (eksport/import)
- [ ] Informacje o aplikacji

### Segment 15: Testy i Debugowanie + Bezpieczeństwo
- [ ] Testy jednostkowe dla Repository
- [ ] Testy integracyjne dla eksportu/importu
- [ ] Testy UI z Espresso
- [ ] Debugowanie alarmów
- [ ] Testy synchronizacji między urządzeniami
- [ ] Testy bezpieczeństwa:
  - [ ] Testy szyfrowania/deszyfrowania
  - [ ] Testy integralności danych (HMAC)
  - [ ] Testy uwierzytelniania biometrycznego
  - [ ] Testy audit logów
  - [ ] Testy bezpiecznego usuwania danych

### Segment 16: Optymalizacja i Finalizacja
- [ ] Optymalizacja wydajności
- [ ] Obsługa błędów i wyjątków
- [ ] Logowanie dla debugowania
- [ ] Finalne testy funkcjonalności
- [ ] Przygotowanie do testów z użytkownikami

---

## FAZA 2: WERSJA PUBLICZNA (PRZYGOTOWANIE)

### Segment 17: Firebase Integration
- [ ] Konfiguracja Firebase
- [ ] Firebase Authentication
- [ ] Cloud Firestore
- [ ] Synchronizacja w chmurze
- [ ] Backup i restore

### Segment 18: Model Monetyzacji
- [ ] Integracja Google Play Billing
- [ ] System reklam (AdMob)
- [ ] Różnicowanie funkcji (darmowa/płatna)
- [ ] Ekran zakupu premium
- [ ] Zarządzanie subskrypcjami

### Segment 19: Zaawansowane Funkcje
- [ ] Statystyki i analizy
- [ ] Eksport do PDF/CSV
- [ ] Udostępnianie list przez linki
- [ ] Szablony zadań
- [ ] System powiadomień push

---

## FAZA 3: WERSJA ZAAWANSOWANA

### Segment 20: Baza Wiedzy
- [ ] System treści dla rodziców
- [ ] Filtrowanie według wieku dziecka
- [ ] Offline dostęp do treści
- [ ] System ocen i komentarzy

### Segment 21: Funkcje Społecznościowe
- [ ] Udostępnianie list w społeczności
- [ ] System ocen i recenzji
- [ ] Forum dla rodziców
- [ ] Integracje z mediami społecznościowymi

---

## NOTATKI TECHNICZNE

### Struktura Katalogów:
```
app/
├── src/main/java/com/rodzicplaner/
│   ├── data/
│   │   ├── database/
│   │   ├── repository/
│   │   └── models/
│   ├── domain/
│   │   ├── usecases/
│   │   └── models/
│   ├── presentation/
│   │   ├── screens/
│   │   ├── components/
│   │   └── viewmodels/
│   ├── di/
│   └── utils/
```

### Kluczowe Zależności:
- `androidx.compose.ui:ui`
- `androidx.room:room-runtime`
- `androidx.work:work-runtime`
- `androidx.datastore:datastore-preferences`
- `com.google.firebase:firebase-firestore`
- `com.google.android.gms:play-services-ads`

### Zależności Bezpieczeństwa:
- `net.sqlcipher:sqlcipher-android` (szyfrowanie bazy danych)
- `com.google.crypto.tink:tink-android` (kryptografia)
- `androidx.biometric:biometric` (uwierzytelnianie biometryczne)
- `androidx.security:security-crypto` (Android Keystore)
- `com.squareup.okhttp3:okhttp` (certificate pinning)

### Zasady Kodowania:
- MVVM + Repository Pattern
- Dependency Injection z Hilt
- Coroutines + Flow dla asynchroniczności
- Material Design 3 guidelines
- Accessibility support

### Zasady Bezpieczeństwa:
- **Szyfrowanie end-to-end** dla wszystkich danych dziecka
- **Privacy by default** - najwyższe ustawienia prywatności
- **Minimalizacja danych** - zbieranie tylko niezbędnych informacji
- **Audit logging** - logowanie wszystkich operacji na danych
- **Bezpieczne usuwanie** - wymazywanie danych z pamięci
- **Code obfuscation** - zabezpieczenie przed reverse engineering

---

**Status:** Przygotowany do implementacji  
**Następny krok:** Segment 1 - Konfiguracja Projektu Android
