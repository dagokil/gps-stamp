# Component specs

Dark-first because the camera screen sits over a live image. Icons from Material Symbols (Apache 2.0). Fonts Inter and Roboto Mono (open licence). All copy written fresh. Brand colour is a placeholder (`accent`), replaced in the brand step.

```
Shutter button
  variants  photo
  sizes     72dp ring with 56dp inner disc
  states    idle, pressed (disc shrinks to 50dp, 120ms), capturing (disc dimmed, disabled), disabled (no permission)
  tokens    ring text, disc text, accent while capturing
  a11y      role Button, label "Take photo", disabled state announced, haptic tick on press
  used on   S02

Camera icon button  (switch camera, flash, grid, timer, settings, templates)
  sizes     48dp target, 24dp icon
  states    default, active (accent), disabled
  tokens    icon text on scrim, active accent
  a11y      contentDescription on every one, toggle state announced ("Flash on")
  used on   S02

Accuracy chip
  variants  no fix (danger), weak > 50 m (warning), good (success)
  text      "No GPS" / "±63 m" / "±8 m"
  tokens    surface at scrim alpha, status colour for dot and text
  a11y      text plus dot, never colour only
  used on   S02

Stamp overlay  (rendered into the image, and previewed live on S02)
  layout    panel at bottom, stamp-bg at 55% alpha, rounded top corners
  rows      title (address, bold), coordinates (mono), date and time with zone, optional altitude and compass, optional footer text
  map       square thumbnail at the left, 18% of image width, only if enabled and loaded
  sizing    every size is a fraction of image width (tokens.stamp), so it looks the same at any resolution
  states    no fix ("Location unavailable"), address pending (coordinates only), complete
  rules     text white on dark panel. Panel alpha never below 0.55: over a pure white photo that gives about 4.7:1 for the white text (0.45 would give only about 3.4:1). Never mirrored on the front camera.
  templates classic (full panel), minimal (one line of text, no panel, shadow on text)
  used on   S02, S07

Toggle row
  layout    label left, switch right, 56dp tall, helper text under label optional
  states    on, off, disabled
  a11y      whole row is the touch target, state announced
  used on   S03

Template card
  layout    preview thumbnail (sample photo with sample stamp), name below
  states    default, selected (2dp accent border and check icon), focus
  a11y      selected state announced
  used on   S04

Photo grid
  layout    3 columns, 2dp gap, date headers ("Today", "Yesterday", then date)
  states    empty (icon and "No photos yet" with a button back to the camera), filled, selecting (check overlay)
  a11y      each tile "Photo, taken <time>, <address if any>"
  used on   S06

Permission explainer
  layout    icon, two short paragraphs (why camera, why location), one primary button
  states    first ask, denied (retry), denied for good (button "Open settings")
  used on   S01

Dialogs and toasts
  delete confirm (danger button on the right), "Saved" snackbar with a View action, error snackbar for save failure
  used on   S02, S07
```

## Layout

- Camera: full-bleed preview 4:3 in portrait, controls in two bars (top: flash, grid, timer, settings; bottom: gallery thumb, shutter, switch camera). Bottom bar above the system gesture area.
- Settings and templates: single column, max width 600dp on tablets.
- Safe areas respected on all screens. Works at 360dp and 411dp widths, and in landscape for the camera.

## Notes from the contrast check

All 13 text and UI pairs pass AA, most AAA. One caveat: the stamp text sits on a 55% black panel over a photo. Over a pure white photo the panel becomes mid grey and white text is about 4.7:1, still above AA. This is why the panel alpha has a floor of 0.55 in the spec (computed: 0.55 gives 4.75:1 on white, 0.45 gives 3.37:1).
