# Architecture: GPS Map Camera clone (Android, photos only)

Reads recon.md and features.csv. Decisions from the user: core loop only, Android, learning project, video out of scope, mini map with Google Maps using the user's own key (can be skipped at first).

## Stack

| layer | choice | why |
| --- | --- | --- |
| language and UI | Kotlin, Jetpack Compose | the current standard for Android, least boilerplate |
| camera | CameraX (Preview, ImageCapture) | official, handles device differences and rotation |
| location | Fused Location Provider (play-services-location) | official, gives accuracy and fix state |
| address | android.location.Geocoder | no key, built in; falls back to blank offline |
| mini map | Google Maps Static API, user's own key, optional | official; stamp works without it |
| compass | rotation vector sensor via SensorManager | built in |
| storage | MediaStore (Pictures/GpsStamp) | no storage permission needed on current Android |
| EXIF | androidx ExifInterface | writes coordinates and time into the saved JPEG |
| database | Room (SQLite) | one device, no server |
| settings | in the `settings` table | one place, easy to test |
| tests | JUnit for stamp layout logic, Compose UI tests, Espresso-free | |

One module, no backend, no accounts, no analytics. Nothing leaves the phone except the optional map tile request and the address lookup done by the system.

## Schema

See `schema.sql`: 2 tables, `captures` and `settings`. The Template entity from recon is code, not a table: templates are a Kotlin enum plus a layout function (`classic`, `minimal`). A custom builder is out of scope for now.

Access rules: none needed (single user, local). Files are written to the app's own MediaStore folder.

## Navigation and internal interfaces (replaces the API section)

| screen | route | what it does | uses |
| --- | --- | --- | --- |
| S01 Permission | `permission` | explain, request camera and fine location | PermissionState |
| S02 Camera | `camera` | preview, shutter, switch, flash, grid, timer, accuracy chip | CameraController, LocationSource |
| S03 Stamp settings | `settings` | toggles, clock, footer | SettingsRepo |
| S04 Template picker | `templates` | choose template | SettingsRepo |
| S06 Gallery | `gallery` | date-grouped grid | CaptureRepo |
| S07 Detail | `capture/{id}` | image, metadata, share, delete | CaptureRepo |
| S08 Share | system intent | `ACTION_SEND` with the content URI | |

Key functions, each with one job:

- `LocationSource.updates(): Flow<Fix>` where Fix = lat, lng, altitude, accuracy, time, or NoFix.
- `AddressResolver.resolve(lat, lng): String?` runs off the main thread, times out after 3 seconds, returns null on failure.
- `StampRenderer.render(photo: Bitmap, data: StampData, template, options): Bitmap` pure function, draws the overlay on a canvas. This is the part to unit test.
- `CaptureSaver.save(bitmap, data): Capture` writes JPEG to MediaStore, writes EXIF, inserts the row.
- `CaptureRepo` and `SettingsRepo` wrap Room.

## The parts that bite

- **Rotation.** ImageCapture returns pixels plus an EXIF orientation. Apply the rotation to the bitmap first, then draw the stamp, then write orientation as normal. Otherwise the stamp comes out sideways.
- **Stamp scale.** Size text and padding as a fraction of the image width, never in pixels, so a 12 MP and a 50 MP photo look the same.
- **Front camera.** Mirrored preview must not mirror the stamp text.
- **No GPS fix.** The shutter still works. The stamp shows "Location unavailable" and `lat`/`lng` stay null. Never write 0,0.
- **Stale or weak fix.** Show accuracy in meters. Warn above about 50 m. Drop fixes older than about 30 seconds.
- **Address offline.** Geocoder can fail or be slow. Save without it and show blank, do not block the shutter.
- **Time zone.** Store UTC plus the zone id. Print local time with the zone, since the user can travel.
- **Memory.** Large bitmaps. Decode, draw and recycle one at a time and keep the work off the main thread.
- **Permissions.** Handle denied and denied-forever with a button to the system settings. Ask only for fine location while the app is in use. No background location.
- **Map key.** Keep the key out of the repo (local.properties and BuildConfig). Restrict it to the app's package in Google Cloud. Static maps fetch needs internet and costs after the free tier.
- **Privacy.** Photos contain home and work locations. Warn before sharing, and offer "share without location text" later.

## Build order

1. **Vertical slice (ugly is fine):** permission, camera preview, shutter, stamp with lat/lng and time only, save to MediaStore, see it in the system gallery. Proves CameraX, location and the renderer.
2. **Must-haves from features.csv:** accuracy chip, address, switch camera, no-fix handling, Room row per capture.
3. **Should-haves:** stamp toggles, 24 h clock, footer, flash/grid/timer, in-app gallery with date groups, share, delete, mini map.
4. **Could-haves:** EXIF writing, altitude and compass, a second template, logo.

Milestones list: M1 = step 1. M2 = S01, S02 complete, S03 basic. M3 = S06, S07, S08. M4 = the rest.

## Risks, riskiest first

1. Correct stamp rendering at every rotation and resolution.
2. GPS fix quality and permission edge cases across devices.
3. Mini map cost, key handling and offline fallback.

Next step: `/replica-design`.
