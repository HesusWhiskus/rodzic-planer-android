# Deployment Guide

This guide covers the deployment process for the Rodzic Planer Android application.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Build Configuration](#build-configuration)
- [Environment Setup](#environment-setup)
- [Build Process](#build-process)
- [Testing](#testing)
- [Release Process](#release-process)
- [Distribution](#distribution)
- [Monitoring](#monitoring)
- [Troubleshooting](#troubleshooting)

## Prerequisites

### Development Environment
- **Android Studio**: Arctic Fox (2020.3.1) or later
- **JDK**: 11 or later
- **Android SDK**: API 24 (Android 7.0) or later
- **Gradle**: 7.0 or later
- **Kotlin**: 1.8.0 or later

### Required Tools
- **Git**: For version control
- **Gradle**: For building the project
- **Android SDK Build Tools**: For building APKs
- **Keytool**: For signing APKs
- **Zipalign**: For optimizing APKs

### System Requirements
- **RAM**: Minimum 8GB, recommended 16GB
- **Storage**: At least 10GB free space
- **OS**: Windows 10+, macOS 10.15+, or Ubuntu 18.04+

## Build Configuration

### Gradle Configuration

#### Project-level build.gradle
```gradle
buildscript {
    ext.kotlin_version = "1.8.0"
    ext.compose_version = "1.4.0"
    ext.hilt_version = "2.44"
    
    dependencies {
        classpath "com.android.tools.build:gradle:7.4.2"
        classpath "org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlin_version"
        classpath "com.google.dagger:hilt-android-gradle-plugin:$hilt_version"
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
        maven { url "https://jitpack.io" }
    }
}
```

#### App-level build.gradle
```gradle
android {
    compileSdk 34
    
    defaultConfig {
        applicationId "com.rodzicplaner"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0.0"
        
        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }
    
    buildTypes {
        debug {
            debuggable true
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
        
        release {
            debuggable false
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
            signingConfig signingConfigs.release
        }
    }
    
    signingConfigs {
        release {
            storeFile file('release-key.jks')
            storePassword System.getenv('KEYSTORE_PASSWORD')
            keyAlias System.getenv('KEY_ALIAS')
            keyPassword System.getenv('KEY_PASSWORD')
        }
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }
    
    kotlinOptions {
        jvmTarget = '11'
    }
    
    buildFeatures {
        compose true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion compose_version
    }
}
```

### ProGuard Configuration

#### proguard-rules.pro
```proguard
# Keep application class
-keep class com.rodzicplaner.RodzicPlanerApplication { *; }

# Keep data classes
-keep class com.rodzicplaner.data.database.entities.** { *; }

# Keep Room entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# Keep Hilt classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager

# Keep encryption classes
-keep class com.rodzicplaner.data.repository.EncryptionRepository { *; }
-keep class com.rodzicplaner.data.repository.AuditRepository { *; }

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}
```

## Environment Setup

### Environment Variables

#### Development
```bash
export ANDROID_HOME=/path/to/android/sdk
export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
export KEYSTORE_PASSWORD=your_keystore_password
export KEY_ALIAS=your_key_alias
export KEY_PASSWORD=your_key_password
```

#### Production
```bash
export ANDROID_HOME=/path/to/android/sdk
export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
export KEYSTORE_PASSWORD=production_keystore_password
export KEY_ALIAS=production_key_alias
export KEY_PASSWORD=production_key_password
export FIREBASE_PROJECT_ID=your_firebase_project_id
export FIREBASE_API_KEY=your_firebase_api_key
```

### Keystore Setup

#### Create Release Keystore
```bash
keytool -genkey -v -keystore release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias release-key
```

#### Verify Keystore
```bash
keytool -list -v -keystore release-key.jks
```

## Build Process

### Debug Build
```bash
# Clean project
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on device
./gradlew installDebug
```

### Release Build
```bash
# Clean project
./gradlew clean

# Build release APK
./gradlew assembleRelease

# Build release AAB (for Play Store)
./gradlew bundleRelease
```

### Build Variants
```bash
# Build specific variant
./gradlew assembleRelease
./gradlew assembleDebug
./gradlew bundleRelease
./gradlew bundleDebug
```

## Testing

### Unit Tests
```bash
# Run unit tests
./gradlew test

# Run specific test class
./gradlew test --tests "com.rodzicplaner.data.repository.ChildRepositoryTest"

# Generate test report
./gradlew jacocoTestReport
```

### Integration Tests
```bash
# Run integration tests
./gradlew connectedAndroidTest

# Run specific test class
./gradlew connectedAndroidTest --tests "com.rodzicplaner.integration.DatabaseIntegrationTest"
```

### UI Tests
```bash
# Run UI tests
./gradlew connectedAndroidTest

# Run specific UI test
./gradlew connectedAndroidTest --tests "com.rodzicplaner.ui.TaskListScreenTest"
```

### Security Tests
```bash
# Run security tests
./gradlew testSecurity

# Run encryption tests
./gradlew testEncryption
```

## Release Process

### Pre-Release Checklist
- [ ] All tests pass
- [ ] Code review completed
- [ ] Security audit completed
- [ ] Performance testing completed
- [ ] Documentation updated
- [ ] Version number updated
- [ ] Changelog updated
- [ ] Release notes prepared

### Version Management
```bash
# Update version code
./gradlew updateVersionCode

# Update version name
./gradlew updateVersionName -PversionName=1.0.1

# Tag release
git tag -a v1.0.1 -m "Release version 1.0.1"
git push origin v1.0.1
```

### Release Build
```bash
# Clean and build release
./gradlew clean
./gradlew assembleRelease
./gradlew bundleRelease

# Verify APK
aapt dump badging app/build/outputs/apk/release/app-release.apk

# Verify AAB
bundletool validate --bundle=app/build/outputs/bundle/release/app-release.aab
```

## Distribution

### Google Play Store

#### Prepare for Upload
```bash
# Generate signed AAB
./gradlew bundleRelease

# Verify AAB
bundletool validate --bundle=app/build/outputs/bundle/release/app-release.aab
```

#### Upload Process
1. Go to [Google Play Console](https://play.google.com/console)
2. Select your app
3. Go to "Release" > "Production"
4. Upload the AAB file
5. Fill in release notes
6. Review and publish

### Direct Distribution

#### APK Distribution
```bash
# Generate signed APK
./gradlew assembleRelease

# Verify APK
aapt dump badging app/build/outputs/apk/release/app-release.apk

# Install on device
adb install app/build/outputs/apk/release/app-release.apk
```

#### AAB Distribution
```bash
# Generate signed AAB
./gradlew bundleRelease

# Convert AAB to APK for testing
bundletool build-apks --bundle=app/build/outputs/bundle/release/app-release.aab --output=app-release.apks
```

## Monitoring

### Crash Reporting
```kotlin
// Add to Application class
class RodzicPlanerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize crash reporting
        if (BuildConfig.DEBUG) {
            // Debug mode - use local logging
            Log.d("App", "Debug mode enabled")
        } else {
            // Release mode - use crash reporting service
            // Firebase Crashlytics or similar
        }
    }
}
```

### Performance Monitoring
```kotlin
// Add to MainActivity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize performance monitoring
        PerformanceMonitor.initialize(this)
        
        // Monitor app startup time
        PerformanceMonitor.measureOperation("app_startup") {
            setContent {
                RodzicPlanerApp()
            }
        }
    }
}
```

### Analytics
```kotlin
// Add to ViewModels
class TaskListViewModel @Inject constructor(
    private val analytics: AnalyticsRepository
) : ViewModel() {
    
    fun trackTaskCreated(task: Task) {
        analytics.trackEvent("task_created", mapOf(
            "task_id" to task.id,
            "category" to task.category,
            "priority" to task.priority
        ))
    }
}
```

## Troubleshooting

### Common Issues

#### Build Failures
```bash
# Clean and rebuild
./gradlew clean
./gradlew build

# Check Gradle version
./gradlew --version

# Check Android SDK
sdkmanager --list
```

#### Signing Issues
```bash
# Check keystore
keytool -list -v -keystore release-key.jks

# Verify signing config
./gradlew signingReport
```

#### Test Failures
```bash
# Run tests with more info
./gradlew test --info

# Run specific test
./gradlew test --tests "com.rodzicplaner.data.repository.ChildRepositoryTest" --info
```

### Debug Commands
```bash
# Check APK info
aapt dump badging app-release.apk

# Check AAB info
bundletool validate --bundle=app-release.aab

# Check device logs
adb logcat | grep "RodzicPlaner"

# Check app permissions
adb shell dumpsys package com.rodzicplaner
```

### Performance Issues
```bash
# Check APK size
ls -lh app/build/outputs/apk/release/app-release.apk

# Analyze APK
./gradlew analyzeApk

# Check memory usage
adb shell dumpsys meminfo com.rodzicplaner
```

## CI/CD Pipeline

### GitHub Actions
```yaml
name: Build and Test

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 11
      uses: actions/setup-java@v3
      with:
        java-version: '11'
        distribution: 'temurin'
    
    - name: Set up Android SDK
      uses: android-actions/setup-android@v2
    
    - name: Cache Gradle packages
      uses: actions/cache@v3
      with:
        path: |
          ~/.gradle/caches
          ~/.gradle/wrapper
        key: ${{ runner.os }}-gradle-${{ hashFiles('**/*.gradle*', '**/gradle-wrapper.properties') }}
        restore-keys: |
          ${{ runner.os }}-gradle-
    
    - name: Grant execute permission for gradlew
      run: chmod +x gradlew
    
    - name: Run tests
      run: ./gradlew test
    
    - name: Build APK
      run: ./gradlew assembleDebug
    
    - name: Upload APK
      uses: actions/upload-artifact@v3
      with:
        name: app-debug
        path: app/build/outputs/apk/debug/app-debug.apk
```

### Jenkins Pipeline
```groovy
pipeline {
    agent any
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Build') {
            steps {
                sh './gradlew clean build'
            }
        }
        
        stage('Test') {
            steps {
                sh './gradlew test'
            }
        }
        
        stage('Package') {
            steps {
                sh './gradlew assembleRelease'
            }
        }
        
        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'app/build/outputs/apk/release/*.apk', fingerprint: true
            }
        }
    }
}
```

## Security Considerations

### Code Signing
- Use strong keystore passwords
- Store keystore securely
- Use different keystores for debug and release
- Regularly rotate signing keys

### Obfuscation
- Enable ProGuard/R8 for release builds
- Test obfuscated builds thoroughly
- Keep mapping files for crash reports

### Data Protection
- Encrypt sensitive data
- Use secure storage for keys
- Implement proper authentication
- Regular security audits

---

**Last updated**: January 1, 2024
**Version**: 1.0.0
