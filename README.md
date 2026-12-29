# LocalViewer CMP pilot · Stage 0

Independent KMP/Compose Multiplatform experiment. The Android preview and thin
iOS UIKit host render the same `commonMain` UI. Start in 图库 and tap its first
sample card for an eight-page, permission-free reader. Long press starts the
original auto-turn gesture; vertical drag adjusts speed, left/right axis lock
chooses continuous/page mode, and a nearby double tap stops it.

Kotlin/compiler 2.4.20, CMP 1.11.0, JetBrains M3 1.9.0, AGP 9.3.1,
Gradle 9.5.0, JVM toolchain 21 / JVM bytecode 17, Android 36 / min 31,
iOS 16.0. The static framework is `LVShared` for device and arm64 simulator.
Gradle and XcodeGen downloads have official checksum pins.

On Windows use JDK 21 or 25 to start Gradle; Foojay provisions toolchain 21.
The local SDK path belongs in ignored `local.properties`. Example PowerShell:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot'
./gradlew.bat :shared:testAndroidHostTest :androidPreview:assembleDebug -PcapabilityProfile=ios
./gradlew.bat :androidPreview:assembleDebug -PcapabilityProfile=android
python scripts/verify-contract.py
```

The preview package is `moe.tarsin.localviewer.cmppreview`. Its settings are
isolated in `lv.cmp.pilot.stage0`. iOS uses the independent suite
`moe.tarsin.localviewer.cmppilot.stage0`; background privacy starts off.
The iOS capability profile keeps Android wallpaper colors unavailable. A saved
palette ID 0 remains 0 and resolves to fixed light 22 / dark 21.

Only the new repository is writable. `UPSTREAM.md` and the source manifests
record the extraction whitelist, paths, original commits and SHA-256 values.
No device or existing application state is needed for this prototype.

On macOS with Xcode 26.4 and JDK 21:

```bash
bash scripts/build-unsigned-ipa.sh
```

This runs exactly one Kotlin device-framework link, verifies XcodeGen 2.44.1,
generates the Xcode project, builds without signing, audits the device payload,
and writes the IPA, SHA256SUMS and segmented timings under `build/ios-artifacts`.
Codemagic's `pilot-device` runs the same script on M2 for `pilot/stage0` and `main`.
Simulator linking/testing is a separate future macOS verification run.

The Windows verification record is `docs/stage0-windows-verification.txt`.
`docs/stage0-acceptance.md` separates local results from cloud and device gates.
No cloud or visual-equivalence result is implied by a Windows build.
