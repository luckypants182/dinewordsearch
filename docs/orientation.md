# Screen orientation

The launcher activity requests portrait orientation in `AndroidManifest.xml`.
The app's splash and menu screens are hosted by that activity, so the request
applies across navigation and is not reset when moving between screens.

The request is not enforceable on every device. Android 16 (API 36) ignores
orientation restrictions for apps targeting API 36 or higher on displays with
a smallest width of at least 600 dp. This app targets API 37, and Android 17
(API 37) removes the opt-out for those large displays. Tablets, unfolded
large-screen foldables, and desktop windows may therefore rotate or resize the
app despite the portrait request. Phones and other displays below 600 dp are
not covered by this override.

Large-screen layouts must remain usable when the system overrides orientation.
The splash screen adapts to its available viewport; the main menu is width
capped and vertically scrollable for small viewports and large font scales.

See [App orientation, aspect ratio, and resizability](https://developer.android.com/develop/adaptive-apps/guides/app-orientation-aspect-ratio-resizability)
for the platform behavior and current testing guidance.
