# Project Defense Guide — practice_3_1

## Краткое описание проекта

Android-приложение с чистой архитектурой, Dagger 2 DI, multi-module проектом, deeplink-навигацией, build flavors и покрытием тестами. Приложение загружает список постов с REST API (JSONPlaceholder), показывает их в Compose UI, и умеет распознавать текст через камеру (ML Kit + CameraX).

---

## 1. Multi-    module Architecture — 3 балла

### Что сделано
Проект разбит на два Gradle-модуля:

```
:domain    — чистый Kotlin JVM модуль (сущности, интерфейсы, юз-кейсы)
:app       — Android Application модуль (data, DI, UI)
```

### Ключевые файлы
| Файл | Роль |
|------|------|
| `settings.gradle.kts` | `include(":app", ":domain")` |
| `domain/build.gradle.kts` | Kotlin JVM плагин + coroutines-core + javax.inject |
| `app/build.gradle.kts` | `implementation(project(":domain"))` |
| `domain/.../entity/Post.kt` | Доменная модель — нет зависимостей на Android |
| `domain/.../repository/PostRepository.kt` | Интерфейс репозитория — только чистый Kotlin |
| `domain/.../usecase/GetPostsUseCase.kt` | Юз-кейс — бизнес-логика без Android |

### Вопросы на защите
**Q: Зачем domain — отдельный модуль?**
> domain — чистый JVM-модуль: не знает про Android, не зависит от Retrofit или Room. Это гарантирует, что бизнес-логика переносима и тестируема без эмулятора. app зависит от domain, но не наоборот — это Dependency Rule чистой архитектуры.

**Q: Почему не Android Library, а JVM модуль?**
> Домен не использует ничего из Android SDK. Чистый JVM модуль быстрее компилируется и запускает тесты на JVM без Android-инструментария.

**Q: Что было бы следующим шагом масштабирования?**
> Вынести data-слой в `:data` модуль, каждую фичу — в `:feature-posts`, `:feature-ocr`. Получится полная multi-module feature-архитектура.

---

## 2. Deeplinking — 2 балла

### Что сделано
Приложение принимает кастомный URL-схема deeplink `myapp://posts/{id}`.

**AndroidManifest.xml** — intent-filter:
```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="myapp" android:host="posts" />
</intent-filter>
```

**MainActivity.kt** — обработка:
```kotlin
val deepLinkPostId: Int? = intent?.data
    ?.takeIf { it.scheme == "myapp" && it.host == "posts" }
    ?.lastPathSegment
    ?.toIntOrNull()
```
Если id передан — нужная карточка поста подсвечивается цветом `primaryContainer`.

### Как протестировать
```bash
adb shell am start -W \
  -a android.intent.action.VIEW \
  -d "myapp://posts/2" \
  com.example.practice_3_1
```
→ Откроется приложение, пост #2 ("Dagger 2") подсвечен.

Без id:
```bash
adb shell am start -W -a android.intent.action.VIEW -d "myapp://posts" com.example.practice_3_1
```
→ Откроется список без подсветки.

### Вопросы на защите
**Q: Что такое deeplink?**
> Механизм, позволяющий внешним источникам (браузер, push-уведомление, другое приложение) открыть конкретный экран нашего приложения через URI. Объявляется через `<intent-filter>` в манифесте.

**Q: Чем custom scheme отличается от http/https deeplink?**
> Custom scheme (`myapp://`) — простой, не требует верификации домена. HTTP/HTTPS (App Links) — требует `android:autoVerify="true"` и файл `/.well-known/assetlinks.json` на сервере, зато открываются без диалога выбора приложения.

**Q: Как обработать deeplink, когда приложение уже запущено?**
> Переопределить `onNewIntent(intent)` в Activity и повторно распарсить `intent.data`.

---

## 3. Clean Architecture — 3 балла

### Слои

```
┌─────────────────────────────────────────┐
│  UI Layer   (Compose, ViewModel)         │  :app
│  Data Layer (Retrofit, Repository impl) │  :app
├─────────────────────────────────────────┤
│  Domain Layer (Entity, UseCase, IRepo)  │  :domain  ← независимый модуль
└─────────────────────────────────────────┘
```

### Dependency Rule (стрелка зависимостей)
```
app (data) → domain (interface)
app (UI)   → domain (UseCase, Entity)
domain     → ничего из app
```

### Ключевые принципы
| Принцип | Реализация |
|---------|-----------|
| Dependency Inversion | `PostRepository` — интерфейс в domain; `PostRepositoryImpl` в data |
| Single Responsibility | `GetPostsUseCase` делает одно: вызывает репозиторий |
| Separation of Concerns | ViewModel не знает про Retrofit; UseCase не знает про Room/Retrofit |

### Поток данных
```
MainActivity → PostViewModel.loadPosts()
            → GetPostsUseCase()
            → PostRepository.getPosts()          ← интерфейс (domain)
            → PostRepositoryImpl.getPosts()       ← реализация (data)
            → PostApiService.fetchPosts()         ← Retrofit
            ← List<PostDto> → map → List<Post>   ← доменная модель
            ← LiveData<List<Post>> → Compose UI
```

### Вопросы на защите
**Q: Почему UseCase, если в нём всего одна строка?**
> UseCase — точка расширения. Сегодня он просто делегирует. Завтра сюда добавится фильтрация, кэширование, бизнес-правила — без изменений ViewModel или репозитория.

**Q: Зачем `PostRepository` как интерфейс?**
> Инверсия зависимостей: domain определяет контракт, data выполняет. При тестировании — мокируем интерфейс, реальная сеть не нужна. При смене источника данных (API → БД) — меняем только реализацию.

---

## 4. Dependency Injection (Dagger 2) — 4 балла

### Компоненты DI

| Класс | Роль |
|-------|------|
| `AppComponent` | Корневой Singleton-компонент; связывает все модули |
| `NetworkModule` | Предоставляет `OkHttpClient`, `Retrofit`, `PostApiService`, `MockApiService` |
| `RepositoryModule` | `@Binds` — связывает `PostRepository` интерфейс с `PostRepositoryImpl` |
| `ViewModelModule` | `@Binds @IntoMap` — multibindings для ViewModelFactory |
| `ViewModelFactory` | Dagger-powered `ViewModelProvider.Factory` |
| `ViewModelKey` | Кастомный `@MapKey` для ViewModel multibindings |

### Граф зависимостей
```
AppComponent (Singleton)
├── NetworkModule
│   ├── OkHttpClient  ← ChuckerInterceptor (debug) / no-op (release)
│   ├── Retrofit      ← BuildConfig.BASE_URL (dev/prod flavor)
│   ├── PostApiService
│   └── MockApiService
├── RepositoryModule
│   └── PostRepository → PostRepositoryImpl
│       ├── PostApiService (from NetworkModule)
│       └── MockApiService (from NetworkModule)
└── ViewModelModule
    └── Map<Class<VM>, Provider<VM>>
        └── PostViewModel → GetPostsUseCase → PostRepository
```

### Как Dagger попадает в Activity
```kotlin
// App.kt
appComponent = DaggerAppComponent.builder().application(this).build()

// MainActivity.kt
(application as App).appComponent.inject(this)
// После inject — viewModelFactory готова к использованию
private val viewModel: PostViewModel by viewModels { viewModelFactory }
```

### Вопросы на защите
**Q: Чем Dagger 2 отличается от Hilt?**
> Dagger 2 — общий compile-time DI фреймворк. Hilt — Android-специфичная надстройка над Dagger 2 с меньшим бойлерплейтом. Dagger показывает понимание DI на низком уровне: компоненты, модули, скоупы, multibindings — всё явно.

**Q: Что такое `@Singleton` и `@Binds`?**
> `@Singleton` — Dagger гарантирует один экземпляр в рамках компонента. `@Binds` — более эффективная альтернатива `@Provides` для привязки интерфейса к реализации (не создаёт лишний метод).

**Q: Зачем `@IntoMap` и `ViewModelKey`?**
> Dagger Multibindings. `@IntoMap` говорит Dagger добавить биндинг в Map. `@ViewModelKey(PostViewModel::class)` — ключ. `ViewModelFactory` получает `Map<Class<VM>, Provider<VM>>` и может создать любую VM без знания конкретных классов.

**Q: Почему inject вызывается до `super.onCreate()`?**
> `viewModelFactory` должна быть готова до того, как Android попытается восстановить ViewModel из `ViewModelStore`. `super.onCreate()` запускает этот процесс, поэтому inject идёт раньше.

---

## 5. Tests — 4 балла

### Покрытие

| Тест | Тип | Что проверяет |
|------|-----|---------------|
| `GetPostsUseCaseTest` | Unit (JVM) | UseCase делегирует в репозиторий; возвращает данные без изменений |
| `PostRepositoryImplTest` | Unit (JVM) | Маппинг DTO→Entity; fallback на MockApiService при ошибке сети |
| `PostViewModelTest` | Unit (JVM) | LiveData обновляется после `loadPosts()`; используется coroutine test dispatcher |
| `MainActivityTest` | Instrumented | UI запускается; LazyColumn отображается; посты появляются |

### Технологии
- **JUnit 4** — базовый test runner
- **Mockito-Kotlin** — моки (`mock()`, `whenever()`, `verify()`)
- **kotlinx-coroutines-test** — `StandardTestDispatcher`, `advanceUntilIdle()`, `runTest`
- **InstantTaskExecutorRule** — синхронное выполнение LiveData на фоне тестов
- **Compose Test Rule** — `createAndroidComposeRule`, `waitUntil`, `onNodeWithTag`

### Вопросы на защите
**Q: Зачем `StandardTestDispatcher` + `advanceUntilIdle()`?**
> `viewModelScope.launch` запускает корутину в `Dispatchers.Main`. В тестах мы подменяем Main на `StandardTestDispatcher`, который не запускает корутины сам — нужно явно вызвать `advanceUntilIdle()`. Это даёт детерминированный контроль времени.

**Q: Что тестирует `PostRepositoryImplTest.getPosts falls back`?**
> Когда `apiService.fetchPosts()` бросает `RuntimeException`, репозиторий перехватывает исключение и возвращает данные из `MockApiService`. Тест проверяет, что fallback работает корректно.

**Q: Чем instrumented тест отличается от unit теста?**
> Unit — запускается на JVM, быстро, не нужен эмулятор. Instrumented — запускается на устройстве/эмуляторе, может тестировать реальный UI, Activity lifecycle, реальную DI граф.

---

## 6. Build Variants & Flavors — 4 балла

### Конфигурация

```
flavorDimensions += "env"

productFlavors:
  dev   → applicationId: com.example.practice_3_1.dev
          BASE_URL: https://my-json-server.typicode.com/
          versionName: 1.0-dev

  prod  → applicationId: com.example.practice_3_1
          BASE_URL: https://jsonplaceholder.typicode.com/
```

### Итоговые build variants
| Variant | APK | Описание |
|---------|-----|----------|
| `devDebug` | dev + debug | Разработка: mock-сервер, Chucker активен, LeakCanary активен |
| `devRelease` | dev + release | QA на mock-сервере, minify включён |
| `prodDebug` | prod + debug | Тест на реальном API с отладкой |
| `prodRelease` | prod + release | Финальный APK для публикации |

### Как работает BuildConfig.BASE_URL
В `app/build.gradle.kts` каждый flavor объявляет:
```kotlin
buildConfigField("String", "BASE_URL", "\"https://..../\"")
```
Gradle генерирует `BuildConfig.java` с нужным значением для каждого варианта.  
`NetworkModule` читает: `.baseUrl(BuildConfig.BASE_URL)`.

### debug vs release зависимости
```kotlin
debugImplementation(libs.chucker)        // полный HTTP инспектор
releaseImplementation(libs.chucker.noop) // пустая заглушка

debugImplementation(libs.leakcanary)     // детектор утечек памяти
```

### Вопросы на защите
**Q: Зачем разные applicationId для dev?**
> Суффикс `.dev` позволяет установить dev и prod APK одновременно на одно устройство. Критично для QA: тестировщик может сравнивать поведение без переустановки.

**Q: Что такое BuildConfig?**
> Класс, автоматически генерируемый Gradle в момент сборки. Содержит константы (`BUILD_TYPE`, `FLAVOR`, `APPLICATION_ID`, кастомные поля через `buildConfigField`). Доступен в runtime без рефлексии.

**Q: Зачем Chucker только в debug?**
> Chucker показывает все HTTP-запросы (URL, заголовки, тело ответа) прямо в уведомлениях. В release это — утечка конфиденциальных данных. `library-no-op` — заглушка с теми же сигнатурами, но без логики, compile-time safe.

---

## Как запустить и протестировать

### Сборка по flavor
```bash
# dev debug APK
./gradlew assembleDevDebug

# prod release APK
./gradlew assembleProdRelease

# Unit тесты
./gradlew test

# Instrumented тесты (нужен эмулятор)
./gradlew connectedAndroidTest
```

### Тест deeplink через ADB
```bash
# Открыть список постов
adb shell am start -W -a android.intent.action.VIEW \
  -d "myapp://posts" com.example.practice_3_1

# Открыть и подсветить пост #2
adb shell am start -W -a android.intent.action.VIEW \
  -d "myapp://posts/2" com.example.practice_3_1
```

### Структура проекта
```
practice_3_1/
├── domain/                          ← :domain (Kotlin JVM модуль)
│   └── src/main/java/.../domain/
│       ├── entity/Post.kt
│       ├── repository/PostRepository.kt
│       └── usecase/GetPostsUseCase.kt
└── app/                             ← :app (Android Application)
    └── src/main/java/.../
        ├── data/
        │   ├── api/   (PostApiService, MockApiService, PostDto)
        │   └── repository/PostRepositoryImpl.kt
        ├── di/        (AppComponent, NetworkModule, RepositoryModule,
        │               ViewModelModule, ViewModelFactory, ViewModelKey)
        ├── ui/
        │   ├── PostViewModel.kt
        │   └── ocr/   (CameraX + ML Kit text recognition)
        ├── App.kt
        └── MainActivity.kt          ← deeplink handler
```
