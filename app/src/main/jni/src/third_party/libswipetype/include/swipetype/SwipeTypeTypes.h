// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

#include <cstdint>

/**
 * @file SwipeTypeTypes.h
 * @brief Shared type definitions, constants, and enums for the swipetype-core library.
 *
 * This file contains all fundamental types used across the library.
 * It has no dependencies beyond the C++ standard library.
 */

namespace swipetype {

/** Number of points after resampling. All processed paths have exactly this many points. */
static constexpr int RESAMPLE_COUNT = 64;

/** Sakoe-Chiba band width of the DTW, in resampled points. */
static constexpr int DTW_BANDWIDTH = 8;

/** Words whose first / last key is further than this from the first / last point are not considered. */
static constexpr float MAX_ENDPOINT_DISTANCE = 1.9f;

/** Best words of the quick first pass that get the full score. */
static constexpr int MAX_SCORED_CANDIDATES = 120;

/** Paths shorter than this are not a gesture. */
static constexpr float MIN_GESTURE_LENGTH = 0.5f;

/** Row height of the keyboard the weights below were fitted for, in key widths. Layouts are scaled to it. */
static constexpr float REFERENCE_ROW_HEIGHT = 1.346f;

/**
 * Weights of the log-linear score, fitted on real swipes (docs/glide-typing.md).
 * Distances are in key widths, probabilities are those of the RCBBoard dictionaries (0 to 255).
 */
struct ScoringConfig {
    float location = -11.1f;      ///< DTW distance of the paths on the keyboard
    float shape = -21.1f;         ///< DTW distance of the shapes (same size and centre)
    float start = -3.8f;          ///< distance of the first point to the first key
    float end = -1.9f;            ///< distance of the last point to the last key
    float length = -1.7f;         ///< difference of the path lengths (log ratio)
    float probability = 0.0596f;  ///< probability of the word
    float context = 0.0108f;        ///< probability after the previous words, if known
};

} // namespace swipetype
