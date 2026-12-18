# 6. Testing, Limits and Next Steps

> **In this chapter:** how the app was tested on a real phone, where its current design stops, and how it could be taken further.

## 6.1 Testing on a device

Camera and machine learning code can only be judged properly on real hardware, with real cards under real light. The app was tested on an Android phone in five recorded runs, using cards with different layouts and languages:

| Run | What was checked |
|---|---|
| 1 | The camera permission request, text recognition, entity extraction, and the prompt asking for a name and phone number |
| 2 | Cards held at different angles and alignments, and the "No Text Detected" path |
| 3 | Saving a contact whose name has first, middle and last parts |
| 4 | Extraction quality on a further card layout |
| 5 | A German-language card, with the language picker and its confirmation message |

The screenshots in this guide show a sample card template with placeholder details.

## 6.2 Where the design stops

| Area | Current behaviour |
|---|---|
| Name | Not detected; ML Kit has no entity type for personal names, so the user types it |
| Job title and company | Shown in the raw text panel only |
| Scripts | Latin script only, so cards printed in Cyrillic, Chinese, Arabic or other scripts are not read |
| Phone numbers | Two at most are placed in fields; any further numbers are not listed |
| Saved fields | Name, two phone numbers and email; address, website and date stay on the form |
| Capture | One still photo per attempt; there is no live guidance before the shutter is pressed |
| Stored photos | Kept in the app's cache until Android clears it |

## 6.3 Extensions

**Detect the name.** Names on business cards are usually the largest text, near the top. The bounding boxes in ML Kit's OCR result (chapter 3) give the size and position of each line, so a rule such as "the tallest line that is not an entity" would often find the name. A small on-device named entity recognition model would be a more general approach.

**Read more scripts.** ML Kit's newer text recognition offers separate recognizers for Chinese, Devanagari, Japanese and Korean. The app could run the recognizer that matches the chosen language, or try several and keep the result with the most text.

**Save every field.** The `ACTION_INSERT` intent also accepts a postal address, a company and a job title, and further data rows such as a website can be passed as a list. Filling these would make the saved contact as complete as the form.

**Guide the capture.** CameraX's `ImageAnalysis` use case delivers preview frames as they arrive. Running a fast text detector on those frames could draw boxes around text in the live preview, and take the photo automatically once the card is steady and in focus.

**Clean up after each scan.** Deleting each photo as soon as recognition finishes would leave no card images on the phone at all.

**Scan in batches.** After a conference, a user may hold a stack of cards. A queue of captures, reviewed one after another, would save repeating the whole flow per card.

## 6.4 Where to go from here

| To learn more about | Start with |
|---|---|
| CameraX | Android Developers, *CameraX overview* |
| ML Kit text recognition | Google ML Kit, *Text recognition v2* |
| ML Kit entity extraction | Google ML Kit, *Entity Extraction* |
| OCR in general | Smith, R. (2007), *An Overview of the Tesseract OCR Engine*, ICDAR |
| Named entity recognition | Jurafsky, D. and Martin, J. H., *Speech and Language Processing*, chapter on sequence labelling |
| Jetpack Navigation | Android Developers, *Navigation component* |

---

Previous: [5. App structure and saving the contact](05-app-structure.md) · [Guide contents](README.md)
