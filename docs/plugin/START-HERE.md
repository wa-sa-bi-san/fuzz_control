# Fuzz Apogee Plugin 0.6.0

Give Claude this entire ZIP and the root CLAUDE-PROMPT.md. It contains the complete MIT-licensed source, two compiled Android libraries (AAR), the standalone APK, and integration/acceptance instructions.

This is an Android UI/control plugin compiled INSIDE Fuzzy Studio. It is not a VST, audio effect processor, external app launcher, or runtime-downloaded executable. The effects are processed on the Duet hardware.

The popup is a non-exported, floating Android Activity in the host application's process and task. It inherits the host orientation; Fuzzy Studio should open it from its existing landscape device screen. Close/Back returns to the host. No separate Fuzz Control installation is required. The standalone app uses the same library.

Recommended source integration: copy only source/apogee-plugin and source/device-core into Studio under third_party/fuzz-apogee/, then follow INTEGRATION.md. Do NOT replace Studio's root build files or copy the standalone app module into Studio.

The bundled AARs are an alternative to source integration, not extra dependencies to add alongside the source modules. Both AARs and AndroidX Core 1.15.0 (or a compatible host version) are required for binary integration.

User confirmed 0.5.1 connected and worked with Fuzzy Studio. Version 0.6.0 refactors the same controls into a plugin and redesigns the UI. USB audio coexistence inside the actual Studio app still needs host integration testing. The Studio repository has not been modified by this package.

Opening the popup pauses the host Activity. Studio's audio engine MUST survive that onPause transition. See INTEGRATION.md before wiring the button. Never release USB audio/MIDI interfaces merely because this popup is visible.

Standalone and Studio have separate Android app sandboxes. Export presets from the standalone app, then import them inside the plugin if desired.
