# libswipetype (modified)

Glide typing recognition, from https://github.com/libswipetype/libswipetype, directory `swipetype-core`,
commit `b4d2f26319b3aba6f184c9a9fae0af8d2dcbeeae` (0.1.0-dev). Licence: Apache-2.0, see `LICENSE`.
The unchanged files were committed first, so the git history of this folder shows every change.

Changed for RCBBoard (all files in `include` and `src`):

- Words come from RCBBoard's dictionaries instead of `.glide` files; file loading was removed.
- Nothing is logged. The original wrote the first and last key of each gesture to the system log.
- The position on the keyboard is compared, not only the shape.
- Neighbours of the first and last key are considered, and words are filtered by path length, not by letter count.
- The score is a log-linear model fitted on real swipes that also uses word and context probabilities.
- No cache of ideal paths (it grew without limit), no allocations in the DTW, faster resampling.

How it is used: `suggest/policyimpl/gesture/glide_suggest.cpp`. Measurements: `docs/glide-typing.md`.
