# Store listing (English, default language)

Paste each block into Play Console → Grow users → Store presence → Main store listing.
Character limits are checked by `tools/play-store/check_listing.py`.

## App name (max 30)

```
RCBBoard: English & Sinhala
```

## Short description (max 80)

```
Offline English & Sinhala keyboard with smart predictions. No ads, no tracking.
```

## Full description (max 4000)

```
RCBBoard is a keyboard for English and Sinhala that works completely on your phone. It predicts your next words, corrects typos and learns the words you use, without an internet connection, ads or tracking.

SMART OFFLINE PREDICTIONS
• Next-word predictions from the words before them, using up to three previous words
• Corrections and completions as you type
• Built-in English (UK and US) dictionaries with next-word data
• Works without any internet connection

LEARNS ON YOUR PHONE
• Remembers the words and phrases you use, so suggestions get better over time
• Your own phrases are suggested first
• New words you correct straight away are not learned
• See how many words it has learned in the settings
• Turn learning off at any time; that deletes what was learned
• Nothing is learned in password fields or in incognito mode

ENGLISH AND SINHALA
• Sinhala, Singlish (phonetic) and Wijesekara layouts
• Sinhala word suggestions
• Switch languages with one tap

FRET KEYBOARD STYLE
• A classic keyboard style with metallic frets between the rows
• Large, clear keys with suggestions in the bar above them

YOUR KEYBOARD, YOUR WAY
• Material and Fret styles, light and dark themes
• Dynamic colours that match your phone's wallpaper (Android 12 and newer)
• Custom colours, key borders, keyboard height, number row and one-handed mode
• Clipboard history, emoji, symbols and a customisable toolbar
• Glide typing for English (UK and US), built in and fully offline

PRIVATE BY DESIGN
• No internet permission: RCBBoard cannot send what you type anywhere
• No ads, no analytics, no accounts
• Contact names are only used if you turn that on, and stay on your phone
• Free and open source (GPL-3.0), based on HeliBoard

Privacy policy: https://sites.google.com/view/rcbboard/home
Source code: https://github.com/Rananjaya/RCBBoard
Questions or problems: rananjayabandara@gmail.com
```

## Release notes for this release (max 500)

```
• Smarter offline English predictions using up to three previous words
• Learns your words and phrases faster, and your own phrases come first
• Classic Fret keyboard style
• Stronger dynamic colours that match your phone
• Larger English vocabulary (UK and US)
• Shows how many words have been learned
• Performance and stability improvements
• Now requires Android 7.0 or newer
```

## Graphics (docs/play-store/assets)

| Asset | File | Play requirement |
| --- | --- | --- |
| App icon | `icon-512.png` | 512 × 512 PNG, 32-bit, up to 1 MB |
| Feature graphic | `feature-graphic.png` | 1024 × 500 PNG or JPEG, no alpha |
| Phone screenshots | `phone-screenshots/1…6` | 2–8, 1080 × 1920 (9:16), PNG or JPEG |

Screenshots are made from real captures of RCBBoard on an emulator (Pixel 9a profile) by
`tools/play-store/make_store_images.py`. The Fret screenshots and the feature graphic show the public build
(`-PrcbboardFretPredictions=false`): suggestions in the strip, no predictions on the keys. Only RCBBoard's own
keyboard and settings screens and a plain text field are shown; no other app's interface or branding appears.

The public build has no In-Letter, In-Column or flick-up predictions (see
`docs/MAIN_MENU_AND_FEATURE_CONFIGURATION.md`), so the listing must not mention or show them.

| # | Shows |
| --- | --- |
| 1 | Fret style with suggestions in the strip ("as soon as" → possible) |
| 2 | Fret style, next-word predictions in the strip ("how are" → you) |
| 3 | Material light: suggestions after "thank you very" |
| 4 | Material dark with dynamic colours |
| 5 | Sinhala layout with Sinhala suggestions |
| 6 | Learning settings with the learned-words counter |

## Store settings

| Field | Value |
| --- | --- |
| App or game | App |
| Category | Tools |
| Tags (up to 5) | Keyboard, Productivity, Communication |
| Contact email | rananjayabandara@gmail.com |
| Website | https://github.com/Rananjaya/RCBBoard |
| Phone | leave empty |
| Developer name (account) | Ranger Apps |
| Price | Free |
| Contains ads | No |
| In-app purchases | No |
