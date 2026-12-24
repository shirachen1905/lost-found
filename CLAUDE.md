# Lost & Found (A2)

Android app for course 681180. Package: com.colman.lostandfound. minSdk 31.
The spec is SPEC.md. Read it before you write code. The design is docs/design.md.

## Stack
Kotlin 2.x, Jetpack Compose, Material 3. One module: app.
Versions only in gradle/libs.versions.toml.

## Commands
./gradlew assembleDebug
./gradlew test

## Required by the A2 brief (do not "fix")
- Each screen is its own ComponentActivity, opened with an explicit Intent.
  No Navigation Compose, no Navigation 3, no single-Activity refactor.
- Data lives in memory in data/ItemRepository. No Room, no files, no DataStore.
- One static picture (res/drawable) for every item. No camera, no gallery.

## Kotlin rules
- No `!!`. Handle the null or change the type.
- Models are data classes; states are sealed.
- Errors are values or specific exceptions, never swallowed.
- No GlobalScope, runBlocking or raw threads.
- No public mutable state in an object: the repository exposes read-only data and functions.
- A result type has only the states that can happen.

## UI rules
- Colours, type and shapes from MaterialTheme only.
- Spacing from tokens; no fixed height on text.
- Every string in resources, with Hebrew; counts use plurals.
- Material 3 only; no XML layouts, no View Binding, no AppCompat.
- start/end; directional icons autoMirrored.
- Size, clickable, then padding; targets >= 48 dp.
- Small components, each with previews (light, dark, Hebrew, 200% font).
- Previews: @ThemePreviews for configurations, PreviewSurface for the theme.

## State and screen rules
- Say how long each value must live.
- Typed text and toggles: rememberSaveable. It holds ids, never items.
- No mutableStateOf without remember.
- Screens are stateless: state and lambdas in. The Activity owns the wiring.
- State holds immutable values: List, not MutableList. Replace, don't mutate.
- No sorting, filtering or I/O in a composable body.
- LazyColumn items have key = { it.key } (the internal key, never the editable id).
- Intents carry the item's key, never the item.

## Never
- XML layouts, Fragments, AppCompat, Material 2
- hard-coded colours, sizes or strings
- anything not in SPEC.md: libraries, permissions, features

## Done means
- it builds and you ran it
- you listed every file you changed

## When unsure
Ask. Do not guess.
