<div align="center">

<img src="docs/images/rcbboard-icon.png" width="112" alt="RCBBoard app icon">&nbsp;&nbsp;&nbsp;<img src="docs/images/dragon-icon.png" width="112" alt="RCBBoard Dragon app icon">

# RCBBoard

**A private, offline keyboard for Android, for English and Sinhala.**

[![Latest release](https://img.shields.io/github/v/release/Rananjaya/RCBBoard?label=release)](https://github.com/Rananjaya/RCBBoard/releases)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)
[![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3DDC84)](#download-and-install)
[![No internet permission](https://img.shields.io/badge/internet%20permission-none-brightgreen)](#privacy-and-security)

[Download](#download-and-install) · [Features](#features) · [Mechanical Gaming](#mechanical-gaming-style) · [Predictions](#offline-prediction-engine) · [English and Sinhala](#english-and-sinhala) · [Privacy](#privacy-and-security) · [Contributing](#contributing)

</div>

---

RCBBoard is an independent fork of [HeliBoard](https://github.com/HeliBorg/HeliBoard) by Helium314. It is not an official HeliBoard release and is not endorsed by the original maintainers.

RCBBoard is a personal project by [Rananjaya](https://github.com/Rananjaya), made mainly for my own use and to share with friends and family. Most of the code comes from HeliBoard and the projects it is based on (see [Credits](#credits)); RCBBoard adds its own changes, such as a bundled Sinhala dictionary and the Sinhala (Wijesekara) layout.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/images/screenshots/english-suggestions.png" width="250" alt="English typing with word completions"><br><sub>English suggestions</sub></td>
    <td align="center"><img src="docs/images/screenshots/next-word.png" width="250" alt="Next-word predictions after See you at the"><br><sub>Next-word predictions</sub></td>
    <td align="center"><img src="docs/images/screenshots/emoji-suggestions.png" width="250" alt="Pizza emoji suggested for the word pizza"><br><sub>Emoji suggestions</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screenshots/sinhala-singlish.png" width="250" alt="Singlish typing turned into Sinhala with suggestions"><br><sub>Sinhala · Singlish</sub></td>
    <td align="center"><img src="docs/images/screenshots/sinhala-wijesekara.png" width="250" alt="Sinhala Wijesekara layout with Sinhala suggestions"><br><sub>Sinhala · Wijesekara</sub></td>
    <td align="center"><img src="docs/images/screenshots/symbols-toolbar.png" width="250" alt="Symbols layout with the editing toolbar"><br><sub>Symbols and toolbar</sub></td>
  </tr>
</table>

## Features

- **Suggestions, autocorrection and spell check** from bundled English and Sinhala dictionaries.
- **Offline next-word predictions** that use the last three words and learn from what you type, see [Offline prediction engine](#offline-prediction-engine).
- **Emoji search and suggestions**, inline and in a separate search, using the bundled emoji dictionaries.
- **Keyboard styles**: Material, Holo, Rounded, **Fret** (inspired by BlackBerry 10 keyboards) and **[Mechanical Gaming](#mechanical-gaming-style)** with RGB lighting.
- **Themes**: colours and a background image; follows the system day/night setting on Android 10+ (and some versions of Android 9) and dynamic colours on Android 12+.
- **App icon**: choose Classic, Gaming, Neon, Dragon, RGB keys or Bolt in *Settings → Appearance → App icon*.

  <img src="docs/images/app-icons.png" width="540" alt="The six app icons: Classic, Gaming, Neon, Dragon, RGB keys and Bolt">

- **Custom layouts**: edit the main keyboard [layouts](layouts.md) (when *use system languages* is turned off) and special layouts such as symbols, numbers and the functional keys.
- **Clipboard history**, one-handed mode, split keyboard and a number pad.
- **Backup and restore** of settings and learned words / history.
- **Emoji row**: off by default; turn it on in *Settings → Preferences → Emoji row*. It shows your 10 most recently used emoji above the letter and symbol keys (filled up with popular ones until you have used enough), updates the next time the keyboard opens, and is hidden in password fields. Emoji used in incognito mode are not remembered.
- **Clean keys**: the small long-press symbols on the keys are off by default; turn on *Show key hints* in *Settings → Preferences* to see them.
- **Glide typing** is disabled in the standard build. There is no user setting to enable it.

The [HeliBoard wiki](https://github.com/HeliBorg/HeliBoard/wiki) explains the features inherited from HeliBoard in detail, including the [FAQ](https://github.com/HeliBorg/HeliBoard/wiki/FAQ) and [hidden features](https://github.com/HeliBorg/HeliBoard/wiki/9.-Hidden-features).

## Mechanical Gaming style

A keyboard style with realistic mechanical keycaps lit by RGB light from underneath. Choose it in *Settings → Appearance → Style → Mechanical Gaming*; its settings appear below the style, with a live preview.

<p align="center"><img src="docs/images/screenshots/mechanical-wave.gif" width="360" alt="Mechanical Gaming keyboard with a moving rainbow wave of RGB light"></p>

<table>
  <tr>
    <td align="center"><img src="docs/images/screenshots/mechanical-rgb.png" width="250" alt="Mechanical keycaps with rainbow RGB lighting and lit lettering"><br><sub>RGB lighting</sub></td>
    <td align="center"><img src="docs/images/screenshots/mechanical-header.png" width="250" alt="Toolbar icons lit in RGB colours above the keys"><br><sub>Lit toolbar header</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screenshots/mechanical-dragon.png" width="250" alt="Mechanical keyboard on the Dragon background"><br><sub>Dragon background</sub></td>
    <td align="center"><img src="docs/images/screenshots/mechanical-light.png" width="250" alt="Mechanical style with light keycaps"><br><sub>Light keycaps</sub></td>
  </tr>
</table>

- **13 lighting patterns:** Static, Rainbow, Rainbow wave, Light wave, Breathing, Colour cycle, Reactive, Ripple, Starlight, Rain, Comet, Dash and Off. Wave patterns can move left to right, right to left, up or down.
- **6 colour presets:** Rainbow RGB, Cyberpunk, Red Dragon, Ice Blue, Emerald Green and Pure White, or any single colour with Static.
- **Brightness, speed, RGB lettering** (letters lit in the colour of the light under them), a light-up of pressed keys and a press animation.
- **Toolbar and suggestions** are lit by the same light, with an RGB line along the bottom (*Header light*). Two toolbar keys turn the light on or off and switch the pattern without closing the keyboard.
- **Dark, light or system keycaps**, and backgrounds: Plain (default), Dragon, Circuit, Hex grid, Synthwave, Nebula or your own image.
- **Keycap sound**: an optional click and thock of a mechanical keyboard, silent in silent mode and Do Not Disturb.
- **Battery friendly:** the light only moves while the keyboard is visible, and stands still with battery saver or Android's *Remove animations* setting.

The Mechanical Gaming style, its artwork and the dragon emblem are by Rananjaya Bandara (Ranger Apps), with additional attribution terms in [`licenses/MECHANICAL_GAMING_TERMS.md`](licenses/MECHANICAL_GAMING_TERMS.md).

## Offline prediction engine

English predictions run entirely on the phone. They are statistical, not AI: no neural network, no language model and no internet.

- **Next word from context:** RCBBoard looks at the previous one, two or three words to predict the next one, using word-pair data and compact phrase files for English (UK and US).
- **Learns from you:** a phrase you type is predicted about 1.5 seconds later; a new word is learned after you use it twice, and typos you correct are not learned. Nothing is learned in password fields or incognito mode.
- **Careful autocorrection:** about 78–80 % of typos are corrected, while correctly typed words are left alone (0 wrongly corrected in the benchmark), and lower-case words are not changed into names.
- **Fast:** suggestions while typing take under 20 ms (95th percentile on an emulator), next-word lookups under 0.5 ms.
- **Sinhala is unchanged:** Sinhala, Singlish and Wijesekara use the bundled Sinhala dictionary, exactly as before.

On held-out English sentences, the right next word is among the three suggestions **39 %** of the time (up from 0 % for UK and 17 % for US English), and predictions save about **42 %** of keystrokes. The data comes from [Tatoeba](https://tatoeba.org) (CC BY 2.0 FR) and [SCOWL](http://wordlist.aspell.net) word lists, credited in [`licenses/THIRD_PARTY_NOTICES.md`](licenses/THIRD_PARTY_NOTICES.md). How it works and how it was measured: [`docs/prediction/`](docs/prediction/).

## English and Sinhala

RCBBoard is set up for **English (US)**, **English (UK)** and **Sinhala**. You can switch between them with the globe key. On first start, RCBBoard uses English (UK) as the default keyboard and also enables Sinhala (Singlish), whatever your phone's language; you can enable English (US), Sinhala and Sinhala (Wijesekara) in Languages & Layouts.

| Layout | What you get |
| --- | --- |
| **English (US)** – QWERTY | Suggestions, autocorrection, next-word predictions and emoji suggestions, with US spelling (color, realize). |
| **English (UK)** – QWERTY | The same features with the British English dictionary and spelling (colour, realise). |
| **Sinhala** | Sinhala word suggestions from the bundled Sinhala dictionary, and Sinhala emoji suggestions. |
| **Sinhala (Wijesekara)** | The standard Wijesekara typewriter arrangement, with the same Sinhala suggestions. |
| **Sinhala (Singlish)** – QWERTY | Type Sinhala phonetically with English letters, for example `mama` → මම and `sixhala` → සිංහල, with the same Sinhala suggestions. See the [Singlish key table](docs/singlish.md). |

**Typing in Wijesekara.** Type in Unicode order: the consonant first, then the vowel sign. For example, ක then ා gives කා, and ක then ෙ gives කෙ. Characters that a PC keyboard reaches with AltGr (such as independent vowels and two-part vowel signs) are on long-press. See the [Wijesekara layout notes](docs/sinhala-wijesekara-layout.md) for the full key map and sources.

The Sinhala dictionary and the emoji dictionaries are bundled with their sources and licences documented in [`third_party/`](third_party/) and [`licenses/`](licenses/).

## First launch

The seven-page setup tutorial explains how to enable RCBBoard in Android keyboard settings, select it as the current keyboard, try English and Sinhala (Singlish), switch languages, explore the main features and choose a theme. You can skip the tutorial and replay it from Settings at any time. Android requires users to enable and select keyboards themselves.

## Privacy and security

- **No internet permission.** RCBBoard does not have Android's `INTERNET` permission, so it cannot directly transmit what you type over a network.
- **Your data stays on your device.** Learned words, clipboard history, dictionaries and settings are stored locally. They leave the device only in a backup you export yourself, or in Android's own device backup if you have that turned on.
- **Few permissions.** Besides vibration, the system user dictionary and being notified when the device starts, RCBBoard only asks for contacts access if you turn on contact-name suggestions.
- **Found a security problem?** Please report it privately, as described in [SECURITY.md](SECURITY.md).

## Download and install

1. Download an APK from the [Releases page](https://github.com/Rananjaya/RCBBoard/releases).
2. Install it, then enable **RCBBoard** in Android's keyboard settings (usually *Settings → System → Keyboard → On-screen keyboard*) and select it as your keyboard.

RCBBoard needs Android 7.0 (API 24) or newer. Release APKs are signed with this certificate; you can check it with `apksigner verify --print-certs` ("certificate SHA-256 digest"):

```
0b01373116d4a7b57646c4c7e2ffc28af91870bdbeabb4b8c05c00f313e2291b
```

> [!NOTE]
> The F-Droid, GitHub release and IzzyOnDroid listings for HeliBoard install the original project, package `helium314.keyboard`. They do not install RCBBoard (`com.rananjaya.rcbboard`).

> [!IMPORTANT]
> **Upgrading from RCBBoard 4.10.2 or older:** those versions used the package name `com.ranger.myheliboard`. Newer versions use `com.rananjaya.rcbboard`, which Android treats as a **different app**: it does not update the old one, installs next to it, and starts without your settings or learned words. To move your data: in the old app, open *Settings → Advanced → Backup and restore* and save a backup; install the new version, enable it as your keyboard and restore that backup there; then uninstall the old app.

**Build from source:** `./gradlew assembleRelease` builds an unsigned release APK (JDK 17 or newer; see [CONTRIBUTING.md](CONTRIBUTING.md#getting-started)). Source code: https://github.com/Rananjaya/RCBBoard/tree/develop

## Customisation resources

Themes, layouts and dictionaries made for HeliBoard usually work in RCBBoard too. The resources below belong to the **upstream HeliBoard community** and other independent projects. They are **not RCBBoard support channels**; please report RCBBoard problems in this repository instead (see [Contributing](#contributing)).

- **Themes** can be saved and loaded from the menu in the *adjust colours* screen. Collections: [Star-Trowa/heliboard-themes](https://github.com/Star-Trowa/heliboard-themes) and [PickleHik3/droid-tings](https://github.com/PickleHik3/droid-tings); custom colours are shared in [HeliBoard's discussions](https://github.com/HeliBorg/HeliBoard/discussions/categories/custom-colors).
- **Layouts** are text files you can edit, copy and share (see [layouts.md](layouts.md)). Custom layouts are shared in [HeliBoard's discussions](https://github.com/HeliBorg/HeliBoard/discussions/categories/custom-layout).
- **Dictionaries** shared by the HeliBoard community are resources for developers and other compatible keyboards. The standard RCBBoard app does not provide an interface for importing dictionary files.
- **HeliBoard community:** [GitHub discussions](https://github.com/HeliBorg/HeliBoard/discussions), [Lemmy](https://lemmy.world/c/Heliboard) and [Reddit](https://www.reddit.com/r/HeliBoard), where these resources are shared.

Other related projects: [k3lp](https://codeberg.org/k3lp/k3lp), a WIP library for keyboard layout parsing (created by [FlorisBoard](https://github.com/florisboard/florisboard/) maintainers), and [swipe-o-scope](https://codeberg.org/eclexic/swipe-o-scope) for visualising gesture data.

## Contributing

RCBBoard is a personal project: contributions are welcome, but there is no guarantee that a report will be answered or a pull request accepted.

- **Problems and ideas:** use the RCBBoard repository and its issue templates. Search existing issues first, keep one topic per issue, and see this [guide to effective bug reporting](https://www.chiark.greenend.org.uk/~sgtatham/bugs.html). Problems with the original HeliBoard app belong in [its own tracker](https://github.com/HeliBorg/HeliBoard/issues).
- **Security problems:** never in public issues; see [SECURITY.md](SECURITY.md).
- **Code:** see [CONTRIBUTING.md](CONTRIBUTING.md), [AI_USAGE.md](AI_USAGE.md) and the [Code of Conduct](CODE_OF_CONDUCT.md). Pull requests go to `Rananjaya/RCBBoard`, branch `develop`, never to HeliBoard. GitHub may preselect `HeliBorg/HeliBoard` and `main` because RCBBoard is a fork, so please check the base before creating a pull request (see [Where pull requests go](CONTRIBUTING.md#where-pull-requests-go)).
- **Translations:** inherited translations come from HeliBoard, so please improve them on [HeliBoard's Weblate](https://translate.codeberg.org/projects/heliboard/). Translations of RCBBoard-specific strings are welcome in pull requests.

## License

RCBBoard is licensed under GNU General Public License v3.0. It is a fork of HeliBoard, which is a fork of OpenBoard.

 > Permissions of this strong copyleft license are conditioned on making available complete source code of licensed works and modifications, which include larger works using a licensed work, under the same license. Copyright and license notices must be preserved. Contributors provide an express grant of patent rights.

See repo's [LICENSE](LICENSE) file.

Since the app is based on Apache 2.0 licensed AOSP Keyboard, an [Apache 2.0](LICENSE-Apache-2.0) license file is provided.
The original HeliBoard icon is licensed under [Creative Commons BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). A [license file](LICENSE-CC-BY-SA-4.0) is also included. RCBBoard uses its own launcher icons; the Dragon icon and the dragon emblem are by Rananjaya Bandara (Ranger Apps).

## Credits

- Original HeliBoard icon by [Fabian OvrWrt](https://github.com/FabianOvrWrt) with contributions from The Eclectic Dyslexic
- [OpenBoard](https://github.com/openboard-team/openboard)
- [AOSP Keyboard](https://android.googlesource.com/platform/packages/inputmethods/LatinIME/)
- [LineageOS](https://review.lineageos.org/admin/repos/LineageOS/android_packages_inputmethods_LatinIME)
- [Simple Keyboard](https://github.com/rkkr/simple-keyboard)
- [Indic Keyboard](https://gitlab.com/indicproject/indic-keyboard)
- [FlorisBoard](https://github.com/florisboard/florisboard/)
- HeliBoard and its [contributors](https://github.com/HeliBorg/HeliBoard/graphs/contributors)
