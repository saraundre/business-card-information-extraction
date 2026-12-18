# Business Card Scanner for Android

An Android app, written in Kotlin, that turns a photo of a business card into a phone contact. The card is read on the device with Google ML Kit in two stages: text recognition reads the printed characters, and entity extraction picks out the phone numbers, email address, postal address, website and dates. The results fill an editable form that saves straight to the phone's address book.

<p align="center">
  <img src="docs/screenshots/camera.png" width="180" alt="Camera screen with the card in view">
  <img src="docs/screenshots/scanning.png" width="180" alt="Progress dialog while the text is read">
  <img src="docs/screenshots/result.png" width="180" alt="Form filled with the extracted details">
  <img src="docs/screenshots/saved.png" width="180" alt="The new contact in the address book">
</p>

## Features

- **Card capture** with a CameraX preview that matches the screen's aspect ratio and captures with minimum latency
- **On-device text recognition** with ML Kit; the image is never uploaded
- **Entity extraction** that sorts the recognised text into phone, email, address, website and date fields, with anything it cannot place kept in a raw-text panel
- **Ten extraction languages**, switchable from the camera screen: English, French, German, Spanish, Portuguese, Italian, Dutch, Polish, Turkish and Russian
- **Contact saving** through Android's own add-contact screen, so the app needs no contacts permission

## How it works

```mermaid
flowchart LR
    A["Camera<br/>(CameraX)"] -->|image file| B["Text recognition<br/>(ML Kit OCR)"]
    B -->|plain text| C["Entity extraction<br/>(ML Kit, 10 languages)"]
    C -->|phone, email,<br/>address, URL, date| D["Editable<br/>contact form"]
    D -->|insert intent| E[("Android<br/>Contacts")]
```

1. The user points the camera at a card and taps the shutter. The photo is saved to the app's private cache.
2. ML Kit's text recognizer reads every line of printed text in the photo.
3. ML Kit's entity extractor labels the parts of that text that have a known meaning, such as a phone number or an email address. The model for the chosen language is downloaded once, then runs offline.
4. Each labelled entity is placed in its field on the form. The user adds the name, checks the details and taps **Save as Contact**.
5. Android's add-contact screen opens with the details filled in, and the contact is stored in the phone's address book.

The [technical guide](docs/README.md) explains each stage in depth, from the theory behind OCR and entity extraction to the code that drives them.

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin, Kotlin coroutines |
| Camera | CameraX (camera2, lifecycle, view) |
| Machine learning | Google ML Kit Text Recognition, ML Kit Entity Extraction |
| UI | Jetpack Navigation with Safe Args, ViewBinding, RecyclerView, Material Components, Android-SpinKit |
| Platform | Android 5.0 (API 21) and later, compile and target SDK 32 |

## Project structure

```
CardScanner/                     Android Studio project
  app/src/main/java/io/github/saraundre/cardscanner/
    MainActivity.kt              single activity, camera permission
    ui/CameraFragment.kt         preview, capture, hand-off to recognition
    ui/DisplayInfoFragment.kt    entity extraction, contact form, save
    ui/ChangeLanguage.kt         language picker (bottom sheet)
    utils/TextAnalyser.kt        ML Kit text recognition
    adapter/LanguagesAdapter.kt  language list
    customviews/ProgressDialog.kt
  app/src/main/res/navigation/frag_transition.xml   navigation graph
docs/
  README.md                      technical guide: contents and glossary
  01 to 06 *.md                  guide chapters
  screenshots/
```

## Getting started

1. Open the `CardScanner` folder in Android Studio.
2. Let Gradle sync. The project uses Android Gradle Plugin 7.1 and Kotlin 1.6, which need JDK 11; newer versions of Android Studio offer to upgrade the build files automatically.
3. Run the app on a phone or emulator with a camera, running Android 5.0 or later.
4. Allow camera access, point the camera at a card and tap the red shutter button.

The first scan in each language needs an internet connection to download that language's extraction model. After that, scanning works offline.
