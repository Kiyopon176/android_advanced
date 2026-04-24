# Распознавание текста с камеры (OCR)

Функция реализована с помощью **Google ML Kit Text Recognition** и **CameraX** в связке с **Jetpack Compose**.

---

## Архитектура

```
TextRecognizerActivity
        │
        └─► TextRecognizerScreen  (Composable)
                │
                ├─► CameraOcrContent
                │        ├─ CameraX PreviewView   (AndroidView)
                │        └─ CameraAnalyzer        (ImageAnalysis.Analyzer)
                │                 └─ ML Kit TextRecognizer
                │
                └─► PermissionRationaleContent
                         (если разрешение не выдано)

TextRecognizerViewModel
        ├─ recognizedText : StateFlow<String>
        └─ isAnalyzing    : StateFlow<Boolean>
```

---

## Файлы

| Файл | Назначение |
|------|-----------|
| `ui/ocr/CameraAnalyzer.kt` | Реализует `ImageAnalysis.Analyzer`; каждый кадр камеры передаётся в ML Kit |
| `ui/ocr/TextRecognizerViewModel.kt` | Хранит распознанный текст и флаг паузы; не имеет внешних зависимостей |
| `ui/ocr/TextRecognizerScreen.kt` | Главный Composable-экран: обработка разрешений, превью камеры, панель результата |
| `ui/ocr/TextRecognizerActivity.kt` | Activity-контейнер с TopAppBar и кнопкой «Назад» |

---

## Зависимости

Добавлены в `gradle/libs.versions.toml` и `app/build.gradle.kts`:

```toml
# libs.versions.toml
camerax                = "1.4.1"
mlkitTextRecognition   = "16.0.1"
accompanistPermissions = "0.36.0"
```

```kotlin
// app/build.gradle.kts
implementation(libs.camerax.core)
implementation(libs.camerax.camera2)
implementation(libs.camerax.lifecycle)
implementation(libs.camerax.view)
implementation(libs.mlkit.text.recognition)
implementation(libs.accompanist.permissions)
```

---

## Разрешения

В `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-feature android:name="android.hardware.camera" android:required="false" />
```

`android:required="false"` позволяет устанавливать приложение на устройства без задней камеры.

---

## Как это работает

### 1. Запуск OCR-экрана

В `MainActivity` добавлена **FloatingActionButton** с иконкой поиска. По нажатию запускается `TextRecognizerActivity`:

```kotlin
context.startActivity(Intent(context, TextRecognizerActivity::class.java))
```

### 2. Разрешение камеры

`TextRecognizerScreen` использует `rememberPermissionState` из Accompanist:

- При первом запуске диалог запрашивается автоматически (`LaunchedEffect`).
- Если пользователь отклонил — показывается пояснительный экран с кнопкой повторного запроса.

### 3. Привязка камеры

Камера привязывается **один раз** в `LaunchedEffect(Unit)` через `ProcessCameraProvider`:

```kotlin
cameraProvider.bindToLifecycle(
    lifecycleOwner,
    CameraSelector.DEFAULT_BACK_CAMERA,
    preview,          // поверхность PreviewView
    imageAnalysis     // канал для CameraAnalyzer
)
```

Используется стратегия `STRATEGY_KEEP_ONLY_LATEST` — при перегрузке пропускаются старые кадры, обрабатывается только последний.

### 4. Анализ кадра (CameraAnalyzer)

```kotlin
val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
recognizer.process(inputImage)
    .addOnSuccessListener { visionText ->
        if (visionText.text.isNotBlank()) onTextDetected(visionText.text)
    }
    .addOnCompleteListener { imageProxy.close() }  // обязательно!
```

`imageProxy.close()` вызывается в `addOnCompleteListener`, чтобы гарантировать освобождение буфера независимо от результата.

### 5. Пауза анализа

Кнопка «Пауза / Старт» переключает `isAnalyzing` в ViewModel. `LaunchedEffect(isAnalyzing)` реагирует на изменение:

```kotlin
if (isAnalyzing) imageAnalysis.setAnalyzer(executor, cameraAnalyzer)
else             imageAnalysis.clearAnalyzer()
```

Камера остаётся привязанной — превью продолжает работать, ML Kit просто не получает кадры.

### 6. Копирование текста

Кнопка «Копировать в буфер обмена» доступна только если `recognizedText.isNotBlank()`. Использует системный `ClipboardManager`.

---

## Поддерживаемые языки

ML Kit `TextRecognizerOptions.DEFAULT_OPTIONS` использует **встроенную** модель, которая покрывает:

- Латиница (en, de, fr, es, pt, it, …)
- Кириллица (ru, uk, bg, …)
- Цифры и общие символы пунктуации

Модель работает **полностью офлайн**, дополнительная загрузка не требуется.

---

## Ограничения

| Ограничение | Подробнее |
|-------------|-----------|
| Только задняя камера | `CameraSelector.DEFAULT_BACK_CAMERA` |
| Только латиница + кириллица | Для CJK/арабского нужен отдельный модуль ML Kit |
| Android 11+ (minSdk 31) | Определено настройками проекта |
| Нет сохранения результата | Текст хранится только в памяти ViewModel |

---

## Возможные улучшения

- Добавить кнопку «Сохранить в файл».
- Подсвечивать распознанные блоки текста поверх превью (`Canvas` + `BoundingBox` из ML Kit).
- Поддержать переднюю камеру через `CameraSelector.DEFAULT_FRONT_CAMERA`.
- Добавить выбор модели языка (CJK, Devanagari и т.д.) через `BarcodeScanner` / специализированные `TextRecognizerOptions`.
