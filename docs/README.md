# Technical Guide

This guide explains how the Business Card Scanner works, from the ideas behind it to the code that implements them. Each chapter covers one stage of the pipeline: first the concepts, in plain terms, and then how the app in [`CardScanner/`](../CardScanner) puts them to work.

No background in machine learning or Android is assumed. Some familiarity with Kotlin helps for the code excerpts.

## Chapters

| # | Chapter | Covers |
|---|---|---|
| 1 | [The problem and the pipeline](01-overview.md) | Why cards are hard to digitise, the five stages, why everything runs on the phone |
| 2 | [Capturing the card](02-camera-capture.md) | CameraX use cases, lifecycles, aspect ratio, threads |
| 3 | [Reading the text](03-text-recognition.md) | How OCR works, ML Kit's result structure, what makes recognition fail |
| 4 | [Finding the meaning](04-entity-extraction.md) | Entity extraction, language models, mapping entities to form fields |
| 5 | [App structure and saving the contact](05-app-structure.md) | Single-activity navigation, passing data between screens, the contacts intent, permissions |
| 6 | [Testing, limits and next steps](06-testing-and-extensions.md) | How the app was tested, known limits, ideas for extension |

## The system in one page

```mermaid
sequenceDiagram
    actor U as User
    participant C as CameraFragment
    participant T as TextAnalyser
    participant D as DisplayInfoFragment
    participant K as Android Contacts
    U->>C: tap shutter
    C->>C: save photo to private cache
    C->>T: image file
    T->>T: ML Kit text recognition
    T-->>C: recognised text
    C->>D: navigate with text + language
    D->>D: download language model (first time only)
    D->>D: ML Kit entity extraction
    D-->>U: form with phone, email, address, URL, date
    U->>D: type name, tap Save
    D->>K: ACTION_INSERT intent
    K-->>U: pre-filled add-contact screen
```

| Stage | Component | Library |
|---|---|---|
| Capture | `CameraFragment` | CameraX |
| Recognise | `TextAnalyser` | ML Kit Text Recognition (Latin script) |
| Extract | `DisplayInfoFragment` | ML Kit Entity Extraction |
| Choose language | `ChangeLanguage` | ML Kit language constants |
| Save | `DisplayInfoFragment` | Android Contacts Provider, through an intent |

## Glossary

| Term | Meaning |
|---|---|
| **OCR** | Optical character recognition: turning a picture of text into characters a program can work with. |
| **Text detection** | The first half of OCR: finding where in the image the text is. |
| **Text recognition** | The second half of OCR: deciding which characters each detected region contains. |
| **Entity** | A piece of text with a known meaning, such as a phone number, an email address or a date. |
| **Entity extraction** | Finding entities in free text and labelling their type. |
| **Annotation** | One span of text that the extractor has labelled, with the entity or entities it might be. |
| **ML Kit** | Google's library of pre-trained machine learning models for mobile apps. Its models run on the device. |
| **CameraX** | The Jetpack library that wraps Android's camera2 API in simpler, lifecycle-aware building blocks. |
| **Use case** | A CameraX building block for one job: showing a preview, taking a photo or analysing frames. |
| **Lifecycle** | The states an Android screen goes through (created, started, resumed, stopped, destroyed). Lifecycle-aware code starts and stops itself as those states change. |
| **Fragment** | A reusable piece of an Android screen with its own lifecycle. This app has two: the camera and the form. |
| **Navigation graph** | An XML file listing the app's screens and the routes between them. |
| **Safe Args** | A Gradle plugin that generates type-safe classes for the arguments passed between screens. |
| **Intent** | A message asking Android, or another app, to do something, such as "insert this contact". |
