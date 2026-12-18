# Business Card Scanner for Android

An Android application, written in Kotlin, that converts a photo of a business card into a phone contact. The card is read on the device with Google ML Kit: the app recognises the printed text, identifies phone numbers, email addresses, postal addresses, web links and dates, and presents them in an editable contact form.

<p align="center">
  <img src="docs/screenshots/camera.png" width="180" alt="Camera screen">
  <img src="docs/screenshots/scanning.png" width="180" alt="Reading the card">
  <img src="docs/screenshots/result.png" width="180" alt="Extracted details">
  <img src="docs/screenshots/saved.png" width="180" alt="Saved contact">
</p>

## Features

- **Card capture** with a CameraX preview and still capture, lifecycle-aware and sized to the device's screen ratio
- **On-device text recognition** with ML Kit; no network connection or server is needed to read a card
- **Entity extraction** that sorts the recognised text into phone, email, address, website and date fields
- **Ten extraction languages**, switchable from the camera screen: English, French, German, Spanish, Portuguese, Italian, Dutch, Polish, Turkish and Russian
- **Contact saving** through Android's standard add-contact screen, with the name and phone number checked before saving

## Processing pipeline

```
Camera capture  ->  Text recognition  ->  Entity extraction  ->  Contact form  ->  Android Contacts
   (CameraX)          (ML Kit OCR)         (ML Kit, 10 langs)     (editable)       (Insert intent)
```

A full description of each stage, the module structure and the testing is in the [technical report](docs/REPORT.md).

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin, Kotlin coroutines |
| Camera | CameraX (camera2, lifecycle, view) |
| Machine learning | Google ML Kit Text Recognition, ML Kit Entity Extraction |
| UI | Android Jetpack Navigation with Safe Args, ViewBinding, RecyclerView, Material Components |

## Project structure

```
CARD_OCR/app/src/main/java/com/example/a/
  MainActivity.kt              navigation host
  ui/CameraFragment.kt         camera preview, capture, hand-off to recognition
  ui/DisplayInfoFragment.kt    entity extraction, contact form, save
  ui/ChangeLanguage.kt         language picker dialog
  utils/TextAnalyser.kt        ML Kit text recognition
  adapter/LanguagesAdapter.kt  language list
  customviews/ProgressDialog.kt
docs/
  REPORT.md                    technical report
  screenshots/
```

## Getting started

1. Open the `CARD_OCR` folder in Android Studio.
2. Let Gradle sync. The project targets Android Gradle Plugin 7.1 and Kotlin 1.6; newer Android Studio versions may offer an automatic upgrade.
3. Run on a device or emulator with a camera, Android 5.0 (API 21) or later.
4. Grant the camera permission, point the camera at a card and tap the capture button.
