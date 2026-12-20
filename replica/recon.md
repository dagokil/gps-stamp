# Recon map: GPS Map Camera (Android)

Scope: core loop only. Take a photo, stamp it with location data, save it, view it in a gallery, share it.
For: learning and experiments, not for release.
Date: 2026-12-20

## Sources

| # | source | URL | notes |
| --- | --- | --- | --- |
| 1 | Play Store listing, GeoSnap: GPS Map Camera | https://play.google.com/store/apps/details?id=com.gpsmapcamera | features, templates, privacy claims |
| 2 | Play Store listing, MapSeal: GPS Camera Timestamp | https://play.google.com/store/apps/details?id=com.map.camera | camera controls, stamp options, video, gallery |
| 3 | Uptodown page for the app | https://com-gpsmapcamera-geotagginglocationonphoto.en.uptodown.com/android/download/1005187995 | identifies the app: package com.gpsmapcamera.geotagginglocationonphoto, version 1.4.37, developer "GPS Map Camera" (autostamper.us), free with ads, 4.1 from 164 reviews, about 200k downloads, XAPK about 31 MB, Apr 2024. No feature list. |
| 4 | Attached `gps-map-camera-1-4-37.xapk` | (user upload) | NOT opened. Recon rules forbid decompiling the binary. Version matches source 3. |

The attached XAPK is the app in source 3 (version 1.4.37). Its own Play Store listing could not be found through search, so its specific features are **not yet confirmed**. Sources 1 and 2 describe similar apps in the same category, and this map uses them as the working feature set. Send screenshots from your own phone (camera, stamp settings, templates, gallery) to confirm which of them this app really has.

## Core loop

Open the camera at a place, press the shutter, and get a photo with the address, coordinates, map thumbnail and date/time burned into the image so anyone can read it without the app.

## Screens

| ID | screen | route / how to reach | purpose | key components | states seen |
| --- | --- | --- | --- | --- | --- |
| S01 | Permission prompt | first launch | ask for camera and location | explainer text, two system dialogs | granted, denied, denied forever |
| S02 | Camera | home | live preview with live stamp overlay | preview, shutter, switch camera, flash, grid, timer, photo/video toggle, GPS accuracy indicator | no GPS fix, weak fix, good fix, flash on, timer counting |
| S03 | Stamp settings | camera, settings icon | choose what the stamp shows | toggles (address, lat/long, mini map, altitude, compass, date/time), 24h clock, custom footer text | defaults, edited |
| S04 | Template picker | camera, template icon | choose stamp layout | template cards (classic, minimal, glass, futuristic), custom builder entry | selected, locked (if paid) |
| S05 | Logo / watermark | settings | add own logo to stamp | image picker, position, size | none, set |
| S06 | Gallery | camera, thumbnail | browse stamped photos by date | date-grouped grid, multi-select | empty, filled, selecting |
| S07 | Photo detail | gallery tap | view photo and metadata | image, coordinates, time, share, delete | normal, delete confirm |
| S08 | Share sheet | S07 share | send via system share | Android share intent | n/a |

## Flows

```
F01 Take a stamped photo
    S01 -> S02 -> (shutter) -> S02 with new thumbnail
    happy path clicks: 1 after setup (shutter)
    edge: no GPS fix (stamp shows no location or waits), airplane mode (no address lookup), permission denied, low storage, rotate device, front camera mirrored text

F02 Change what the stamp shows
    S02 -> S03 -> back to S02 (live preview updates)
    edge: all toggles off, very long custom footer, 12h vs 24h

F03 Pick a template
    S02 -> S04 -> S02
    edge: template needs data that is turned off

F04 Review and share
    S02 -> S06 -> S07 -> S08
    edge: delete the photo, share a photo that was deleted outside the app

F05 Record a video with stamp (should-have)
    S02 (video mode) -> record -> S06
    edge: overlay burned into frames, audio on or off
```

## Components

| component | variants | states | used on |
| --- | --- | --- | --- |
| Shutter button | photo, video record | idle, pressed, recording, disabled | S02 |
| Stamp overlay | one per template | no fix, address pending, complete | S02, S07 |
| Mini map | static map tile image | loading, offline fallback | S02 |
| Toggle row | switch | on, off, disabled | S03 |
| Template card | per template | selected, locked | S04 |
| Photo grid | by date | empty, selecting | S06 |
| Accuracy chip | GPS accuracy in meters | no fix, weak, good | S02 |

## Inferred data model

```
Capture   id, file_uri, type (photo | video), taken_at, lat, lng, altitude, accuracy_m, heading_deg,
          address_text, template_id, stamp_options (json)
          evidence: listings 1 and 2 (stamp contents, gallery with metadata), S06 and S07
          confidence: medium
Settings  stamp toggles, clock_24h, footer_text, logo_uri, default_template_id, timer_seconds, grid_on
          evidence: listing 2 (24h clock, custom footer, grid, timer), listing 1 (logo)
          confidence: medium
Template  id, name, layout spec, is_custom
          evidence: listing 1 (four named templates plus a custom builder)
          confidence: medium
```

Relationships: Capture n-1 Template. Settings is a single row per device. No account or server, since both listings say processing is on-device (listing 1's claim, unverified).

Where the data comes from, using official Android APIs only: CameraX for capture, Fused Location Provider for position, Android Geocoder or a map provider's official reverse geocoding for the address, a map provider's official static map API (with the user's own key) for the thumbnail, the compass from the rotation vector sensor.

## Feature matrix

See `features.csv`. Must: 9, should: 8, could: 5, skip: 3.

## Out of scope (cannot or should not be cloned)

- The original's map tiles and branding. Use an official map API with your own key.
- Their template artwork, icons and fonts. Draw your own.
- Ad network and in-app purchase setup of the original.
- Any server-side or cloud features, if the original has them (unverified).

## Size

Screens 8, flows 5, entities 3. Hard parts: burning the overlay into the saved image correctly at any rotation and resolution, the mini map offline or slow, GPS accuracy handling, video overlay (frame-by-frame compositing). Size: M for photos only (a few weeks of evenings), L with video.

## Open questions for the user

1. Screenshots from your own phone of S02, S03, S04 and S06, to confirm the feature set.
2. Is video in scope? It roughly doubles the work.
3. Is the mini map to use Google Maps? That needs your own Google Cloud key.
