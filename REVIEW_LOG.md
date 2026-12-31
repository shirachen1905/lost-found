# Review log

## 1 · A preview annotation that "wraps" content
Generated: the A2 plan said @ThemePreviews would wrap previewed content in the theme and a Surface.
Why wrong: an annotation only tells Android Studio which configurations to render; it cannot wrap content.
Without a Surface, the dark preview would show dark-theme text on a light background.
Found by: reading the plan in Plan mode, before any code was written.
Fix: @ThemePreviews keeps only the four @Preview annotations; a separate PreviewSurface(content)
composable applies the theme and a Surface, and every preview calls it.
Rule: CLAUDE.md, UI rules: "Previews: @ThemePreviews for configurations, PreviewSurface for the theme."

## 2 · A result type with an impossible state
Generated: the A3 plan gave add() and update() one SaveResult with Saved, Invalid and NotFound,
and noted that every `when` over add() must handle NotFound "although add never returns it".
Why wrong: the type allowed a state that cannot happen (lecture 5: one type, no impossible
combinations). The New item screen would carry a dead branch.
Found by: reading the plan in Plan mode.
Fix: two sealed types: add() returns SaveResult (Saved | Invalid); update() returns
UpdateResult (Saved | Invalid | NotFound).
Rule: CLAUDE.md, Kotlin rules: "A result type has only the states that can happen."