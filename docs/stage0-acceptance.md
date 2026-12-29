# Stage 0 verification boundaries and first cloud run

The source baseline is the audit's Android commit and iOS icon commit, recorded
in `upstream-manifest.json`. The two original repositories remain read-only.
Local files are committed only on `pilot/stage0`. No remote or ADB action is
part of this implementation task.

Windows gates are host unit tests, both capability profiles' real debug APKs,
the portable contract script, both shell scripts' `bash -n`, and WSL Swift 6.1.2
frontend parsing in Swift 5 mode. The Swift parse checks syntax only, without an
Apple SDK or framework header. Exact measured outputs are in the adjacent log.

The original `ColorPalettes`, `SolarizedColors`, `DarkSwitchTheme` and
`ReaderTurnSpeed` are preserved with package changes only. Tests enumerate the
69 original five-stop fixtures, stable menu order, principal role assignments,
contrast choice, Solarized, dynamic fallback, AMOLED and invalid IDs. The reader
retains original hold detection, axis lock and double-tap tracking; its frame
clock is extracted for 60/120 Hz and pause/mode-change regression checks.

Material 3 1.9.0 makes `MotionScheme` and its theme overload internal in both
the common and Android artifacts. `EhTheme.kt` contains one isolated, explicitly
suppressed adapter to preserve the original expressive scheme and its
`defaultSpatialSpec -> defaultEffectsSpec` override. Kotlin reports the expected
`INVISIBLE_REFERENCE` compatibility warning. The exact artifacts stay pinned.
This is a prototype compatibility boundary, not a claim of stable public API.
The first Native Release link must validate this boundary too.

The six root sections are labelled 常规 / 来源 / 隐私 / 下载 / 高级 / 关于 as
requested for the pilot. The Android zh-rCN source currently says 通用 / 源 for
the first two; its extracted labels remain recorded in `Labels.kt`. Other
sample content is synthetic and cannot expose a user's library or network.
Layout/theme controls operate; future source/download entries show their actual
Stage 0 capability. There are no network, media or file-permission executors.

First Codemagic run must verify, in order:

1. Selected machine is M2 arm64, Xcode is 26.4.x and launch/toolchain Java is 21.
   Both Android plugin configuration and Kotlin/Native dependency resolution must
   work with the image's SDK 36; the iOS dependency graph is recorded locally.
2. `:shared:linkReleaseFrameworkIosArm64` completes and produces a static archive,
   readable header and module map. Header selectors must match `makeRoot(host:)`,
   `setForeground(active:)` and the Swift `AppleHost` protocol implementation.
3. The checksum-verified XcodeGen generates one app target. Frameworks link once,
   `LVShared` is not embedded; Swift host, linker/system-framework dependencies
   and iOS asset catalog compile successfully.
4. Real IPA audit proves iphoneos / arm64 / IOS / minos 16.0, app identity,
   compiled icon, privacy manifest, no permissions, ZIP executable bits, no
   provisioning or signing material and no duplicate static framework.
5. IPA and SHA256SUMS verify, timings.json lists each stage and total wall time.
   Record cold build and changed-code warm builds separately. This work does not
   promise a 15-minute build or infer Native success from a resolved graph.

Then use the existing signing/install procedure outside this task to test on an
iPhone: cold launch, all tabs, reselect and long press, theme changing behind its
dialog, settings after process termination, privacy off/on, foreground loss,
rotation, 599/600 and 839/840 widths, safe area and 60/120 Hz. The iOS horizontal
gesture threshold is an explicit estimate of 126 logical points, converted to
pointer pixels. It requires a physical ruler test; UIScreen.scale is not PPI.

Three-way original Android / new preview / iPhone screenshots and actual reader
gestures have not been captured in this Windows task. Typography, exact widget
geometry and animation differences from the original newer Android M3 remain
acceptance items. The shared layout and source contracts make those differences
reviewable; they do not establish pixel-for-pixel equivalence on a device.
