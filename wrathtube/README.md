# WrathTube

Independent project track for a separately installable, Wrath-branded YouTube build.

This project is intentionally separate from CSSR (Compact Shorts Search Results). CSSR's tablet layout hook is not part of the WrathTube identity work.

## Target identity

| Property | Value |
|---|---|
| Launcher/app label | `WrathTube` |
| Android application ID | `app.wrath.youtube` |
| Original YouTube ID | `com.google.android.youtube` |
| Intended install behavior | Coexist with the original-package YouTube mod |

## Implementation requirements

A valid clone must do more than change the visible package attribute in AndroidManifest.xml. It must keep the manifest, provider authorities, custom permissions, package references, GmsCore/MicroG integration, and app label consistent.

The implementation should reuse or adapt the upstream Morphe GmsCore-support pipeline where possible, rather than shipping a partial manifest-only rename. The package ID must be configurable internally but default to `app.wrath.youtube`; the visible label must default to `WrathTube`.

## Compatibility and safety notes

- A distinct package ID is required for side-by-side installation.
- The clone must be signed as a separate APK; Android will not update the existing modded YouTube installation across different package IDs.
- Google sign-in, MicroG/GmsCore, notifications, casting, share intents, and deep links must be tested independently.
- The app label should be changed through the app's resource/manifest label, not by renaming unrelated YouTube strings throughout the UI.
- Do not claim compatibility until a built APK installs alongside the existing app and the key integration tests pass.

## Current status

**Scaffold only — no installable WrathTube patch is published yet.**

The branch establishes the identity and acceptance criteria. The next implementation step is to integrate a clone-aware GmsCore support patch with the WrathTube package default and a separate app-label patch, then build and validate the resulting .mpp against the current Morphe patcher/template APIs.

## Separate from CSSR

CSSR remains the experimental landscape-tablet Shorts search layout patch. Work on WrathTube must not change CSSR's behavior or release artifacts.
