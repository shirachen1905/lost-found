# Review log

## 1 · A preview annotation that "wraps" content
Generated: the A2 plan said @ThemePreviews would wrap previewed content in the theme and a Surface.
Why wrong: an annotation only tells Android Studio which configurations to render; it cannot wrap content.
Without a Surface, the dark preview would show dark-theme text on a light background.
Found by: reading the plan in Plan mode, before any code was written.
Fix: @ThemePreviews keeps only the four @Preview annotations; a separate PreviewSurface(content)
composable applies the theme and a Surface, and every preview calls it.
Rule: CLAUDE.md, UI rules: "Previews: @ThemePreviews for configurations, PreviewSurface for the theme."