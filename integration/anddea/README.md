# CSSR Andrea RVX integration prototype

This branch adds the setting-side integration against Andrea's v4.4.0-dev.9 source layout.

## Files to overlay onto anddea/revanced-patches at v4.4.0-dev.9

- `integration/anddea/extensions/shared/src/main/java/app/morphe/extension/youtube/patches/shorts/CssrShortsSearch.java`
- `integration/anddea/patches/src/main/kotlin/app/morphe/patches/youtube/shorts/cssr/CssrCompactShortsSearchPatch.kt`
- `integration/anddea/Settings.java.snippet`
- `integration/anddea/revanced_prefs.xml.snippet`
- `integration/anddea/strings.xml.snippet`

## Required manual integration

1. Insert the Java runtime file into `extensions/shared/src/main/java`.
2. Add the BooleanSetting declaration from Settings.java.snippet to `extensions/shared/src/main/java/app/morphe/extension/youtube/settings/Settings.java` in the Shorts section.
3. Add the preference row from revanced_prefs.xml.snippet inside the Shorts preference screen in `patches/src/main/resources/youtube/settings/xml/revanced_prefs.xml`.
4. Add the string resources from strings.xml.snippet to `patches/src/main/resources/youtube/settings/host/values/strings.xml`.
5. Register the Kotlin patch in Andrea's patch list and ensure its dependency on the shared extension patch. Build the Andrea project using its own Gradle task.

## Critical caveat

This is a source-level integration prototype, not a validated ready-to-build Andrea fork. The original CSSR hook targets the legacy support-library RecyclerView descriptor and assumes the target YouTube build exposes a RecyclerView named `results`. If the app uses AndroidX, a different view ID, or a different search-result adapter, the hook will not match or may not behave correctly. The toggle is off by default. Verify the target class, resource ID, and layout hierarchy in the exact YouTube APK before enabling it.
