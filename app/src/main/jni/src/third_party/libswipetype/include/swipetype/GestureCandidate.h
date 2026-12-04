// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

#include <cstdint>

namespace swipetype {

/** A word recognized from a gesture. */
struct GestureCandidate {
    int32_t wordId = -1;  ///< DictionaryEntry::id
    float score = 0.0f;   ///< Log-linear score, higher is better. Comparable between dictionaries.
};

} // namespace swipetype
