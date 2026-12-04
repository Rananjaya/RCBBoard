// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

#include <functional>
#include <vector>
#include "DictionaryLoader.h"
#include "GestureCandidate.h"
#include "KeyboardLayout.h"
#include "SwipeTypeTypes.h"

namespace swipetype {

class GestureEngine {
public:
    /** Probability (0 to 255) of a word after the previous words, negative if unknown. */
    using ContextProbability = std::function<int(int32_t wordId)>;

    static ScoringConfig config;

    /**
     * Finds the words that fit a gesture best.
     * @param points finger path in the units of layout (KeyboardLayout::toLayout)
     * @return at most maxCandidates words, best first
     */
    static std::vector<GestureCandidate> recognize(const std::vector<GesturePoint>& points,
            const KeyboardLayout& layout, const DictionaryLoader& dictionary,
            const ContextProbability& contextProbability, size_t maxCandidates);
};

} // namespace swipetype
