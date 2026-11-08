Implement the attached Fuzz Apogee Plugin 0.6.0 inside Fuzzy Studio.

Read START-HERE.md, INTEGRATION.md and ACCEPTANCE.md first. Inspect only Studio's My Devices UI, device/USB ownership layer, audio lifecycle, app manifest and Gradle files initially. Do not reread the entire repository or redesign unrelated screens. Use the supplied controller, not a new implementation of the reverse-engineered USB protocol.

Required user flow:
Current user (display name Fuzz) → My Devices → the existing Apogee Duet 3 device → settings → new button labelled exactly Plugin. Show it only when that specific supported USB device is currently detected. Open the supplied landscape popup inside Studio. Close/Back must return to the same Studio screen and preserve the current session.

Use source modules apogee-plugin and device-core, or both supplied AARs, never both methods. Prefer source. Do not overwrite Studio's root build configuration and do not import the standalone app module. Use ApogeePlugin.isAvailable(activity, usbDevice) and ApogeePlugin.open(activity, usbDevice). The module manifest supplies its internal non-exported popup Activity and theme. No external Fuzz Control installation, package launch intent, WebView, runtime code loading or overlay permission.

Critical: the popup pauses the host Activity. Inspect and adapt Studio's audio lifecycle so playback, recording, MIDI, metronome and routing continue while the controller is visible, using the existing engine architecture. The plugin never claims audio/MIDI interfaces. If Studio has a competing Duet vendor-control loop, coordinate only that control loop. Never change sample rate or reopen audio just to display this panel.

Preserve every supplied mixer/input/ECS/output/preset/system/diagnostic control and the landscape styling. Keep native USB permission handling, detach handling, readback verification, and current profile ownership. Do not hard-code Fuzz as an account ID. Map the card to its actual UsbDevice, not a guessed first device. If no device is present, hide the Plugin button and handle detach between display and click gracefully.

Run the relevant build and UI checks, then follow ACCEPTANCE.md. Publish the updated Studio APK through its existing GitHub workflow and provide its exact download link. Report separately what was verified in automation and what still needs Trip's physical Duet/phone/hub test. Do not claim uninterrupted hardware audio unless it was actually tested.

Commit changes on a reviewable integration branch using the repository's existing rules, documenting files changed and tests. Do not modify unrelated projects or remove existing Studio features.
