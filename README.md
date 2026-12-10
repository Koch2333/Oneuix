# Oneuix

**English** | [简体中文](README.zh-CN.md)

A One UI-style Jetpack Compose component library for Android. Current version: **0.2.4** (0.x, so the API may still change). AARs are published under the `io.github.oneuix` groupId; see [Usage](#usage).

Oneuix is an independent community project and is not affiliated with Samsung. It contains no Samsung fonts, icons or other proprietary assets, and it does not claim to be a pixel-perfect copy of any particular One UI version.
Its sizes and colors come from statically unpacking **One UI 8 / Android 16 system apps** (`com.android.settings` 16, `com.android.systemui` 16);
see [docs/apk-baseline.md](docs/apk-baseline.md), [docs/design-tokens.md](docs/design-tokens.md) and [docs/component-catalog.md](docs/component-catalog.md). The source of every value is recorded in [docs/provenance.md](docs/provenance.md). (The docs are in Chinese.)

## Screenshots

The sample app (`sample`) running on an emulator (API 36).

| Home | Switches and checkboxes | Dialog |
| :---: | :---: | :---: |
| <img src="docs/images/home.png" width="260" alt="Home: centered large title, search field and basic list"> | <img src="docs/images/controls.png" width="260" alt="Collapsed app bar with switch and checkbox groups"> | <img src="docs/images/dialog.png" width="260" alt="Bottom-anchored dialog"> |
| **Color picker** | **Spinner with icons and summaries** | **Dark mode** |
| <img src="docs/images/colorpicker.png" width="260" alt="Color picker dialog: swatch, brightness and opacity bars"> | <img src="docs/images/spinner.png" width="260" alt="SpinnerPreference popup"> | <img src="docs/images/dark-prefs.png" width="260" alt="Preference demo page in dark mode"> |

## Download the sample app

- **Releases:** `oneuix-sample-v*.apk` on [GitHub Releases](https://github.com/Koch2333/Oneuix/releases), built automatically by `.github/workflows/release.yml` whenever a `v*` tag is pushed. The sample's About page checks the latest release and offers the update.
- **Development builds:** every CI run in [Actions](https://github.com/Koch2333/Oneuix/actions/workflows/ci.yml) uploads an `oneuix-sample-<commit>` artifact containing the release and debug APKs. Artifacts are kept for 30 days, and you need to be signed in to GitHub to download them.

## Modules

| Module | Contents |
| --- | --- |
| `oneuix` | Theme and motion tokens, page scaffold with collapsing large title, basic components (see below) |
| `oneuix-preference` | Settings components: groups, preference rows, the page switch bar, banners, footers and more |
| `sample` | Demo app, organized like miuix's example: bottom navigation (Home / Colors / Text / Settings), components shown inline on Home, larger ones on their own demo pages |

### oneuix components

| Category | Components |
| --- | --- |
| Pages | `OneuixTheme` (on Samsung devices it automatically uses the system font, SamsungOne / One UI Sans, and follows the font style setting; see `OneuixFonts`), `OneuixScaffold`, `OneuixPageHost` (back-stack transitions + predictive back), `OneuixTopAppBar` (centered large title that expands on pull and collapses on scroll), `OneuixBottomNavigation`, `OneuixFloatingNavigationBar` (floating navigation bar: translucent like Galaxy Store, or frosted via `OneuixBackdrop`), `OneuixBottomBar`, `OneuixTabRow`, `OneuixAboutPage` + `OneuixAboutLink` ("About app" page with update status) , `OneuixIcon` (back / more / search / clear: Samsung's own system icons on Samsung devices, built-in drawings elsewhere) , `OneuixHaptics` (haptic feedback for switches, sliders, pickers and pull-to-refresh: Samsung's own vibration patterns on Samsung devices, standard Android haptics elsewhere) |
| Basics | `OneuixButton`, `OneuixIconButton`, `OneuixCard`, `OneuixBadge`, `OneuixTooltipBox` |
| Selection | `OneuixSwitch` (draggable), `OneuixCheckbox`, `OneuixRadioButton`, `OneuixSlider`, `OneuixNumberPicker`, `OneuixColorPicker` |
| Input | `OneuixTextField`, `OneuixSearchField` (with clear button), `OneuixSearchBar` (toolbar search mode) |
| Overlays | `OneuixDialog`, `OneuixColorPickerDialog`, `OneuixBottomSheet`, `OneuixPopupMenu`, `OneuixSnackbarHost` |
| Feedback | `OneuixCircularProgressIndicator`, `OneuixLinearProgressIndicator`, `OneuixPullToRefresh`, `Modifier.oneuixScrollbar` |
| Interaction | `Modifier.oneuixClickable / oneuixToggleable / oneuixSelectable`: One UI press highlight + recoil scale |

### oneuix-preference components

`PreferenceGroup`, `PreferenceHeader`, `SubHeaderPreference`, `PreferenceDivider`, `Preference`, `SwitchPreference`, `SwitchBarPreference`,
`CheckboxPreference`, `RadioPreference`, `DropdownPreference`, `SpinnerPreference` (entries with icons and summaries), `ListPreference` (single choice in a dialog), `SliderPreference`, `SegmentedButtonPreference`, `ThemeSelectPreference`,
`ActionButtonsPreference`, `BannerPreference`, `TipLinkPreference` and `FooterPreference`, plus the full-page `OpenSourceLicensesPage` (license list with a license-text dialog; `OpenSourceLibrary.apache2 / mit` generate the common notices).

### Localization

The library's few built-in strings (the dialog's Cancel / Done, search hints, color picker labels, the licenses page title and so on) are Android string resources.
English is the default, with Simplified Chinese (`zh-rCN`) and Traditional Chinese (`zh-rTW`, `zh-rHK`) translations; they follow the system or per-app language, and every such parameter can also be passed explicitly.
All resource names start with `oneuix_` (enforced by `resourcePrefix`), so they won't clash with your app's resources. The sample app ships English and Simplified Chinese and declares them for Android 13+'s per-app language setting.

Motion durations and curves live in `OneuixMotion` (450ms page transitions, 100ms press / 350ms recoil, dialogs, popups, tooltips and more), taken from the unpacked SESL `anim` / `interpolator` resources.
For the design rationale, see [docs/architecture.md](docs/architecture.md).

## Requirements and building

- JDK 17 or 21
- Android SDK Platform 35 (minimum runtime API 23)
- Gradle 8.14.3, via the wrapper
- Android Gradle Plugin 8.11.1 / Kotlin 2.2.10 / Compose BOM 2025.02.00

Open the root directory in Android Studio and sync. Set the SDK path in Android Studio, or set `sdk.dir` in an uncommitted `local.properties`.

```powershell
.\gradlew.bat :sample:assembleDebug :oneuix:testDebugUnitTest :sample:lintDebug
```

The sample APK is at `sample/build/outputs/apk/debug/sample-debug.apk`. `:sample:assembleRelease` produces an R8-shrunk release APK, signed with the debug key when no signing config is provided.

## Usage

### Dependencies

Both modules are published as AARs; `oneuix-preference` pulls in `oneuix` automatically:

```kotlin
dependencies {
    implementation("io.github.koch2333:oneuix:0.2.4")
    implementation("io.github.koch2333:oneuix-preference:0.2.4") // settings components, optional
}
```

Until the artifacts are on Maven Central, you can use any of these:

- **JitPack:** add `maven("https://jitpack.io")` to the repositories in `settings.gradle.kts`,
  then depend on `com.github.Koch2333.Oneuix:oneuix:<tag or commit>` and `com.github.Koch2333.Oneuix:oneuix-preference:<tag or commit>`.
- **Local Maven:** run `./gradlew publishToMavenLocal` in this repository, add `mavenLocal()` in the consuming project, and use the coordinates above.
- **Project dependency:** `implementation(project(":oneuix"))`.

### Predictive back

Page pops in `OneuixPageHost`, `OneuixDialog` and `OneuixBottomSheet` all support Android 14+'s predictive back gesture:
the page slides out with your finger to reveal the one below, and dialogs and bottom sheets shrink with the gesture. Releasing commits the back; cancelling springs back. Add
`android:enableOnBackInvokedCallback="true"` to the `<application>` element in your manifest; on older systems it behaves like a normal back press.

```kotlin
var stack by rememberSaveable { mutableStateOf(listOf("home")) }
OneuixPageHost(backStack = stack, onBack = { stack = stack.dropLast(1) }) { route ->
    when (route) {
        "home" -> HomePage(open = { stack = stack + it })
        else -> DetailPage(route, onBack = { stack = stack.dropLast(1) })
    }
}
```

### API stability

Both library modules use Kotlin's explicit API mode, and snapshots of the public API are kept in `oneuix/api/oneuix.api` and `oneuix-preference/api/oneuix-preference.api`.
CI runs `apiCheck`; after changing the public API, run `./gradlew apiDump` and commit the result so every API change is visible in review.
0.x releases may still contain breaking changes, which will be noted in the release notes.

### Releasing (maintainers)

1. Update `VERSION_NAME` in `gradle.properties` and commit.
2. Push a matching tag, e.g. `git tag v0.1.0 && git push origin v0.1.0`.
3. `.github/workflows/release.yml` builds the sample APK and creates the GitHub Release; `.github/workflows/publish.yml` uploads the artifacts to the Central Portal, where you confirm the deployment under Deployments at [central.sonatype.com](https://central.sonatype.com).
   First configure the repository secrets `MAVEN_CENTRAL_USERNAME` and `MAVEN_CENTRAL_PASSWORD` (a Portal user token), and `SIGNING_KEY` and `SIGNING_KEY_PASSWORD` (a GPG private key).
   Using `io.github.oneuix` as the groupId requires verifying that namespace in the Central Portal first (it corresponds to the GitHub organization `oneuix`).
   To sign the sample APK with a stable key, also set `SAMPLE_KEYSTORE_BASE64`, `SAMPLE_KEYSTORE_PASSWORD`, `SAMPLE_KEY_ALIAS` and `SAMPLE_KEY_PASSWORD`.

### Example

```kotlin
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import io.github.oneuix.compose.layout.OneuixScaffold
import io.github.oneuix.compose.theme.OneuixTheme
import io.github.oneuix.preference.*

@Composable
fun Settings() {
    var enabled by rememberSaveable { mutableStateOf(true) }
    var volume by rememberSaveable { mutableStateOf(0.4f) }
    OneuixTheme {
        OneuixScaffold(title = "Settings") { padding ->
            LazyColumn(Modifier.padding(padding)) {
                item {
                    SwitchBarPreference("Wi-Fi", enabled, { enabled = it }, summary = "Connected")
                }
                item {
                    PreferenceGroup(title = "Notifications") {
                        SwitchPreference(
                            title = "Allow notifications",
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                        )
                        PreferenceDivider()
                        SliderPreference(
                            title = "Media volume",
                            value = volume,
                            onValueChange = { volume = it },
                        )
                    }
                }
            }
        }
    }
}
```

Component state is owned by the caller. `SwitchPreference` and `SwitchBarPreference` expose a single switch semantics on the whole row; the inner switch does not create a second clickable target.
Preference rows have no fixed height, so long text and large font sizes wrap (the measured baseline is a 56dp minimum).

## Size and color baseline

- Preference rows: 56dp minimum height, 12dp/2dp row padding, 36dp icons (56dp slot), 14dp text padding top and bottom.
- Group headers: 13sp semibold, 12dp start, 13dp top / 5dp bottom, `#848487` (light) / `#99999E` (dark). This measured color is about 3.3:1 against the page background;
  pass `OneuixTheme.colors.onSurfaceVariant` if you need WCAG AA.
- Dividers: 1dp, inset 10dp on each side.
- App bar: 64dp collapsed, 179dp expanded, 8dp top padding, 28dp title inset; the 34sp large title collapses to 22sp, with a 15sp subtitle.
- Switch: 35×20dp track with 10dp corners, 20dp thumb with a 2dp stroke; the track and stroke use the primary color when on.
- Corner radii: group cards 28dp, sheets/dialogs 26dp, buttons 18dp, page switch bar 28dp, banners 28dp, action buttons 26dp.
- Banners and footers: card padding 20/20/20/8dp, 24dp icon, 20sp title, 14sp body; footers are 58.5dp tall with text 16dp top / 8dp bottom.
- Radio buttons and action buttons: 32dp radio canvas (18dp ring + 10dp dot); action buttons are 52dp tall with 26dp corners, a gray `#E4E4E7`/`#2D2D30` fill and 17sp text.
- Type sizes: list title 17sp, summaries and group headers 13sp, buttons 15sp, large title 34sp.
- The primary color stays `#0065CB` (the measured SESL accent `#387AFF` gives white text less than 4.5:1 contrast).
- Page background / group surface stay `#F2F2F2`/`#FFFFFF`: the measured `#FCFCFF`/`#FAFAFF` have no visible difference, so they can't carry the grouped-card model.

The full tables, extraction method and deviations are in [docs/design-tokens.md](docs/design-tokens.md);
`oneuix/src/test/.../MetricTest.kt` and `ThemeTest.kt` lock these values.

## Current limits

- Material 3 still provides containers, clicks and insets; switches, checkboxes, radio buttons, sliders, the app bar, the color picker and more are drawn by Oneuix.
- Some values are hard-coded in SESL code rather than resources (such as the color picker's swatch colors and the tab indicator's slide duration). These are estimated by eye and marked `[D]` in [docs/provenance.md](docs/provenance.md).
- Icons are placeholder shapes drawn in the sample; no icon library is included.
- The large title collapses via nested scrolling, so content must use `LazyColumn` or `verticalScroll` and apply the padding passed in.
- There are unit tests for sizes and semantic colors, but no instrumented tests or screenshot regression yet. Verification is mostly visual on an emulator (API 36) and hasn't been compared item by item with a Samsung device.
- Compile/target SDK is 35 for now.
- Dynamic color and a navigation framework are not included; styles that only appear in SystemUI, such as QS tiles and pills, are out of scope.

The groupId and package `io.github.oneuix` are final; the namespace must be verified in the Central Portal before uploading to Maven Central.

## Acknowledgements

- [miuix](https://github.com/compose-miuix-ui/miuix): this project draws heavily on miuix's ideas and experience. Thanks to all of its contributors; miuix is an excellent project and we learn a lot from it.
- Samsung's public One UI design guidelines, which informed the components' styling and interactions.

## License

[Apache License 2.0](LICENSE)
