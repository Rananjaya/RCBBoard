# Play Console forms (App content)

Answers for Play Console → Policy → App content, checked against the code on `release/play-store-prep`.

## Privacy policy

URL: `https://sites.google.com/view/rcbboard/home`. Replace the page text with `privacy-policy.md` before submitting
(the app's *Privacy policy* entry and the listing both link to this page).

## Ads

**No**, the app does not contain ads.

## App access

**All functionality is available without special access.** No account, login or payment.

## Content rating (IARC questionnaire)

| Question | Answer |
| --- | --- |
| Category | All other app types (Utility, Productivity, Communication or Other) |
| Violence, fear, sexuality, gambling, drugs, crude humour | No |
| Users can interact or exchange content with other users | No (a keyboard types into other apps; it does not provide a way to communicate) |
| Shares the user's current location | No |
| Allows digital purchases | No |
| Unrestricted internet access / web browser | No |

Expected rating: Everyone / PEGI 3 / USK 0. Offensive words in the dictionaries are not suggested while *Block
offensive words* is on (the default).

## Target audience and content

- Target age groups: **13–15, 16–17, 18 and over**. Do not select under 13: the app is a general keyboard, and
  choosing children would bring the Families policy requirements.
- Could the app unintentionally appeal to children: **No**.

## Data safety

| Question | Answer | Why |
| --- | --- | --- |
| Does your app collect or share any of the required user data types? | **No** | No `INTERNET` permission, no network code, no SDKs that send data. Data processed only on the device is not "collected" in Play's definition. |
| Is all user data encrypted in transit? | Not asked when nothing is collected | |
| Do you provide a way to request deletion? | Not asked when nothing is collected | Users can clear data in the app or in Android's app settings. |

Resulting label: **No data collected. No data shared with third parties.**

Note: Android's own device backup can copy app data (`allowBackup="true"`) to the user's backup provider. This is
done by Android for the user, not sent to the developer, and is disclosed in the privacy policy. It does not make
the app "collect" data for Data safety.

## Permissions

Declared in `app/src/main/AndroidManifest.xml`:

| Permission | Type | Play declaration needed |
| --- | --- | --- |
| `READ_CONTACTS` | runtime, asked only when *Look up contact names* is turned on | No form; disclosed in the privacy policy |
| `READ_USER_DICTIONARY`, `WRITE_USER_DICTIONARY` | normal | No |
| `VIBRATE` | normal | No |
| `RECEIVE_BOOT_COMPLETED` | normal | No |

Not requested: `INTERNET`, location, microphone, camera, SMS, call log, `QUERY_ALL_PACKAGES`, accessibility service
or any other permission with a Play declaration form. Installed apps are found through `<queries>` intents
(launcher apps for *Look up app names*, keyboards), which need no declaration.

## Other declarations

| Form | Answer |
| --- | --- |
| Government app | No |
| Financial features | None |
| Health | None |
| News app | No |
| COVID-19 | Not a COVID-19 app |
| Advertising ID | Does not use the advertising ID (no `AD_ID` permission) |
