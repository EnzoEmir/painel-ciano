# Painel Ciano

**English** | [Português (Brasil)](README.pt-BR.md)

Android launcher (home screen) custom-built for a Fitto car head unit (FYT platform, Android 8.1 /
API 27, 1280x720 screen). It replaces the stock home screen with a simpler one, with a clock,
Bluetooth status and large shortcuts.

![Home screen design: clock and Bluetooth card on the left, shortcuts on the right](docs/home-screen.png)

*Home screen design, rendered from `rascunho-launcher.html`, the mockup the app reproduces.*

## What it does

- Shows the time and date in Brazilian Portuguese.
- Shows which phone is connected over Bluetooth and updates as soon as that changes.
- Opens Carlink (Android Auto), radio, Bluetooth, equalizer and settings with one tap.
- Has a drawer with all installed apps, in alphabetical order.
- Shows a message when an app is missing or disabled, instead of crashing.

## Technical decisions

- **Kotlin with no extra libraries:** only Android and the Kotlin standard library.
- **Minimal permissions:** only `BLUETOOTH`. No internet permission.
- **No animations**, not even in screen transitions.
- **Nothing running in the background:** the app only listens to the clock and Bluetooth while the home screen is visible.
- **Layout true to the mockup:** density is adjusted only inside the app, so that 1dp equals 1px of the
  original design (`rascunho-launcher.html`).
- **Cloud build:** GitHub Actions builds and signs the APK, with actions pinned by SHA and the key
  stored in Secrets.

## Structure

```
.github/workflows/build.yml   → cloud build recipe (produces the APK)
app/build.gradle.kts          → app configuration (minSdk 27, signing, R8)
app/src/main/AndroidManifest.xml → permissions and home screen registration
app/src/main/java/com/enzoemir/painel/
  MainActivity.kt             → home screen (clock, Bluetooth, shortcuts)
  AppDrawerActivity.kt        → app drawer
  AppGridAdapter.kt           → fills the drawer grid
  InstalledApps.kt            → lists apps with their icons, in alphabetical order
  AppLauncher.kt              → opens apps safely (a message instead of a crash)
  FytShortcut.kt              → packages/classes of the FYT apps
  BluetoothStatusMonitor.kt   → finds the connected phone
  ClockFormatter.kt           → 24-hour time and date in pt-BR
  MockupScale.kt              → makes 1dp = 1px of the mockup at any density
  MockupScaledActivity.kt     → base for the screens (scaling + open/close without animation)
app/src/main/res/             → layouts, colors, strings, icons (vectors) and Inter fonts
licencas/                     → licenses for the Inter font and the Lucide icons
```

## 1. Set up the signing key (only once)

The key lives in `~/painel-chave-assinatura/` (outside the project, on purpose).
**Back up that folder.** If you lose the key, you can generate another one, but you will then have to uninstall the app once.

On GitHub: repository → **Settings → Secrets and variables → Actions → New repository secret**. Create two:

| Secret name | Content |
|---|---|
| `PAINEL_KEYSTORE_BASE64` | the full content of `~/painel-chave-assinatura/SECRET_PAINEL_KEYSTORE_BASE64.txt` |
| `PAINEL_KEYSTORE_PASSWORD` | the full content of `~/painel-chave-assinatura/SECRET_PAINEL_KEYSTORE_PASSWORD.txt` |

To copy the content without opening the file in an editor (Linux with Wayland, `wl-clipboard` package):
```bash
wl-copy < ~/painel-chave-assinatura/SECRET_PAINEL_KEYSTORE_BASE64.txt
```

## 2. Build

Every `git push` triggers the build. You can also trigger it manually: **Actions** tab → **Compilar APK → Run workflow**.

## 3. Download the APK

1. **Actions** tab → click the most recent run (✅ green).
2. In the **Artifacts** section, at the bottom of the page, click **painel-debug.apk**.
3. The file is available for **3 days** and is then deleted automatically.

## 4. Install on the head unit

```bash
adb connect <head-unit-IP>:5555
adb install -r ~/Downloads/painel-debug.apk
```
`-r` = replace the installed version and keep its data (this works because the key is always the same).

The first time, press **Home** on the head unit. Android asks which home screen to use: choose **Painel** and then **Always**.
Alternatively, from a computer:
```bash
adb shell cmd package set-home-activity com.enzoemir.painel/.MainActivity
```

### Go back to the original launcher (fallback)
```bash
adb shell cmd package set-home-activity com.android.launcher24/.Launcher
```
Or uninstall this app (`adb uninstall com.enzoemir.painel`) and Android will ask again.

## Verification of downloaded files

| File | Source | SHA-256 | Checked against |
|---|---|---|---|
| `gradle/wrapper/gradle-wrapper.jar` | github.com/gradle/gradle (tag v8.11.1) | `2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046` | services.gradle.org (official checksum); revalidated on every build by `setup-gradle` |
| `Inter-4.1.zip` (source of the fonts) | github.com/rsms/inter (official v4.1 release) | `9883fdd4a49d4fb66bd8177ba6625ef9a64aa45899767dde3d36aa425756b11e` | Homebrew (`font-inter` cask) |
| `res/font/inter_light.ttf` | `extras/ttf/Inter-Light.ttf` from the zip | `164414f0aacbe98a7e64addc43f7b3bfd2e32f7b90e101feeab227f14c371bda` | |
| `res/font/inter_regular.ttf` | `extras/ttf/Inter-Regular.ttf` from the zip | `40d692fce188e4471e2b3cba937be967878f631ad3ebbbdcd587687c7ebe0c82` | |
| `res/font/inter_medium.ttf` | `extras/ttf/Inter-Medium.ttf` from the zip | `97ad806f526e41546d46365bb3a393145f75b7b1568913db74549ad8b8dba872` | |
| `res/font/inter_semibold.ttf` | `extras/ttf/Inter-SemiBold.ttf` from the zip | `78a843fade9d4612a5567302fb595b56976eb5fcebf4fea5a5912d638bafcde3` | |

The Gradle distribution downloaded during the build is verified by `distributionSha256Sum` in `gradle/wrapper/gradle-wrapper.properties`.

## Licenses

- Code: [MIT](LICENSE).
- Inter font: [SIL OFL 1.1](licencas/Inter-OFL-LICENSE.txt).
- Settings and back icons: [Lucide](licencas/Lucide-LICENSE.txt) (ISC; the back icon comes from Feather, MIT).

Personal project, not affiliated with Fitto, FYT, Carlink or Google. The trademarks mentioned belong to their owners.
