#pragma once

#include <cstdint>

namespace swipetype {

/** A word recognized from a gesture. */
struct GestureCandidate {
    int32_t wordId = -1;  ///< DictionaryEntry::id
    float score = 0.0f;   ///< Log-linear score, higher is better. Comparable between dictionaries.
};

} // namespace swipetype
