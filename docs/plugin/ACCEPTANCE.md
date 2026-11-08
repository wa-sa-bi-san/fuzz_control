# Host acceptance checklist

## Automated/build checks
- Studio APK compiles with exactly one copy of each plugin/core class.
- Merged manifest includes non-exported ApogeeControlActivity and its namespaced popup theme.
- No extra launcher, Internet, overlay or recording permission from the plugin.
- Existing device list ownership is unchanged. Only an available Duet card shows Plugin.
- A stale/detached device click fails gracefully and never opens another device implicitly.
- Popup uses Studio's package/process, fits landscape, and all seven tabs and scrolling banks are reachable.
- Close/Back returns to the same Studio screen; opening repeatedly does not accumulate popup instances or polling.
- Host targetSdk/large-screen behavior and accessibility font scale are checked in the actual host.
- App and core tests pass; release/minified build is checked if Studio uses minification.

## Physical Duet tests (record results, never infer them from an emulator)
- Run on Trip's Galaxy S25 Ultra with the cable/hub arrangement that successfully worked with 0.5.1.
- Open from the Apogee card, grant permission if needed, verify fresh readback.
- During Studio playback and separately during recording, open, change mixer controls, close and reopen. No audio interruption or changed sample rate.
- MIDI keyboard/controller events continue through the hub while the popup is open.
- Check input modes/gain, stereo/grouping, pan/mute/solo, ECS, output routes and loopback at quiet monitoring levels. Phantom changes only with compatible equipment.
- Settings changed on the hardware are reflected on Read. No simulated meters or successful-write claims on errors.
- Detach while open, denied permission, reconnect, screen lock/background/resume and USB contention recover cleanly.
- Export presets from standalone, import inside Studio, recall and re-export without affecting unrelated Studio preferences.
- Compare reported values and actual signal routing; record any firmware-specific mapping mismatch.

User confirmed connection and use of 0.5.1 with Fuzzy Studio. This is not a certification of every hardware parameter or this new in-process integration.
