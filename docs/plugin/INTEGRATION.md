# Integrating inside Fuzzy Studio

## Installation using source (recommended)

Copy `source/apogee-plugin/` and `source/device-core/` into `third_party/fuzz-apogee/` in Studio. Keep the license and protocol documentation. Do not copy this package's root settings/build files over Studio's.

Add these lines to Studio's settings.gradle (adapt to settings.gradle.kts if needed):

```groovy
include ':apogee-plugin', ':device-core'
project(':apogee-plugin').projectDir = file('third_party/fuzz-apogee/apogee-plugin')
project(':device-core').projectDir = file('third_party/fuzz-apogee/device-core')
```

If those module names already exist, choose unique names and update the plugin's `api project(':device-core')` dependency too. Studio must already resolve the Android library plugin; this project was built with AGP 8.9.1, Gradle 8.11.1, Java 17, compileSdk 35 and minSdk 26. Adapt to the host's compatible toolchain without downgrading Studio. Google and Maven Central repositories are needed.

Add to Studio's Android app module:

```groovy
dependencies { implementation project(':apogee-plugin') }
```

The plugin manifest merges a non-exported `com.fuzznug.apogee.ApogeeControlActivity` with the namespaced `FuzzApogeePopupTheme`. It requires no Internet, overlay, storage, audio recording or MIDI permission. It has no launcher icon. Do not add intent filters or exported=true.

## Binary alternative

Place BOTH AARs in Studio's app/libs, then:

```groovy
dependencies {
    implementation files('libs/apogee-plugin-release.aar', 'libs/device-core-release.aar')
    implementation 'androidx.core:core:1.15.0'
}
```

Local AAR files do not automatically bring their transitive dependencies. Do not add both binary and source copies. Source is preferred for maintaining and adapting the UI.

## Device card and button

Under the current user's My Devices (the user's display name is Fuzz), find the actual Apogee Duet 3 card and its settings. Do not hard-code the string Fuzz as an account ID. Preserve current profile/device ownership logic.

Bind the card to the current Android `UsbDevice`, not an AudioDeviceInfo ID, stored display name, Bluetooth device, or the first device in a list. The existing exact USB product/manufacturer match is unchanged.

```java
import com.fuzznug.apogee.ApogeePlugin;

boolean available = ApogeePlugin.isAvailable(activity, cardUsbDevice);
pluginButton.setText("Plugin");
pluginButton.setVisibility(available ? View.VISIBLE : View.GONE);
pluginButton.setOnClickListener(v -> {
    if (!ApogeePlugin.open(activity, cardUsbDevice)) {
        // Refresh that card and show a short disconnected message.
    }
});
```

Kotlin/Compose uses the same Java API. Pass a real Activity obtained from the current host, not applicationContext cast to Activity. Recompute availability through Studio's existing USB attach/detach observation and when returning to My Devices. USB permission may be absent while available=true; the popup requests permission. No vendor commands are sent by isAvailable/connectedDevices.

The plugin targets the selected device by its current deviceName, resolves it again on entry, and reads settings before enabling edits. It never silently selects a different Duet if the target disappears. If firmware uses different product strings, collect its actual inventory before changing matching rules.

## Lifecycle, audio and ownership

The popup is a floating Activity within Studio, NOT an external APK. Its manifest uses orientation=behind so Studio's landscape orientation is preserved, including Android versions that prohibit forced orientation on floating activities. The standalone launcher defaults to sensorLandscape.

The host Activity receives onPause while the popup is open. Audit Studio for onPause-triggered stop/release calls. Keep the existing audio engine alive under Studio's established engine/service lifecycle. Do not globally bypass lifecycle safety or start a second engine just for this popup. Verify audio continues under real load; we cannot guarantee it without Studio's code and physical testing.

The plugin opens short-lived UsbDeviceConnections for vendor control transfers on endpoint zero. It never calls claimInterface, setConfiguration, resets the device, starts an audio stream, routes MIDI, requests audio focus or changes Android sample rate. Studio retains audio and MIDI ownership. If Studio already sends Duet vendor control commands, suspend only that competing control polling while the popup is active, or integrate a shared serialization layer; do not stop audio.

Close/Back finishes the popup, stops meter polling via lifecycle, and returns to the existing Studio screen. Use Studio's onResume path to refresh displayed hardware settings after closing. Writes already dispatched may complete after closing; failures may partially apply multi-command edits and the next open rereads the hardware. Do not assume every command is an atomic transaction.

Detach disables hardware edits. Reconnect uses Connect or reopens from the refreshed device card. Background/resume disables stale controls until Read. SAF import/export has this same Read recovery behavior.

Presets in Studio use the `fuzz.apogee.presets.v1` SharedPreferences file; standalone keeps its existing `presets` file. No host app preferences are overwritten. Export/import bridges the separate app sandboxes.

## Layout and features

Landscape: compact header and left navigation, five mixer strips (horizontal scrolling if necessary), independently scrolling side-by-side input/output cards, three FX parameter columns. All banks remain reachable by scrolling. Portrait fallback is retained for resizable windows/accessibility.

Preserve: five mixer levels, pan, mute/solo, stereo link and grouped gain; input modes, gain, phantom, Soft Limit, polarity; all 17 ECS parameters and global bypass; A/B; two output routes/levels/mute/dim/mono; recording/loopback route; presets/import/export; brightness/holds/reset/host volume target; diagnostic inventory and meter packet capture.

This refactor does not add firmware flashing or manufacturer factory presets. Host audio controls sample rate. Full hardware mapping across firmware versions has not been certified.
