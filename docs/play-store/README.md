# Google Play release preparation

Everything needed to put RCBBoard on Google Play (production). Nothing here is published automatically.

| File | What |
| --- | --- |
| `listing-en-US.md` | App name, short and full description, release notes, category, contact, graphics list |
| `play-console-forms.md` | Ads, app access, content rating, target audience, Data safety, permissions, other declarations |
| `privacy-policy.md` | Policy text to paste into https://sites.google.com/view/rcbboard/home (copy of `PRIVACY_POLICY.md`) |
| `licensing-audit.md` | Licences of everything in the app and the store assets, trademark risks |
| `assets/` | `icon-512.png`, `feature-graphic.png`, `phone-screenshots/1…6` |

Tools: `tools/play-store/make_store_images.py` (rebuild the images from emulator captures) and
`tools/play-store/check_listing.py` (check text lengths and image sizes).

## Release validation (28 November 2026)

| Check | Result | Source |
| --- | --- | --- |
| Unit tests (CI configuration) | 455 passed, 0 failed, 1 skipped | this branch |
| Listing limits and image sizes | all pass | `check_listing.py` |
| Licence files packaged in the APK | `Apache-2.0.txt` added and present in `assets/third_party_licenses` | this branch |
| Permissions in the release APK | contacts, user dictionary, vibrate, boot completed, internal receiver only; **no INTERNET**, no `AD_ID` | `aapt2 dump permissions` |
| Analytics, ads, tracking SDKs | none | dependency list, M9 |
| Target API and minimum | targetSdk 37, compileSdk 37 (Play requires 35+); minSdk 24 (Play Automatic Protection requires 24+) | `app/build.gradle.kts` (#48) |
| Fret predictions in public builds | off: `release.yml` builds with `-PrcbboardFretPredictions=false` and stops unless `BuildConfig` and the R8 mapping show them gone | #49 |
| R8 and resource shrinking | on for release; JNI classes kept | M9 |
| 16 KB page size | native libraries 16 KB aligned | M9 |
| Signed APK and AAB | `release.yml` builds both, validates the AAB with bundletool and signs with the production key | workflow; to be run |
| Upgrade from 5.1.1 | installs, settings kept, learned word kept ("zorblax") | M9 and manual emulator test |
| Prediction modes and Sinhala; Fret In-Letter, In-Column and flick only in personal builds | pass | M9 benchmark, emulator checks of both builds (#49) |
| Privacy policy against code | every claim checked (learning timing, backup, voice, contacts, clipboard, logs) | this branch |

## Checklist

Before uploading:
1. [ ] Approve and commit this branch; PR into `develop`.
2. [x] Version: 5.2.1 / versionCode 50201 (5.2.0 / 50200 was rejected by Play for minSdk 21 and is published on
       GitHub, so it is not reused).
3. [ ] Merge #48 (done), #49 and this branch; then QA (`qa.yml`) → Release (`release.yml`, dry run first) for the
       signed APK and AAB. Both have the Fret predictions off.
4. [ ] Install the signed APK on your phone over the current version; check learning is kept, Fret, Sinhala.
5. [ ] Paste `privacy-policy.md` into the Google Sites page and publish it.

In Play Console:
6. [ ] Account developer name is "Ranger Apps", contact email rananjayabandara@gmail.com.
7. [ ] Play App Signing: keep the production key as the upload key (or register it), never lose it.
8. [ ] Store listing, graphics, category (`listing-en-US.md`).
9. [ ] App content forms (`play-console-forms.md`).
10. [ ] If the developer account is a personal account created after 13 November 2023: closed test with at least
        12 testers for 14 days before production access can be requested.
11. [ ] Upload the AAB, add release notes, roll out (staged rollout, e.g. 20 %, recommended).

## GO / NO-GO

**GO for the release pipeline (QA → Release dry run). NO-GO for production upload until the blockers are done.**

Blockers (all need you):
1. Merge #49 (Fret predictions off in public builds) and this branch into `develop`.
2. Production-signed 5.2.1 AAB not built yet (Release dry run), and not tested on your phone.
3. Privacy policy page not yet updated on Google Sites.
4. Play account: developer name "Ranger Apps", and the 12-tester closed test if your account is a new personal one.

Not blockers, recommended:
- Re-add the required status checks to the `develop` ruleset.
- Battery measurement (deferred by you).
- Reword the "BlackBerry" source comments (not visible to users).
