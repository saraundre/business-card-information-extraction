# 2. Capturing the Card

> **In this chapter:** how Android apps talk to the camera, what CameraX adds, how the app picks an aspect ratio, and how it keeps the screen responsive while a photo is taken and processed.

## 2.1 Why a camera library

Android's low-level camera API, camera2, exposes the hardware in great detail: capture sessions, request builders, surfaces, image readers. It is powerful, but phones differ widely in their cameras, and an app that uses camera2 directly has to handle those differences itself. It also has to open and close the camera at exactly the right moments, or the camera stays locked when the user switches apps.

**CameraX** is the Jetpack library built on top of camera2 to remove that burden. It offers three ideas:

| Idea | Meaning |
|---|---|
| **Use cases** | Ready-made building blocks for common jobs: `Preview` (show the live image), `ImageCapture` (take a photo), `ImageAnalysis` (process frames as they arrive) |
| **Lifecycle binding** | Use cases are tied to a screen's lifecycle. CameraX opens the camera when the screen becomes visible and releases it when the screen goes away |
| **Device compatibility** | CameraX carries fixes for known device quirks, so the same code behaves the same on different phones |

```mermaid
flowchart TB
    subgraph App["CameraFragment"]
        P["Preview use case"]
        I["ImageCapture use case"]
    end
    App -->|bindToLifecycle| X["CameraX<br/>ProcessCameraProvider"]
    X --> C2["camera2 API"]
    C2 --> H[("Camera hardware")]
    P -.->|live frames| V["PreviewView on screen"]
    I -.->|photo| F["Image file in cache"]
```

## 2.2 Starting the camera

`CameraFragment.startCamera()` sets everything up once the preview view has been laid out on the screen.

1. **Measure the screen** and choose the aspect ratio closest to it (section 2.3).
2. **Select the back camera** with a `CameraSelector`.
3. **Ask for the camera provider.** `ProcessCameraProvider.getInstance()` returns a future, because connecting to the camera service takes a moment. The rest of the setup runs in a listener once it is ready.
4. **Build the two use cases.** `Preview` sends frames to the `PreviewView` on screen. `ImageCapture` is set to `CAPTURE_MODE_MINIMIZE_LATENCY`, which favours a quick shot over maximum processing; for printed text, a fast and steady capture matters more than fine photographic quality.
5. **Bind them to the fragment's lifecycle**, after unbinding anything left from before.
6. **Set the zoom** to the middle of the camera's range with `setLinearZoom(0.5f)`.

```kotlin
val camera = cameraProvider.bindToLifecycle(
    this, cameraSelector, preview, imageCapture
)
cameraControl = camera.cameraControl
cameraControl.setLinearZoom(0.5f)
```

Because the use cases are bound to the fragment, the app has no code for releasing the camera. When the user leaves the screen, CameraX does it.

## 2.3 Choosing the aspect ratio

Camera sensors produce images in a few standard shapes, mainly 4:3 and 16:9. Phone screens come in many shapes. If the preview's shape does not match the screen's, the image is either stretched or surrounded by black bars.

The app measures the screen and picks whichever standard ratio is closer:

```kotlin
private fun aspectRatio(width: Int, height: Int): Int {
    val previewRatio = max(width, height).toDouble() / min(width, height)
    if (abs(previewRatio - RATIO_4_3_VALUE) <= abs(previewRatio - RATIO_16_9_VALUE)) {
        return AspectRatio.RATIO_4_3
    }
    return AspectRatio.RATIO_16_9
}
```

**Worked example.** A phone with a 1080 × 2340 pixel screen:

| Step | Value |
|---|---|
| Screen ratio | 2340 / 1080 = 2.17 |
| Distance to 4:3 (1.33) | 0.83 |
| Distance to 16:9 (1.78) | 0.39 |
| Chosen | 16:9 |

The same ratio, and the screen's current rotation, are given to both `Preview` and `ImageCapture`, so the photo has the same framing the user saw in the preview.

## 2.4 Taking the photo

When the user taps the shutter, `takePicture()` runs:

1. The progress dialog appears, so the user knows the tap registered.
2. A file name is built from the current time, down to the millisecond, for example `2022-04-11-14-03-27-512.png`. A fresh name for every capture means one photo never overwrites another.
3. The file is created in a folder called `OCR` inside the app's **private cache directory**. Other apps cannot read this folder, and Android may clear it when storage runs low.
4. `ImageCapture.takePicture()` writes the photo to that file and calls back when it is done.

```kotlin
imageCapture.takePicture(outputFileOptions, executor,
    object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
            // hand the file to text recognition (chapter 3)
        }
        override fun onError(exception: ImageCaptureException) {
            progressDialog.dismiss()
        }
    })
```

## 2.5 Keeping the screen responsive

Android draws the screen and handles taps on one thread, the **main thread**. Anything slow done on that thread freezes the app. Saving a photo and running OCR are both slow by that standard, so the app moves them elsewhere.

```mermaid
sequenceDiagram
    participant M as Main thread
    participant E as Capture executor
    participant IO as IO coroutine
    participant K as ML Kit
    M->>M: tap: show progress dialog
    M->>E: takePicture()
    E->>E: callback: image file saved
    E->>IO: launch recognition
    IO->>K: process(image)
    K-->>M: result delivered on main thread
    M->>M: dismiss dialog, show form or "No Text Detected"
```

| Work | Where it runs |
|---|---|
| Drawing, taps, the progress animation | Main thread |
| Writing the photo to disk | CameraX's own threads |
| The "photo saved" callback | A single-thread executor owned by the fragment |
| Loading the image and starting recognition | A Kotlin coroutine on `Dispatchers.IO` |
| The recognition model itself | ML Kit's own worker threads |
| Showing the result | Back on the main thread, where ML Kit delivers its callbacks |

The progress dialog is set as not cancellable, so a stray tap cannot dismiss it halfway through and leave the user unsure whether the scan is still running.

## 2.6 Getting a good capture

OCR quality depends heavily on the photo. A few habits help:

- Fill most of the frame with the card, flat and square to the camera.
- Avoid glare from glossy cards and shadows from the phone itself.
- Hold still for the moment of capture.

The next chapter looks at what happens to the photo once it has been saved.

---

Previous: [1. The problem and the pipeline](01-overview.md) · [Guide contents](README.md) · Next: [3. Reading the text](03-text-recognition.md)
