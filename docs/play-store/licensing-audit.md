# Licensing audit for the Google Play release

Date: 28 November 2026. Branch `release/play-store-prep` (from `develop` 154f075e). The full notices are in
`licenses/THIRD_PARTY_NOTICES.md`, packaged in the APK and shown under *Settings → About → Third-party licences*.

## Verdict

**No licensing blocker for publishing on Google Play.** RCBBoard is GPL-3.0, which allows distribution through Play
(including as a free app) as long as the complete corresponding source is available, which it is at
https://github.com/Rananjaya/RCBBoard. Every bundled component's licence permits this and its notice ships in the
app.

## Components

| Component | Licence | In the APK | Notice shipped |
| --- | --- | --- | --- |
| RCBBoard code (HeliBoard fork) | GPL-3.0 | yes | `LICENSE` in repo; source link in About |
| AOSP LatinIME code and native library | Apache 2.0 | yes | `Apache-2.0.txt` (added in this branch) |
| AndroidX, Compose, Material 3, Kotlin, kotlinx | Apache 2.0 | yes | `Apache-2.0.txt` + table in notices (added) |
| Reorderable, ColorPicker Compose | Apache 2.0 | yes | as above (added) |
| English dictionaries (words, frequencies) | AOSP, Apache 2.0 | yes | notices |
| English next-word data and phrase files | Tatoeba, CC BY 2.0 FR (statistics only, no sentences) | yes | attribution + licence link in notices |
| ~3,300 modern English words | SCOWL 2020.12.07, permissive | yes | SCOWL notice quoted verbatim |
| LDNOOBW list | CC BY 4.0 | **no** (only used to flag words at build time) | mentioned |
| Other 16 main dictionaries | AOSP via HeliBoard, Apache 2.0 | yes | notices (added) |
| Sinhala word dictionary | GPL-3.0-or-later (Laknath Semage) | yes | `LICENSES-en.txt`, `GPL-3.0.txt` |
| Emoji dictionaries | Unicode CLDR / Signal emoji index; AGPL-3.0 question addressed | yes | Unicode licences, `AGPL-3.0.txt` |
| Wijesekara layout | own work, GPL-3.0 (follows SLS 1134 standard) | yes | notices |
| Material Symbols icons | Apache 2.0 | yes | notices |
| App icon letters (Noto outlines) | SIL OFL 1.1 (fonts not included) | yes | notices |
| Fret style | own design, drawn in code, system font | yes | notices |
| Benchmark data (Tatoeba, Gutenberg public domain) | CC BY 2.0 FR / public domain | **no** (androidTest only) | notices |

Rejected during development for licence reasons: wordfreq data (built from OpenSubtitles/Twitter, author asks not
to redistribute converted data). Nothing from it is in the app.

## Store assets

- Screenshots and feature graphic: real captures of RCBBoard plus text rendered with macOS system fonts (Arial) into
  images; no font files are distributed. No other app's UI, logos or names appear.
- App icon: RCBBoard's own icon (Noto letter outlines, OFL 1.1).

## Trademark and naming risk

| Item | Risk | Note |
| --- | --- | --- |
| "Fret" style name | Low | Generic word; no user-visible reference to BlackBerry. Source comments say "BlackBerry 10 inspired" (descriptive, not shown in the app or listing). Optional: reword those comments before the repo is promoted. |
| "Gboard", "Google", "HeliBoard" | Low | Not used in the listing except "based on HeliBoard", which is required attribution and accurate. Privacy policy names Google voice typing only as an example of a voice keyboard. |
| "RCBBoard" | Owner's mark | Check that it does not clash with an existing Play app name before publishing. |
| Package `helium314.keyboard` in code | None | Internal Java package names; application ID is `com.rananjaya.rcbboard`. |

## The prediction engine (separate repository)

The owner's own prediction-engine files are prepared for a separate repository under PolyForm Noncommercial 1.0.0
(code) and CC BY-NC 4.0 (data), not yet published. This does not affect the Play release: the copies inside RCBBoard
are and stay GPL-3.0 (and the phrase data also carries Tatoeba's CC BY 2.0 FR terms), so they cannot be restricted to
non-commercial use within RCBBoard.
