# Business Card Scanner: Technical Report

## 1. Summary

Entering contact details from a business card by hand is slow and error-prone. This application automates it on an Android phone. A photo of the card is passed through two machine learning stages, optical character recognition and entity extraction, and the result is a pre-filled contact form that the user reviews and saves to the phone's address book.

Both stages run on the device through Google ML Kit. The card image and its contents are never sent to a server, and once the language model has been downloaded the app works offline.

## 2. Background

Extracting structured data from a business card is a two-step problem:

1. **Optical character recognition (OCR)** turns an image of text into machine-readable characters. Modern OCR uses deep neural networks, typically convolutional layers for visual features and sequence models for character and word prediction.
2. **Entity extraction**, a natural language processing task, reads the recognised text and labels the spans that carry meaning: which string is a phone number, which is an email address, which lines form a postal address.

Building either stage from scratch with OpenCV or TensorFlow Lite requires training data, model tuning and mobile optimisation. ML Kit packages pre-trained, mobile-optimised models for both behind a small API, which lets the application focus on the capture flow, the data mapping and the user experience.

## 3. Architecture

```
+-----------------+     +--------------------+     +---------------------+     +----------------+
| CameraFragment  | --> | TextAnalyser       | --> | DisplayInfoFragment | --> | Android        |
| preview+capture |     | ML Kit OCR         |     | entity extraction   |     | Contacts app   |
+-----------------+     +--------------------+     | + contact form      |     | (Insert intent)|
        ^                                          +---------------------+     +----------------+
        |
+-----------------+
| ChangeLanguage  |  selects the entity extraction language
+-----------------+
```

The app is a single activity, `MainActivity`, hosting two fragments connected by a Jetpack Navigation graph. The camera fragment passes the recognised text and the chosen language to the form fragment as Safe Args.

## 4. Modules

### 4.1 Camera

`CameraFragment` is built on CameraX, which wraps the camera2 API in lifecycle-aware use cases.

- Two use cases are bound to the fragment's lifecycle: **Preview**, which streams the back camera into the view finder, and **ImageCapture**, configured for minimum latency.
- The target aspect ratio is chosen at start-up by comparing the screen's ratio with 4:3 and 16:9 and picking the closer one, so the preview fills the screen without distortion.
- A linear zoom of 0.5 is applied when the camera starts.
- Each capture is written to a timestamped PNG in the app's private cache directory, which other apps cannot read.
- A custom progress dialog with a loading animation is shown from the moment of capture until recognition finishes.
- Capture runs on a dedicated single-thread executor and recognition on a background coroutine, so the interface stays responsive.

### 4.2 Text recognition

`TextAnalyser` loads the captured file as an ML Kit `InputImage` and runs it through the on-device Latin-script text recognizer. On success the full text is returned through a callback. If no text is found the user sees a "No Text Detected" message and stays on the camera screen; otherwise the app navigates to the form.

### 4.3 Entity extraction

`DisplayInfoFragment` creates an ML Kit entity extractor for the selected language. On first use for a language the model is downloaded (`downloadModelIfNeeded`), after which extraction runs entirely on the device.

The extractor annotates the text, and each entity is routed to its field:

| Entity type | Form field |
|---|---|
| Phone | Mobile number; a second number goes to Home phone |
| Email | Email |
| Address | Address |
| URL | Website |
| Date and time | Date |
| Any other entity | Appended to the raw-text panel for reference |

The raw recognised text is shown above the form, so the user can copy anything the extractor did not classify.

### 4.4 Language selection

A dialog lists ten languages supported by ML Kit entity extraction: English, Portuguese, Dutch, French, German, Italian, Polish, Russian, Spanish and Turkish. The choice is held by the camera fragment, confirmed with a snackbar, and passed with the text to the extraction stage. Language matters because phone number and address formats differ by country.

### 4.5 Contact saving

The Save button validates that a name and a mobile number are present, then builds an `ACTION_INSERT` intent for Android's Contacts Provider with the name, work email, mobile number and second phone number. Android's own add-contact screen opens pre-filled, so the user confirms the entry in a familiar interface and the contact is stored in the device's central address book.

## 5. Privacy and offline use

- Recognition and extraction run on the device. No image or text leaves the phone.
- Captured images are kept in the app's private cache.
- The only network use is the one-time download of an entity extraction model per language.

## 6. Testing

The app was tested on an Android phone in five recorded runs, using cards with different layouts and languages:

1. Camera permission flow, text recognition, entity extraction, and the prompt asking for a name and phone number
2. Cards at different alignments, and the "no text detected" path
3. Saving a contact whose name has first, middle and last parts
4. Extraction quality on a further card layout
5. A German-language card, together with the language picker and its confirmation message

The README screenshots show a sample card template with placeholder details.

## 7. Possible extensions

- Detect the person's name automatically. ML Kit entity extraction does not label personal names, so the name is currently typed by the user.
- Add ML Kit's dedicated recognizers for Chinese, Devanagari, Japanese and Korean scripts.
- Save the address and website to the contact as well as the phone numbers and email.
- Add a live ImageAnalysis use case so text is highlighted in the preview before capture.

## 8. Tech stack

Kotlin 1.6, Android Gradle Plugin 7.1, compile and target SDK 32, minimum SDK 21. CameraX, ML Kit Text Recognition, ML Kit Entity Extraction, Jetpack Navigation with Safe Args, ViewBinding, RecyclerView with AsyncListDiffer, Material Components, Kotlin coroutines, Android-SpinKit.
