# CSSR — Compact Shorts Search Results

Experimental independent Morphe patch prototype for YouTube Shorts search layout on landscape tablets.

**Status:** the GitHub Actions workflow attempts to compile an `.mpp` using the current Morphe patches template. A successful compile does not prove the runtime view detector matches YouTube's actual RecyclerView hierarchy or November 2026 UI rollout.

The patch is marked experimental and is not enabled by default. It currently targets the legacy support-library RecyclerView descriptor; if the target YouTube build uses AndroidX RecyclerView instead, the hook will not match.

## Build

GitHub Actions builds on each push to `main`. Download the `cssr-morphe-mpp` artifact from the workflow run:
https://github.com/Wrathxv/cssr-morphe-patch/actions

## Intended test device

Samsung Galaxy S8 Active, Android 9, ARM64. The patch is experimental across YouTube versions and must be tested against the actual APK.

## Safety

Test on a separate YouTube installation and keep a rollback APK. Disable/remove CSSR if regular search results become horizontal, Shorts results are blank, or YouTube crashes.
