# Rodzic Planer

Aplikacja Android do zarządzania harmonogramem dzieci, stworzona z myślą o rodzicach, którzy chcą organizować codzienne zadania i aktywności swoich pociech.

## 🎯 Status Projektu

**Faza 1 (Segmenty 1-16): ZAKOŃCZONA** ✅
- ✅ Konfiguracja projektu Android z bezpieczeństwem
- ✅ Baza danych z szyfrowaniem (SQLCipher)
- ✅ System eksportu/importu JSON
- ✅ Kompletny interfejs użytkownika (Jetpack Compose)
- ✅ System alarmów i powiadomień
- ✅ Testy jednostkowe i integracyjne
- ✅ Optymalizacja i monitoring wydajności
- ✅ Dokumentacja i README

**Gotowe do wdrożenia i testowania przez dwóch rodziców!**

## 🚀 Funkcjonalności

### 📱 Główne funkcje
- **Zarządzanie profilami dzieci** - dodawanie, edycja i usuwanie profili dzieci
- **Lista zadań** - tworzenie, edytowanie i śledzenie postępów zadań
- **Kalendarz z notatkami** - dodawanie notatek do kalendarza
- **System alarmów** - powiadomienia o zadaniach do wykonania
- **Synchronizacja danych** - eksport/import danych między urządzeniami
- **Bezpieczne przechowywanie** - szyfrowanie danych dzieci

### 🔒 Bezpieczeństwo
- **End-to-end encryption** - wszystkie dane dzieci są szyfrowane
- **SQLCipher** - szyfrowana baza danych lokalna
- **Android Keystore** - bezpieczne przechowywanie kluczy
- **Biometric authentication** - uwierzytelnianie biometryczne
- **Audit logging** - logowanie wszystkich operacji
- **GDPR compliance** - zgodność z RODO

### 🎨 Interfejs użytkownika
- **Material Design 3** - nowoczesny i intuicyjny interfejs
- **Jetpack Compose** - nowoczesny framework UI
- **Dark/Light theme** - obsługa ciemnego i jasnego motywu
- **Responsive design** - dostosowanie do różnych rozmiarów ekranów

## 🛠️ Technologie

### Backend
- **Kotlin** - główny język programowania
- **Room Database** - lokalna baza danych z SQLCipher
- **Hilt** - dependency injection
- **WorkManager** - zarządzanie zadaniami w tle
- **DataStore** - przechowywanie preferencji

### Frontend
- **Jetpack Compose** - nowoczesny framework UI
- **Navigation Component** - nawigacja między ekranami
- **Material Design 3** - system designu Google
- **ViewModel** - zarządzanie stanem UI
- **StateFlow** - reaktywne strumienie danych

### Bezpieczeństwo
- **SQLCipher** - szyfrowanie bazy danych
- **Tink** - biblioteka kryptograficzna Google
- **Android Keystore** - bezpieczne przechowywanie kluczy
- **TLS 1.3** - szyfrowanie transmisji
- **HMAC** - weryfikacja integralności danych

## 📦 Instalacja

### Wymagania
- Android 7.0 (API 24) lub nowszy
- Minimum 2GB RAM
- 100MB wolnego miejsca na dysku

### Budowanie z kodu źródłowego

1. **Sklonuj repozytorium**
   ```bash
   git clone https://github.com/username/rodzic-planer.git
   cd rodzic-planer
   ```

2. **Otwórz w Android Studio**
   - Uruchom Android Studio
   - Otwórz folder `rodzic-planer`
   - Poczekaj na synchronizację Gradle

3. **Skonfiguruj klucze szyfrowania**
   ```bash
   # Skopiuj plik konfiguracyjny
   cp app/src/main/res/values/keys.xml.example app/src/main/res/values/keys.xml
   
   # Edytuj plik keys.xml i dodaj swoje klucze
   ```

4. **Zbuduj aplikację**
   ```bash
   ./gradlew assembleDebug
   ```

5. **Zainstaluj na urządzeniu**
   ```bash
   ./gradlew installDebug
   ```

## 🚀 Uruchomienie

1. **Pierwsze uruchomienie**
   - Otwórz aplikację na urządzeniu Android
   - Zaakceptuj uprawnienia
   - Ustaw hasło/biometryczne uwierzytelnianie
   - Dodaj pierwszy profil dziecka

2. **Konfiguracja**
   - Przejdź do Ustawień
   - Skonfiguruj preferencje bezpieczeństwa
   - Ustaw preferencje synchronizacji
   - Wybierz motyw aplikacji

3. **Dodawanie danych**
   - Dodaj profile dzieci
   - Utwórz zadania i przypisz je do dzieci
   - Dodaj notatki do kalendarza
   - Skonfiguruj alarmy

## 📱 Użytkowanie

### Zarządzanie dziećmi
1. Przejdź do zakładki "Dzieci"
2. Kliknij "+" aby dodać nowe dziecko
3. Wprowadź dane dziecka
4. Zapisz profil

### Tworzenie zadań
1. Przejdź do zakładki "Zadania"
2. Kliknij "+" aby dodać nowe zadanie
3. Wprowadź szczegóły zadania
4. Wybierz dziecko
5. Ustaw alarm (opcjonalnie)
6. Zapisz zadanie

### Kalendarz i notatki
1. Przejdź do zakładki "Kalendarz"
2. Wybierz datę
3. Kliknij "+" aby dodać notatkę
4. Wprowadź treść notatki
5. Zapisz notatkę

### Synchronizacja
1. Przejdź do Ustawień
2. Wybierz "Synchronizacja"
3. Kliknij "Eksport danych" aby zapisać dane
4. Kliknij "Import danych" aby wczytać dane

## 🔧 Konfiguracja

### Zmienne środowiskowe
```bash
# Klucze szyfrowania (w keys.xml)
ENCRYPTION_KEY=your_encryption_key_here
DATABASE_PASSPHRASE=your_database_passphrase_here

# Konfiguracja Firebase (opcjonalnie)
FIREBASE_PROJECT_ID=your_project_id
FIREBASE_API_KEY=your_api_key
```

### Konfiguracja Gradle
```gradle
android {
    compileSdk 34
    
    defaultConfig {
        applicationId "com.rodzicplaner"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0.0"
    }
}
```

## 🧪 Testowanie

### Uruchomienie testów
```bash
# Testy jednostkowe
./gradlew test

# Testy integracyjne
./gradlew connectedAndroidTest

# Wszystkie testy
./gradlew check
```

### Testy bezpieczeństwa
```bash
# Testy szyfrowania
./gradlew testSecurity

# Testy audytu
./gradlew testAudit
```

## 📊 Performance

### Monitoring
- **Performance Dashboard** - monitorowanie wydajności
- **Memory Manager** - zarządzanie pamięcią
- **Database Optimizer** - optymalizacja bazy danych
- **Cache Manager** - zarządzanie cache'em

### Optymalizacja
- Automatyczna optymalizacja bazy danych
- Kompresja obrazów
- Cache'owanie danych
- Optymalizacja sieci

## 🔒 Bezpieczeństwo

### Szyfrowanie
- **AES-256** - szyfrowanie danych
- **RSA-2048** - wymiana kluczy
- **HMAC-SHA256** - weryfikacja integralności
- **TLS 1.3** - szyfrowanie transmisji

### Uwierzytelnianie
- **Biometric** - uwierzytelnianie biometryczne
- **PIN/Password** - uwierzytelnianie hasłem
- **2FA** - dwuskładnikowe uwierzytelnianie

### Audyt
- Logowanie wszystkich operacji
- Śledzenie dostępu do danych
- Raporty bezpieczeństwa

## 🤝 Współpraca

### Zgłaszanie błędów
1. Przejdź do zakładki "Issues"
2. Kliknij "New Issue"
3. Opisz problem
4. Dołącz logi (jeśli dostępne)

### Proponowanie funkcji
1. Przejdź do zakładki "Issues"
2. Kliknij "New Issue"
3. Wybierz "Feature Request"
4. Opisz propozycję

### Pull Request
1. Sforkuj repozytorium
2. Utwórz branch dla swojej funkcji
3. Wprowadź zmiany
4. Utwórz Pull Request

## 📄 Licencja

Ten projekt jest licencjonowany na licencji MIT - zobacz plik [LICENSE](LICENSE) dla szczegółów.

## 👥 Autorzy

- **Główny deweloper** - [Twoje Imię](https://github.com/username)
- **Współpracownicy** - [Lista współpracowników](https://github.com/username/rodzic-planer/contributors)

## 🙏 Podziękowania

- **Google** - za Android i Material Design
- **JetBrains** - za Android Studio
- **Open Source Community** - za biblioteki i narzędzia

## 📞 Kontakt

- **Email** - kontakt@rodzicplaner.pl
- **Website** - https://rodzicplaner.pl
- **GitHub** - https://github.com/username/rodzic-planer

## 🔄 Changelog

### v1.0.0 (2024-01-01)
- Pierwsza wersja aplikacji
- Podstawowe funkcje zarządzania dziećmi
- System zadań i alarmów
- Bezpieczne przechowywanie danych
- Synchronizacja między urządzeniami

## 📈 Roadmap

### v1.1.0 (Q2 2024)
- [ ] Integracja z Firebase
- [ ] Chmurowe kopie zapasowe
- [ ] Synchronizacja w czasie rzeczywistym
- [ ] Więcej opcji personalizacji

### v1.2.0 (Q3 2024)
- [ ] Statystyki i raporty
- [ ] Eksport do PDF
- [ ] Integracja z kalendarzem systemowym
- [ ] Widgety na ekranie głównym

### v2.0.0 (Q4 2024)
- [ ] Wersja płatna bez reklam
- [ ] Zaawansowane funkcje
- [ ] Integracja z urządzeniami IoT
- [ ] AI-powered recommendations

---

**Uwaga**: Ta aplikacja jest przeznaczona do użytku prywatnego. Wszystkie dane są przechowywane lokalnie i szyfrowane. Nie zbieramy żadnych danych osobowych bez Twojej zgody.
