# Stage 0 provenance and extraction whitelist

Android baseline: E:/GPT/LocalViewer-public-1.14.17.1, local-custom.
iOS baseline: E:/GPT/LocalViewer-ios-custom, ios-custom.
Exact commits, source SHA-256 and destination mapping are in
[docs/upstream-manifest.json](docs/upstream-manifest.json).

GPL-3.0 code/data copied: ColorPalettes, SolarizedColors, DarkSwitchTheme and
ReaderTurnSpeed (package rename only). Theme.kt becomes EhTheme with injected
dynamic colors; ThemeSelectorDialog uses immutable preferences, same arrays and
live updates. MainActivity contributes the four tabs, 600/840 dp breakpoints,
selected styling, reselect actions and library-only long press. Four screen
files and settings contribute layout/labels; all sample data is synthetic.
ReaderAutoTurnHost contributes gesture ordering, timing and overlay structure;
Android-only settings, lifecycle and physical DPI are injected by the host.

Only the iOS RGB app icon is copied from the Swift repository; its source SHA-256
must remain c8f4441f03ed102c3a3e3f545def542c510b36cc18c8e0550d684338d10b97e4.
No Swift business engine, generated artifact, signing file or prior CI copied.
The new Swift host is written for this shared interface.

Material vectors come from the exact upstream dependency sources, retain their
Apache header and AutoMirrored LibraryBooks. They do not add icons-extended to
the runtime graph. Gradle wrapper comes from official Gradle v9.5.0.
Both upstream checkouts are read-only throughout this implementation.
