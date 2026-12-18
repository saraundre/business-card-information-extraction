# 5. App Structure and Saving the Contact

> **In this chapter:** how the app's screens are organised, how data travels from one screen to the next, how a contact is saved without any contacts permission, and what the app asks of the user's privacy.

## 5.1 One activity, two fragments

An Android app is built from **activities**, each a window the system can open, and **fragments**, reusable pieces of a screen that live inside an activity. Older apps often used one activity per screen. The modern pattern, used here, is a single activity that swaps fragments in and out.

```mermaid
flowchart TB
    subgraph A["MainActivity"]
        H["NavHostFragment<br/>(swaps screens)"]
    end
    H --> C["CameraFragment<br/>start screen"]
    H --> D["DisplayInfoFragment<br/>contact form"]
    C -. "bottom sheet" .-> L["ChangeLanguage"]
    C -->|"action_cameraFragment_to_DisplayinfoFragment<br/>text, language"| D
```

| Component | Role |
|---|---|
| `MainActivity` | Hosts the screens and asks for the camera permission at launch |
| `CameraFragment` | Preview, capture, language choice, hand-off to OCR |
| `DisplayInfoFragment` | Entity extraction, the editable form, saving |
| `ChangeLanguage` | Bottom sheet listing the ten languages |
| `TextAnalyser` | Runs ML Kit text recognition on one image |
| `LanguagesAdapter` | Shows the language list in a `RecyclerView` |
| `ProgressDialog` | The animated "Extracting Text" dialog |

## 5.2 The navigation graph

The screens and the route between them are declared in one XML file, `res/navigation/frag_transition.xml`, instead of in code. The graph says that the camera is the start screen, that there is one action leading from the camera to the form, and that the form takes two string arguments. The form's entry, simplified:

```xml
<fragment android:id="@+id/DisplayinfoFragment"
    android:name="io.github.saraundre.cardscanner.ui.DisplayInfoFragment">
    <argument android:name="text" app:argType="string" />
    <argument android:name="language" app:argType="string" />
</fragment>
```

Keeping the flow in one file makes it easy to see the whole app at a glance, and Android Studio can draw it as a diagram.

## 5.3 Passing data between screens

When recognition succeeds, the camera screen navigates to the form and passes the text and the language in a `Bundle`, Android's key-value container:

```kotlin
findNavController().navigate(
    R.id.action_cameraFragment_to_DisplayinfoFragment,
    Bundle().apply {
        putString("text", result)
        putString("language", currentLanguage)
    })
```

On the other side, the form reads them through **Safe Args**, a Gradle plugin that generates a typed class from the arguments in the navigation graph:

```kotlin
private val args: DisplayInfoFragmentArgs by navArgs()
// args.text and args.language are plain Kotlin strings
```

The keys in the bundle match the argument names in the graph, which is what lets the generated class find them.

## 5.4 Views without lookups

Each layout file generates a **ViewBinding** class, such as `FragmentDisplayInfoBinding` for `fragment_display_info.xml`. The binding holds a typed reference to every view with an ID, so the code writes `binding.tvemail` instead of searching the layout at run time. A typo in a view name becomes a compile error instead of a crash.

## 5.5 Saving the contact

There are two ways an app can add a contact on Android:

| Approach | How | Permission needed |
|---|---|---|
| Write directly | Insert rows into the Contacts Provider database | `WRITE_CONTACTS`, which the user must grant |
| Ask the Contacts app | Send an `ACTION_INSERT` intent with the details | None |

The app uses the second. The Contacts app opens its own add-contact screen, already filled in, and the user confirms there. The app never touches the address book itself, which is safer and needs no extra permission.

```mermaid
sequenceDiagram
    actor U as User
    participant F as DisplayInfoFragment
    participant A as Android
    participant K as Contacts app
    U->>F: tap Save as Contact
    F->>F: name and mobile number present?
    alt missing
        F-->>U: "Name and Phone number are mandatory"
    else present
        F->>A: startActivity(ACTION_INSERT intent)
        A->>K: open add-contact screen
        K-->>U: pre-filled form
        U->>K: Save
    end
```

Before building the intent, the app checks that the name and the mobile number are not empty, and asks the user to complete them if either is missing. The intent, in simplified form:

```kotlin
val intent = Intent(ContactsContract.Intents.Insert.ACTION).apply {
    type = ContactsContract.RawContacts.CONTENT_TYPE
    putExtra(Insert.NAME, name)
    putExtra(Insert.EMAIL, email)
    putExtra(Insert.EMAIL_TYPE, Email.TYPE_WORK)
    putExtra(Insert.PHONE, mobile)
    putExtra(Insert.PHONE_TYPE, Phone.TYPE_MOBILE)
    putExtra(Insert.SECONDARY_PHONE, home)
    putExtra(Insert.SECONDARY_PHONE_TYPE, Phone.TYPE_HOME)
}
startActivity(intent)
```

| Form field | Saved to the contact as |
|---|---|
| Name | Name |
| Mobile Number | Phone |
| Home Phone | Second phone |
| Email | Email |

The address, website and date stay on the form for the user to copy if needed; passing them on is listed as an extension in [chapter 6](06-testing-and-extensions.md).

## 5.6 Permissions and privacy

The app asks for one permission: **camera**, requested when it starts. If the user declines, a message explains that the camera is needed to scan cards.

| Data | Where it goes |
|---|---|
| The photo | The app's private cache directory, unreadable by other apps |
| The recognised text | Memory only, then the form on screen |
| The extracted details | The form, and the Contacts app if the user saves |
| Network | Used only to download an extraction model the first time a language is chosen |

Both machine learning stages run on the phone. No photo and no text from the card is sent to a server.

---

Previous: [4. Finding the meaning](04-entity-extraction.md) · [Guide contents](README.md) · Next: [6. Testing, limits and next steps](06-testing-and-extensions.md)
