# 3. Reading the Text

> **In this chapter:** what optical character recognition does, the two steps inside it, how ML Kit organises its result, how the app calls it, and why recognition sometimes fails.

## 3.1 From pixels to characters

To a program, a photo is a grid of numbers: one brightness value per pixel for each colour channel. Nothing in that grid says "this is the letter S". **Optical character recognition (OCR)** is the process that turns a picture of text into the text itself.

Early OCR systems compared each character against stored templates of every letter in a given font. That works on clean, typed pages in a known font and breaks on everything else. Modern OCR learns what letters look like from very large numbers of examples, using neural networks, and handles many fonts, sizes and backgrounds.

OCR is usually split into two steps:

```mermaid
flowchart LR
    I["Photo"] --> D["Text detection<br/>where is the text?"]
    D -->|regions| R["Text recognition<br/>what does it say?"]
    R --> T["Text, with positions"]
```

1. **Detection** scans the whole image and marks the regions that contain text, ignoring logos, borders and background. On a business card it would mark the name, the job title, each address line, the phone number and the email, and skip the company logo's artwork.
2. **Recognition** takes each region and reads it as a sequence of characters. Reading a whole word or line at once, instead of one letter at a time, lets the model use context: an unclear character between `stel` and `a` is far more likely to be `l` than `1`.

The app does not implement either step itself. It uses ML Kit's text recognizer, which packages both steps in a model that Google has trained and optimised to run on phones.

## 3.2 How ML Kit organises its result

ML Kit returns more than a string. Its result is a hierarchy that mirrors the layout of the text:

| Level | Meaning (from ML Kit's documentation) | Example from the sample card |
|---|---|---|
| **Block** | A contiguous set of text lines, such as a paragraph or column | The two lines of the name |
| **Line** | A contiguous set of words on the same axis | `5050 Upper Lima Road,` |
| **Element** | A contiguous set of characters, a word in Latin languages | `Upper` |
| **Symbol** | A single character | `U` |

```
 Text
  +-- Block  "Account Manager / 5050 Upper Lima Road, / ..."
  |     +-- Line  "5050 Upper Lima Road,"
  |     |     +-- Element "5050"
  |     |     +-- Element "Upper"  --> Symbols U, p, p, e, r
  |     |     +-- ...
  |     +-- Line  "stella@techna.com"
  +-- Block  "STELLA / LARGO ORBEGOSO"
```

The tree above is an illustration; exactly how lines are grouped into blocks depends on the layout of each card. Each level also carries a bounding box, the rectangle in the image where that text was found. The app uses only the simplest view of the result: `visionText.text`, the full recognised text as a single string, with a line break between lines. That is exactly what the next stage, entity extraction, needs.

## 3.3 The code

`TextAnalyser` is a small class that runs recognition on one image file and reports the result through a callback. Simplified, with error handling trimmed:

```kotlin
class TextAnalyser(
    private val textListener: CameraTextAnalyzerListener,
    private var context: Context,
    private val fromFile: Uri,
) {
    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    fun analyseImage() {
        val image = InputImage.fromFilePath(context, fromFile)
        recognizer.process(image)
            .addOnSuccessListener { visionText -> textListener(visionText.text) }
            .addOnFailureListener { e -> Log.e("text", e.localizedMessage) }
    }
}
```

Step by step:

1. **`TextRecognition.getClient(...)`** returns a recognizer for Latin-script text. The `by lazy` means it is only created the first time it is needed.
2. **`InputImage.fromFilePath(...)`** loads the saved photo into ML Kit's image format.
3. **`recognizer.process(image)`** starts recognition and returns immediately with a *task*, a placeholder for a result that will arrive later.
4. **The success listener** receives the result and passes its text to the camera screen.

The camera screen then makes one decision:

```mermaid
flowchart TD
    R["Recognition result"] --> Q{"Any text?"}
    Q -- no --> N["Dismiss dialog<br/>show 'No Text Detected'<br/>stay on camera"]
    Q -- yes --> Y["Dismiss dialog<br/>open the form with the text<br/>and the chosen language"]
```

If the photo held no readable text, for example because it was blurred or pointed at the wrong thing, the user stays on the camera screen and can try again at once.

## 3.4 Why recognition fails

Recognition is reliable on a clear, flat, well-lit card and degrades as the photo gets worse. The common causes, and what each does to the result:

| Cause | Effect |
|---|---|
| Blur from movement or focus | Characters merge; `rn` may be read as `m` |
| Glare on glossy card stock | Parts of letters disappear |
| Strong tilt or perspective | Lines are split or read out of order |
| Small or thin print | Characters are missed or misread |
| Decorative or script fonts | Unusual letter shapes are misread |
| Text over a busy background | Detection misses the region entirely |

This is the main reason the app shows the full recognised text above the form. If a character has been misread, the user can see it and correct the field before saving.

## 3.5 Scripts

The recognizer used here reads **Latin script**, the alphabet of English, French, German, Spanish, Portuguese, Italian, Dutch, Polish and Turkish. Newer versions of ML Kit add separate recognizers for Chinese, Devanagari, Japanese and Korean scripts. Supporting cards in those scripts is one of the extensions discussed in [chapter 6](06-testing-and-extensions.md).

The text from this stage is still just characters. The next chapter covers how the app works out what they mean.

---

Previous: [2. Capturing the card](02-camera-capture.md) · [Guide contents](README.md) · Next: [4. Finding the meaning](04-entity-extraction.md)
