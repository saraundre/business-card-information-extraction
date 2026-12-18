# 4. Finding the Meaning

> **In this chapter:** what entity extraction is, which kinds of entity ML Kit can find, why the language setting matters, and how the app turns ML Kit's labels into a filled-in contact form.

## 4.1 Text is not yet data

After OCR, the app has the card's text:

```
STELLA
LARGO ORBEGOSO
Account Manager
5050 Upper Lima Road,
Sizzle Beach, Lima, Peru, 950879
+ 5 48 300 4565
stella@techna.com
```

A contact needs fields, not lines. The program has to decide that the sixth line is a phone number, that the seventh is an email address, and that the fourth and fifth lines together form one postal address.

Simple rules get part of the way. An email address almost always contains `@`, so a pattern can find it. Phone numbers and addresses are much harder. Their formats change from country to country: spaces, dashes, brackets, country codes, postcodes before or after the city. A single line such as `5050 Upper Lima Road,` gives no sign by itself of whether it starts an address. Hand-written rules for every format in every country quickly become unmanageable.

**Entity extraction** solves this with a trained model. It reads free text and marks the spans that carry a known kind of meaning, called **entities**, with their type.

```mermaid
flowchart LR
    T["Recognised text"] --> E["Entity extractor<br/>(language model)"]
    E --> A1["'+ 5 48 300 4565'<br/>PHONE"]
    E --> A2["'stella@techna.com'<br/>EMAIL"]
    E --> A3["'5050 Upper Lima Road,<br/>Sizzle Beach, ...'<br/>ADDRESS"]
```

The idea is close to *named entity recognition*, a classic task in natural language processing, which finds names of people, places and organisations. ML Kit's extractor focuses on a different set: structured, practical items such as phone numbers, addresses and dates.

## 4.2 What ML Kit can find

ML Kit's entity extraction recognises eleven types of entity:

| Entity type | Example (from ML Kit's documentation) | Used by this app |
|---|---|---|
| Address | `350 third street, Cambridge MA` | Yes |
| Date and time | `2019/09/29`, `let's meet tomorrow at 6pm` | Yes |
| Email address | `entity-extraction@google.com` | Yes |
| Phone number | `(555) 225-3556` | Yes |
| URL | `www.google.com` | Yes |
| Flight number | `LX37` | Raw text panel |
| IBAN | `CH52 0483 0000 0000 0000 9` | Raw text panel |
| ISBN | `978-1101904190` | Raw text panel |
| Money and currency | `$12`, `25 USD` | Raw text panel |
| Payment card | `4111 1111 1111 1111` | Raw text panel |
| Tracking number | `1Z204E380338943508` | Raw text panel |

Two points from Google's documentation shape how the app behaves:

- **The extractor favours precision over recall.** It would rather miss an entity than label something wrongly. On a card, this means a field may sometimes stay empty, but what does get filled in is usually right. The user can fill a gap from the raw text.
- **Personal names are not an entity type.** The extractor cannot say which words on the card are the person's name, so the app leaves the name field for the user to type.

## 4.3 Why the language matters

ML Kit provides a separate extraction model for each supported language. Google notes that the ability to detect addresses and phone numbers depends on the language selected: a German address puts the house number after the street name, a French phone number is written in pairs of digits, and a model trained on one country's conventions can miss another's.

The app offers ten languages, chosen from the camera screen through the **Change Language** button:

| | | | | |
|---|---|---|---|---|
| English (US, UK) | French | German | Spanish | Portuguese |
| Italian | Dutch | Polish | Turkish | Russian |

The language list opens as a bottom sheet. When the user taps a language, the app maps its name to ML Kit's constant for it, keeps the choice on the camera screen, and confirms it with a short message. The language travels with the recognised text to the form screen. English is the default.

Models are not bundled with the app; they are downloaded the first time each language is used. The flow, followed by the code in simplified form:

```mermaid
flowchart TD
    S["Form screen opens"] --> D{"Model for this<br/>language on the phone?"}
    D -- yes --> A["annotate(text)"]
    D -- no --> N["Download model<br/>(needs internet, once)"]
    N -->|success| A
    N -->|failure| F["'Model Download failed'"]
    A -->|success| M["Fill the form"]
    A -->|failure| G["'Entity Extraction failed'"]
```

```kotlin
entityExtractor = EntityExtraction.getClient(
    EntityExtractorOptions.Builder(args.language).build()
)

entityExtractor.downloadModelIfNeeded()
    .addOnSuccessListener {
        val params = EntityExtractionParams.Builder(args.text).build()
        entityExtractor.annotate(params)
            .addOnSuccessListener { annotations -> categoriesEntities(annotations) }
    }
```

`downloadModelIfNeeded()` does nothing if the model is already on the phone, so the same code serves the first scan and every scan after it.

## 4.4 From annotations to form fields

`annotate()` returns a list of **annotations**. Each annotation is one span of the text, such as `stella@techna.com`, together with the entity or entities it could be. The app walks through every annotation and every entity inside it, and routes each one by type. In simplified form, with the view names shortened:

```kotlin
when (entity.type) {
    Entity.TYPE_ADDRESS   -> address.append(annotation.annotatedText)
    Entity.TYPE_DATE_TIME -> date.append(annotation.annotatedText)
    Entity.TYPE_EMAIL     -> email.setText(annotation.annotatedText)
    Entity.TYPE_PHONE     -> if (mobile.isEmpty()) mobile.setText(annotation.annotatedText)
                             else if (home.isEmpty()) home.setText(annotation.annotatedText)
    Entity.TYPE_URL       -> url.setText(annotation.annotatedText)
    else                  -> rawText.append(annotation.annotatedText + "\n")
}
```

| Entity | Field | Rule |
|---|---|---|
| Phone | Mobile Number | The first phone number found |
| Phone | Home Phone | The second phone number found |
| Email | Email | Set, so a later email replaces an earlier one |
| Address | Address | Appended |
| URL | URL | Set |
| Date and time | Date & Time | Appended |
| Anything else | Raw text panel | Listed under "Other Entities" |

*Set* replaces whatever the field held, so only the last email or URL found is kept. *Append* adds to the field, so every address or date found is kept, one after another.

## 4.5 Keeping the user in control

The form screen shows three things together:

1. **The raw text panel**, with everything OCR read from the card, followed by any entities that have no field of their own.
2. **The filled fields**, each one editable.
3. **The empty name field**, which the user completes.

```
+--------------------------------------+
| Raw Text                             |
| STELLA                               |
| LARGO ORBEGOSO                       |
| Account Manager                      |
| ...                                  |
| ======= Other Entities =======       |
+--------------------------------------+
| Name           [                   ] |  <- typed by the user
| Mobile Number  [+ 5 48 300 4565    ] |  <- PHONE
| Home Phone     [                   ] |
| Email          [stella@techna.com  ] |  <- EMAIL
| Address        [5050 Upper Lima ...] |  <- ADDRESS
| URL            [                   ] |
| Date & Time    [                   ] |
|          [ Save as Contact ]         |
+--------------------------------------+
```

Nothing the model produces is saved without the user seeing it first. The next chapter follows the tap on **Save as Contact**, and shows how the two screens are wired together.

---

Previous: [3. Reading the text](03-text-recognition.md) · [Guide contents](README.md) · Next: [5. App structure and saving the contact](05-app-structure.md)
