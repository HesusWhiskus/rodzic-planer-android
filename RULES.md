# Zasady Pracy - Aplikacja Rodzic Planer

## 🎯 **Główne Zasady Projektu**

### **Zasada Interakcji (OBOWIĄZKOWA)**
- **Jeśli coś nie działa/nie otrzymuję odpowiedzi/potrzebuję input - PRZERYWAM działanie**
- **Natychmiast wskazuję co jest nie tak/czego potrzebuję**
- **Czekam na Twoją reakcję przed kontynuowaniem**
- **Nie czekam w nieskończoność na timeout - maksymalnie 30 sekund**
- **Ta zasada ma priorytet nad wszystkimi innymi zasadami**

### **Zasada Postępu (OBOWIĄZKOWA)**
- **Przy wykonywaniu akcji ZAWSZE pokazuję stopień procentowego zaawansowania**
- **Informuję o każdym kroku procesu (np. "Krok 1/5: Inicjalizacja...")**
- **Jeśli nie ma widocznego postępu przez 10 sekund - informuję o statusie**
- **Ta zasada ma priorytet nad wszystkimi innymi zasadami**

### **Rozmiar Segmentu**
- **Pojedynczy segment = 1-2 godziny pracy**
- **Maksymalnie 3-4 zadania na segment**
- **Każdy segment musi być kompletny i testowalny**
- **Przed przejściem do następnego segmentu - testowanie i weryfikacja**

### **Podejście do Pracy**
- **Praca segmentami z zachowaniem kontekstu**
- **Jeden segment na raz - nie przechodzenie do następnego bez ukończenia obecnego**
- **Każdy segment kończy się testem funkcjonalności**
- **Dokumentowanie zmian w każdym segmencie**

## 🔒 **Zasady Bezpieczeństwa (Priorytet)**

### **Ochrona Danych Dzieci**
- **Szyfrowanie end-to-end** dla wszystkich danych dziecka (AES-256)
- **Privacy by default** - najwyższe ustawienia prywatności domyślnie
- **Minimalizacja danych** - zbieranie tylko niezbędnych informacji
- **Lokalne przechowywanie** - dane wrażliwe NIGDY nie opuszczają urządzenia bez szyfrowania
- **Audit logging** - logowanie wszystkich operacji na danych dziecka

### **Bezpieczeństwo Techniczne**
- **SQLCipher** - szyfrowanie bazy danych lokalnej
- **Android Keystore** - bezpieczne przechowywanie kluczy
- **TLS 1.3** - szyfrowanie w transporcie
- **HMAC** - weryfikacja integralności danych
- **Code obfuscation** - zabezpieczenie przed reverse engineering

## 🏗️ **Zasady Architektury**

### **Wzorce Projektowe**
- **MVVM (Model-View-ViewModel)** - główny wzorzec architektoniczny
- **Repository Pattern** - abstrakcja dostępu do danych
- **Dependency Injection** - Hilt/Dagger
- **Single Responsibility Principle** - każda klasa ma jedną odpowiedzialność

### **Struktura Kodu**
- **Modułowa architektura** - data, domain, presentation
- **Separation of Concerns** - oddzielenie logiki biznesowej od UI
- **Clean Code** - czytelny, zrozumiały kod
- **SOLID principles** - przestrzeganie zasad SOLID

## 📱 **Zasady UI/UX**

### **Design System**
- **Material Design 3** - zgodność z wytycznymi Google
- **Accessibility** - wsparcie dla użytkowników z niepełnosprawnościami
- **Responsywność** - działanie na różnych rozmiarach ekranów
- **Intuicyjność** - łatwość obsługi dla zmęczonych rodziców

### **Nawigacja**
- **Bottom Navigation** - główna nawigacja aplikacji
- **Navigation Component** - zarządzanie nawigacją
- **Back Stack** - prawidłowe zarządzanie stosem nawigacji
- **Deep Linking** - obsługa linków zewnętrznych

## 🧪 **Zasady Testowania**

### **Poziomy Testów**
- **Testy jednostkowe** - dla Repository i ViewModel
- **Testy integracyjne** - dla eksportu/importu i synchronizacji
- **Testy UI** - z Espresso dla interfejsu użytkownika
- **Testy bezpieczeństwa** - szyfrowanie, uwierzytelnianie, audit

### **Testowanie Bezpieczeństwa**
- **Testy szyfrowania/deszyfrowania** - weryfikacja poprawności
- **Testy integralności danych** - HMAC verification
- **Testy uwierzytelniania** - biometryczne i dwuskładnikowe
- **Testy audit logów** - poprawność logowania operacji
- **Testy bezpiecznego usuwania** - wymazywanie danych z pamięci

## 📊 **Zasady Zarządzania Danymi**

### **Baza Danych**
- **Room + SQLCipher** - lokalna baza z szyfrowaniem
- **Firebase Firestore** - synchronizacja w chmurze (Faza 2)
- **DataStore** - przechowywanie preferencji (szyfrowane)
- **Migration** - bezpieczne migracje schematu bazy

### **Synchronizacja**
- **JSON Export/Import** - dla Fazy 1 (testy lokalne)
- **Firebase Sync** - dla Fazy 2 (wersja publiczna)
- **Conflict Resolution** - rozwiązywanie konfliktów synchronizacji
- **Offline First** - aplikacja działa bez połączenia internetowego

## 🔄 **Zasady Rozwoju**

### **Fazy Projektu**
- **Faza 1:** Wersja testowa lokalna (dla dwojga rodziców)
- **Faza 2:** Wersja publiczna z monetyzacją
- **Faza 3:** Zaawansowane funkcje społecznościowe

### **Wersjonowanie**
- **Semantic Versioning** - MAJOR.MINOR.PATCH
- **Changelog** - dokumentowanie zmian w każdej wersji
- **Backward Compatibility** - zachowanie kompatybilności wstecznej
- **Migration Path** - ścieżka migracji między wersjami

## 📝 **Zasady Dokumentacji**

### **Kod**
- **KotlinDoc** - dokumentacja wszystkich publicznych funkcji
- **README** - instrukcje instalacji i uruchomienia
- **Architecture Decision Records** - dokumentowanie decyzji architektonicznych
- **API Documentation** - dokumentacja interfejsów

### **Bezpieczeństwo**
- **Security Guidelines** - wytyczne bezpieczeństwa dla deweloperów
- **Privacy Policy** - polityka prywatności dla użytkowników
- **Data Protection** - procedury ochrony danych
- **Incident Response** - procedury reagowania na incydenty

## 🚨 **Zasady Obsługi Błędów**

### **Error Handling**
- **Graceful Degradation** - aplikacja działa nawet przy błędach
- **User-Friendly Messages** - zrozumiałe komunikaty dla użytkowników
- **Logging** - szczegółowe logowanie błędów dla debugowania
- **Crash Reporting** - raportowanie awarii (Firebase Crashlytics)

### **Recovery**
- **Automatic Retry** - automatyczne ponawianie operacji
- **Fallback Mechanisms** - mechanizmy awaryjne
- **Data Backup** - regularne kopie zapasowe danych
- **Recovery Procedures** - procedury odzyskiwania danych

## 🔧 **Zasady Narzędzi**

### **Development Tools**
- **Android Studio** - główne IDE
- **Git** - kontrola wersji
- **Gradle** - zarządzanie zależnościami
- **ProGuard/R8** - obfuskacja kodu

### **Quality Assurance**
- **Lint** - analiza statyczna kodu
- **Detekt** - analiza jakości kodu Kotlin
- **Unit Tests** - testy jednostkowe
- **Integration Tests** - testy integracyjne

## 📋 **Zasady Code Review**

### **Przed Commitem**
- [ ] Kod kompiluje się bez błędów
- [ ] Testy jednostkowe przechodzą
- [ ] Lint nie zgłasza ostrzeżeń
- [ ] Dokumentacja zaktualizowana
- [ ] Bezpieczeństwo zweryfikowane

### **Kryteria Akceptacji**
- [ ] Funkcjonalność działa zgodnie z wymaganiami
- [ ] Kod jest czytelny i zrozumiały
- [ ] Testy pokrywają nową funkcjonalność
- [ ] Bezpieczeństwo danych jest zachowane
- [ ] Performance jest akceptowalny

## 🎯 **Metryki Jakości**

### **Code Quality**
- **Test Coverage** - minimum 80% pokrycia testami
- **Cyclomatic Complexity** - maksymalnie 10 na funkcję
- **Code Duplication** - maksymalnie 5% duplikacji
- **Technical Debt** - regularne refaktoringi

### **Performance**
- **App Startup Time** - maksymalnie 3 sekundy
- **Memory Usage** - optymalizacja zużycia pamięci
- **Battery Usage** - minimalne zużycie baterii
- **Network Usage** - optymalizacja transferu danych

---

**Data utworzenia:** [Data]  
**Wersja:** 1.0  
**Status:** Aktywny  
**Następna rewizja:** Po ukończeniu Fazy 1
