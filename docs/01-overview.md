# 1. The Problem and the Pipeline

> **In this chapter:** why copying a business card into a phone is harder for a computer than it looks, the five stages the app uses to do it, and why every stage runs on the phone itself.

## 1.1 The task

A business card carries a handful of facts: a name, a job title, a company, one or two phone numbers, an email address, a postal address and perhaps a website. Typing them into a phone takes a minute or two and is easy to get wrong, one digit in a phone number or one letter in an email address.

<p align="center">
  <img src="screenshots/card.png" width="440" alt="Sample business card with a name, job title, address, phone number and email">
</p>

A person reads this card instantly. For a program, the photo is only a grid of coloured pixels. Two separate problems stand between those pixels and a saved contact:

1. **Which characters are printed on the card?** The program has to find the text in the image and decide what each letter is. This is *optical character recognition* (OCR).
2. **What do those characters mean?** Even with perfect text, the program still has to work out that `+ 5 48 300 4565` is a phone number, that `stella@techna.com` is an email address, and that the two lines starting `5050 Upper Lima Road` together form a postal address. This is *entity extraction*.

Cards make both problems harder. Layouts vary from card to card, fonts can be decorative, logos sit next to text, and the photo may be tilted, shadowed or slightly out of focus.

## 1.2 The pipeline

The app solves the task as a chain of five stages. Each stage hands its output to the next.

```mermaid
flowchart LR
    subgraph P["On the phone"]
        A["1. Capture<br/>photo of the card"] --> B["2. Recognise<br/>pixels to text"]
        B --> C["3. Extract<br/>text to labelled entities"]
        C --> D["4. Review<br/>user checks the form"]
    end
    D --> E[("5. Save<br/>address book")]
```

| Stage | Input | Output | Chapter |
|---|---|---|---|
| 1. Capture | What the camera sees | An image file | [2](02-camera-capture.md) |
| 2. Recognise | The image file | All the text on the card, line by line | [3](03-text-recognition.md) |
| 3. Extract | The text | Phone numbers, email, address, website, dates | [4](04-entity-extraction.md) |
| 4. Review | The labelled entities | A checked, completed form | [5](05-app-structure.md) |
| 5. Save | The form | A contact in the phone's address book | [5](05-app-structure.md) |

The review step matters because machine learning models make mistakes, and a contact with a wrong digit is worse than no contact. Showing the result as an editable form, with the full recognised text above it, lets the user catch and fix errors before anything is saved.

## 1.3 What the user sees

<p align="center">
  <img src="screenshots/camera.png" width="170" alt="Camera screen">
  <img src="screenshots/scanning.png" width="170" alt="Progress dialog">
  <img src="screenshots/result.png" width="170" alt="Filled form">
  <img src="screenshots/save.png" width="170" alt="Add-contact screen">
  <img src="screenshots/saved.png" width="170" alt="Saved contact">
</p>

From left to right:

1. **Camera.** A full-screen preview with a red shutter button and a **Change Language** button. A short message reminds the user to point the camera at the card.
2. **Reading.** A progress animation covers the screen while the photo is saved and the text is recognised.
3. **Form.** The recognised text appears in a panel at the top. Below it, the fields for name, mobile number, home phone, email, address, website and date are filled with whatever the extractor found.
4. **Add contact.** After the user types the name and taps **Save as Contact**, Android's own add-contact screen opens, already filled in.
5. **Saved.** The contact is in the address book like any other.

## 1.4 Why everything runs on the phone

Both machine learning stages could have been done by sending the photo to a server. The app does them on the device instead, with Google's ML Kit, which brings three advantages:

- **Privacy.** A business card holds someone else's personal details. On the device, the photo and its text never leave the phone.
- **Speed.** There is no upload and no waiting on a network round trip.
- **Offline use.** Once the extraction model for a language has been downloaded, scanning works with no connection at all.

The cost is that the models must be small enough to fit and run on a phone. ML Kit provides models that Google has already trained and compressed for this, so the app can use them through a short API instead of training its own.

## 1.5 Building blocks

| Need | Choice | Why |
|---|---|---|
| Camera access | CameraX | Handles device differences and lifecycles that the raw camera2 API leaves to the developer |
| OCR | ML Kit Text Recognition | Pre-trained, on-device, a single call per image |
| Meaning | ML Kit Entity Extraction | Recognises phone numbers, emails, addresses and more, in many languages |
| Screens | One activity, two fragments, Jetpack Navigation | A simple two-screen flow with typed arguments between screens |
| Saving | An `ACTION_INSERT` intent to the Contacts app | Reuses the familiar add-contact screen and needs no contacts permission |

The next chapter follows the first stage: getting a good photo of the card.

---

[Guide contents](README.md) · Next: [2. Capturing the card](02-camera-capture.md)
