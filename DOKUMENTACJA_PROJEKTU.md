# Dokumentacja Projektu: Aplikacja Rodzic Planer

## 1. Opis Projektu

**Nazwa:** Rodzic Planer  
**Platforma:** Android  
**Grupa docelowa:** Rodzice małych dzieci (0-6 lat)  
**Cel:** Aplikacja umożliwiająca tworzenie, zarządzanie i udostępnianie powtarzalnych list zadań z możliwością ustawiania alarmów i personalizacji dla konkretnego dziecka.

## 2. Szczegółowe Założenia Funkcjonalne

### 2.1 Zarządzanie Listami Zadań
- **Tworzenie list:** Intuicyjny kreator z szablonami dla różnych aktywności (posiłki, drzemki, zabawa, nauka)
- **Zapisywanie:** Lokalne przechowywanie z możliwością synchronizacji w chmurze
- **Udostępnianie:** Eksport/import list między użytkownikami, udostępnianie przez linki
- **Kategorie:** Organizacja list według typów aktywności (codzienne, weekendowe, specjalne okazje)
- **Notatki w kalendarzu:** Możliwość dodawania notatek do konkretnych dat z możliwością wyszukiwania i filtrowania

### 2.2 System Alarmów i Czasu
- **Alarmy na zadania:** Powiadomienia push z możliwością dźwięków i wibracji
- **Opcje czasowe:**
  - Konkretna godzina (np. 14:00)
  - Przedział czasowy (np. 14:00-15:00)
  - Bez określonego czasu (zadanie elastyczne)
- **Powtarzalność:** Codziennie, w określone dni tygodnia, według harmonogramu
- **Inteligentne przypomnienia:** Adaptacja do wzorców użytkowania

### 2.3 Personalizacja Profilu Dziecka
- **Dane podstawowe:**
  - Imię dziecka
  - Wiek (w miesiącach i latach)
  - Data urodzenia
  - Zdjęcie profilowe
- **Preferencje:**
  - Ulubione kolory/motywy
  - Preferowane dźwięki alarmów
  - Język interfejsu
- **Historia rozwoju:** Śledzenie postępów i zmian w harmonogramie

### 2.4 Dodatkowe Funkcjonalności Menu
- **Dashboard:** Przegląd dzisiejszych zadań i statystyk
- **Kalendarz:** Widok miesięczny z zaznaczonymi zadaniami i notatkami
- **Statystyki:** Analiza wykonanych zadań, wzorców snu, posiłków
- **Szablony:** Gotowe listy dla różnych grup wiekowych
- **Eksport danych:** PDF, CSV dla lekarzy/specjalistów
- **Ustawienia:** Konfiguracja powiadomień, backup, prywatność
- **Pomoc i wsparcie:** FAQ, kontakt z zespołem
- **Baza wiedzy:** (Przygotowane miejsce) Tips i porady dla rodziców

### 2.5 System Udostępniania dla Testów (Wersja 1.0)
- **Eksport/Import list zadań:** Pliki JSON do wymiany między rodzicami
- **Synchronizacja w czasie rzeczywistym:** Dla dwojga rodziców jednego dziecka
- **Historia zmian:** Śledzenie kto i kiedy zmodyfikował zadania
- **Konflikt rozwiązywanie:** Automatyczne łączenie zmian lub ręczne rozwiązywanie konfliktów

## 3. Stos Technologiczny

### 3.1 Wybrane Technologie

**Frontend (Android):**
- **Kotlin** - główny język programowania
- **Jetpack Compose** - nowoczesny UI toolkit
- **Material Design 3** - system designu Google

**Backend i Baza Danych:**
- **Room Database + SQLCipher** - lokalna baza SQLite z szyfrowaniem
- **Firebase** - synchronizacja w chmurze, uwierzytelnianie
- **Cloud Firestore** - przechowywanie danych w chmurze (szyfrowane)

**Bezpieczeństwo:**
- **SQLCipher** - szyfrowanie bazy danych lokalnej
- **Android Keystore** - bezpieczne przechowywanie kluczy
- **Tink** - biblioteka kryptograficzna Google
- **Certificate Pinning** - weryfikacja certyfikatów SSL

**Architektura:**
- **MVVM (Model-View-ViewModel)** - wzorzec architektoniczny
- **Repository Pattern** - abstrakcja dostępu do danych
- **Dependency Injection** - Hilt/Dagger

**Dodatkowe biblioteki:**
- **WorkManager** - zarządzanie zadaniami w tle (alarmy)
- **DataStore** - przechowywanie preferencji (szyfrowane)
- **Navigation Component** - nawigacja między ekranami
- **Coroutines + Flow** - programowanie asynchroniczne
- **Biometric** - uwierzytelnianie biometryczne

### 3.2 Uzasadnienie Wyboru Technologii

**Kotlin + Jetpack Compose:**
- Nowoczesny, deklaratywny sposób tworzenia UI
- Lepsze wsparcie dla Material Design 3
- Zwiększona produktywność deweloperów
- Natywna integracja z Androidem

**Room + Firebase:**
- Room zapewnia szybki dostęp offline
- Firebase umożliwia synchronizację między urządzeniami
- Automatyczna synchronizacja danych
- Bezpłatny tier dla małych aplikacji

**MVVM + Repository:**
- Separacja logiki biznesowej od UI
- Łatwiejsze testowanie
- Skalowalność aplikacji
- Zgodność z wytycznymi Google

## 4. Architektura Aplikacji

### 4.1 Struktura Modułów
```
app/
├── data/           # Warstwa danych (Room, Firebase)
├── domain/         # Logika biznesowa
├── presentation/   # UI (Compose)
├── di/            # Dependency Injection
└── utils/         # Narzędzia pomocnicze
```

### 4.2 Główne Komponenty
- **TaskListManager** - zarządzanie listami zadań
- **AlarmScheduler** - system alarmów i powiadomień
- **ChildProfileManager** - personalizacja profilu
- **DataSyncManager** - synchronizacja z chmurą
- **StatisticsCalculator** - analiza danych

## 5. Struktura Bazy Danych

### 5.1 Główne Tabele
- **children** - profile dzieci (szyfrowane)
- **task_lists** - listy zadań (szyfrowane)
- **tasks** - pojedyncze zadania (szyfrowane)
- **alarms** - ustawienia alarmów (szyfrowane)
- **completions** - historia wykonanych zadań (szyfrowane)
- **calendar_notes** - notatki w kalendarzu (szyfrowane)
- **user_preferences** - ustawienia użytkownika (szyfrowane)
- **sync_logs** - logi synchronizacji między rodzicami
- **encryption_keys** - klucze szyfrowania (Android Keystore)
- **audit_logs** - logi audytu operacji na danych dziecka

## 6. Interfejs Użytkownika

### 6.1 Główne Ekrany
1. **Ekran startowy** - logowanie/rejestracja
2. **Dashboard** - przegląd dzisiejszych zadań
3. **Lista zadań** - zarządzanie zadaniami
4. **Profil dziecka** - personalizacja
5. **Kalendarz** - widok miesięczny
6. **Statystyki** - analiza danych
7. **Ustawienia** - konfiguracja aplikacji

### 6.2 Zasady Designu
- **Intuicyjność** - łatwość obsługi dla zmęczonych rodziców
- **Dostępność** - wsparcie dla różnych potrzeb użytkowników
- **Responsywność** - działanie na różnych rozmiarach ekranów
- **Spójność** - jednolity system designu

## 7. Bezpieczeństwo i Prywatność

### 7.1 Ochrona Danych Dzieci (Priorytet)
- **Szyfrowanie end-to-end:** Wszystkie dane dziecka szyfrowane AES-256
- **Minimalizacja danych:** Zbieranie tylko niezbędnych informacji
- **Anonimizacja:** Dane statystyczne bez możliwości identyfikacji dziecka
- **Lokalne przechowywanie:** Dane wrażliwe NIGDY nie opuszczają urządzenia bez szyfrowania
- **Zgodność z RODO:** Pełna zgodność z art. 8 (dane dzieci) i art. 25 (privacy by design)
- **Zasada "privacy by default":** Najwyższe ustawienia prywatności domyślnie

### 7.2 Bezpieczeństwo Techniczne
- **Szyfrowanie w spoczynku:** Room Database z szyfrowaniem SQLCipher
- **Szyfrowanie w transporcie:** TLS 1.3 dla wszystkich połączeń
- **Klucze szyfrowania:** Generowane lokalnie, przechowywane w Android Keystore
- **Weryfikacja integralności:** HMAC dla wszystkich danych
- **Bezpieczne usuwanie:** Wymazywanie danych z pamięci po użyciu

### 7.3 Uwierzytelnianie i Autoryzacja
- **Firebase Authentication** z weryfikacją email/telefon
- **Logowanie biometryczne** (opcjonalne, ale zalecane)
- **Dwuskładnikowe uwierzytelnianie** dla kont rodziców
- **Sesje bezpieczne** z automatycznym wylogowaniem
- **Audit log** - logowanie wszystkich operacji na danych dziecka

### 7.4 Kontrola Dostępu
- **Zasada najmniejszych uprawnień:** Dostęp tylko do niezbędnych danych
- **Separacja danych:** Każde dziecko ma izolowane dane
- **Kontrola rodzicielska:** Rodzice mają pełną kontrolę nad danymi dziecka
- **Anulowanie dostępu:** Możliwość natychmiastowego odwołania dostępu

### 7.5 Bezpieczne Udostępnianie
- **Szyfrowane linki:** Udostępnianie tylko przez zaszyfrowane, czasowe linki
- **Kontrola dostępu:** Rodzice decydują kto ma dostęp do danych
- **Audit trail:** Pełna historia kto i kiedy uzyskał dostęp
- **Wycofanie dostępu:** Natychmiastowe anulowanie udostępnienia

### 7.6 Zgodność Prawa
- **RODO (GDPR):** Pełna zgodność z europejskim prawem o ochronie danych
- **COPPA:** Zgodność z amerykańskim prawem o ochronie dzieci online
- **PIPEDA:** Zgodność z kanadyjskim prawem o prywatności
- **Lokalne przepisy:** Dostosowanie do prawa polskiego

### 7.7 Zarządzanie Danymi
- **Prawo do zapomnienia:** Możliwość całkowitego usunięcia danych dziecka
- **Eksport danych:** Rodzice mogą pobrać wszystkie dane w formacie JSON
- **Przenośność danych:** Możliwość przeniesienia danych do innej aplikacji
- **Przezroczystość:** Jasne informowanie o tym, jak dane są używane

### 7.8 Bezpieczeństwo Aplikacji
- **Code obfuscation:** Zabezpieczenie kodu przed reverse engineering
- **Certificate pinning:** Weryfikacja certyfikatów SSL
- **Runtime Application Self-Protection (RASP):** Wykrywanie ataków w czasie rzeczywistym
- **Regularne aktualizacje:** Automatyczne aktualizacje bezpieczeństwa

## 8. Plan Rozwoju

### 8.1 Faza 1 (Wersja Testowa - Lokalna)
- Podstawowe zarządzanie listami zadań
- System alarmów i powiadomień
- Personalizacja profilu dziecka
- Notatki w kalendarzu
- Eksport/Import list między rodzicami (JSON)
- Lokalne przechowywanie danych
- **Cel:** Testy przez dwoje rodziców jednego dziecka

### 8.2 Faza 2 (Wersja Publiczna - Google Play)
- Synchronizacja w chmurze (Firebase)
- Udostępnianie list przez linki
- Podstawowe statystyki
- Eksport danych (PDF, CSV)
- **Model monetyzacji:**
  - Wersja darmowa z reklamami (nieuciążliwymi)
  - Wersja płatna bez reklam
  - Reklamy wyświetlane między zadaniami, nie podczas ich wykonywania

### 8.3 Faza 3 (Wersja Zaawansowana)
- Zaawansowane statystyki i analizy
- Inteligentne rekomendacje
- Baza wiedzy dla rodziców
- Integracje z zewnętrznymi aplikacjami
- Funkcje społecznościowe

## 9. Model Monetyzacji (Wersja Docelowa)

### 9.1 Wersja Darmowa
- **Funkcjonalności:** Wszystkie podstawowe funkcje aplikacji
- **Reklamy:** 
  - Wyświetlane między zadaniami (nie podczas wykonywania)
  - Banner na dole ekranu głównego
  - Reklama po zakończeniu listy zadań
- **Ograniczenia:** Brak zaawansowanych statystyk, limit eksportów

### 9.2 Wersja Płatna (Premium)
- **Cena:** 9.99 PLN/miesiąc lub 79.99 PLN/rok
- **Funkcjonalności:**
  - Brak reklam
  - Nieograniczone eksporty danych
  - Zaawansowane statystyki i analizy
  - Priorytetowe wsparcie techniczne
  - Ekskluzywne szablony zadań
  - Backup w chmurze z historią wersji

## 10. Metryki Sukcesu

- Czas spędzony w aplikacji
- Liczba utworzonych list zadań
- Regularność użytkowania
- Konwersja z wersji darmowej do płatnej
- Oceny w sklepie Google Play
- Feedback użytkowników

## 11. Ryzyka i Mitigacja

### 11.1 Główne Ryzyka
- **Bateria** - optymalizacja alarmów i synchronizacji
- **Przepustowość** - kompresja danych, synchronizacja delta
- **UX** - intensywne testy z prawdziwymi rodzicami
- **Bezpieczeństwo** - regularne audyty bezpieczeństwa
- **Konflikty synchronizacji** - problemy z jednoczesnym edytowaniem przez dwoje rodziców

### 11.2 Strategie Mitigacji
- Implementacja trybu oszczędzania baterii
- Inteligentna synchronizacja tylko gdy potrzebna
- Testy z grupą docelową na każdym etapie
- Regularne aktualizacje bezpieczeństwa
- System blokowania edycji podczas synchronizacji

---

**Data utworzenia:** [Data]  
**Wersja:** 1.0  
**Autor:** AI Assistant  
**Status:** Do akceptacji
