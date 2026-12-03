# Glide typing

Swipe over the letters of a word to type it. English (UK and US), offline, on by default
(*Settings → Gesture typing*). Other languages work as before, without it.

## How it works

- `PointerTracker` and the gesture trail are HeliBoard's and unchanged.
- Every native dictionary (`Dictionary::getSuggestions`) passes gestures to `GlideSuggest`
  (`app/src/main/jni/src/suggest/policyimpl/gesture/`). So the main, personal, contacts and history dictionaries all work,
  and there is no second word list in the app.
- `GlideSuggest` keeps the words of a dictionary as key sequences (a to z, without accents and apostrophes). It reads them
  when the main dictionary is loaded, in the background, and again after a dictionary changed.
- The recognition is a modified libswipetype (`third_party/libswipetype`, see its README): the path and the ideal path of each
  possible word are resampled to 64 points and compared with DTW, on the keyboard and by shape. Word and word pair
  probabilities of the dictionary are part of the score.
- Nothing is logged, stored or sent.

A new language needs `RcbFeatures.isGlideTypingSupported`. For other scripts, the keys (`KeyboardLayout`, a to z) and
`GlideSuggest::readWords` have to support more letters first.

## Measurements

Real swipes of FUTO's `swipe.futo.org` data set (MIT, https://huggingface.co/datasets/futo-org/swipe.futo.org): the first
80 MB of `dev.jsonl`, portrait, words of at least two letters. Split by person: one half was used to fit the weights
(7,644 swipes), the other half only for the results below (5,993 swipes, including words that are not in the dictionary).
The previous word of the sentence is known, as on the keyboard.

| | top-1 | top-3 | median | 95th percentile |
| --- | --- | --- | --- | --- |
| libswipetype, unchanged, US dictionary | 26.4 % | 28.3 % | | |
| RCBBoard, English (US) | 87.6 % | 93.5 % | 1.8 ms | 7.4 ms |
| RCBBoard, English (UK) | 87.4 % | 93.1 % | 1.7 ms | 7.3 ms |

Times are from an Apple Silicon Mac, phones are slower. Reading the words of the main dictionary takes about 50 ms there.
The APK is 133 KB larger than without glide typing.

`tests/host/glide_benchmark.cpp` is the benchmark, `tests/host/glide_typing_test.cpp` has the automated tests
(`run_host_tests.sh`, also on CI).

## Known limits

- Words with the same path (*colour* and *color*, *to* and *too*) are decided by their probability and the previous word.
- Swipes to the neighbour key (*we*) are sometimes taken for a tap.
- One word per swipe, so HeliBoard's option to swipe over the space bar is not shown.
