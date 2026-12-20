# Build log

| ID | date | status | missing | notes |
| --- | --- | --- | --- | --- |
| M1 vertical slice (S01, S02) | 2026-12-20 | partial | address (must), no-GPS-fix wording tested only as text, gallery, settings, EXIF | Code written in a session with no Android SDK and no Kotlin compiler. **Never compiled, never run on a device.** Only the text formatting was checked, by repeating the same patterns in Java. |

## Known gaps in M1

- Address from Geocoder is not there yet, though it is a must-have.
- Front camera: the saved photo is not mirrored, while the preview is. Check how it feels and decide.
- Stamp is drawn from the camera's JPEG decoded to a Bitmap. Very large photos may hit memory limits on low-end phones. Needs a test on a real device.
- No Room database yet. Captures are only in MediaStore.
- Screenshots for replica-diff do not exist, since there is no original screenshot to compare to.

## First run checklist (on your machine)

1. Open the `gps-camera-clone` folder in Android Studio (Koala or newer). Let Gradle sync. If it asks, accept the suggestion to create the Gradle wrapper.
2. Run on a real phone (Android 8.0+). The emulator can fake a location through Extended controls.
3. Allow camera and location, wait for the chip to show a fix, take a photo, open Pictures/GpsStamp in the gallery.
4. Rotate the phone and take photos in portrait and landscape. The stamp must always be at the bottom and upright.
5. Run the unit tests: `./gradlew test`.
6. Send me any build errors as text and I will fix them.
