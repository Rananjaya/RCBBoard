// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

#include <array>
#include <cstddef>
#include "GesturePoint.h"

namespace swipetype {

/** Centres of the letter keys a to z. Other keys are not part of a gesture. */
class KeyboardLayout {
public:
    static constexpr int KEY_COUNT = 26;

    void setKey(char letter, float x, float y) {
        keys[static_cast<size_t>(letter - 'a')] = {x, y};
        present[static_cast<size_t>(letter - 'a')] = true;
    }
    bool hasKey(char letter) const { return present[static_cast<size_t>(letter - 'a')]; }
    const GesturePoint& key(char letter) const { return keys[static_cast<size_t>(letter - 'a')]; }

    /** Scales keys to a pitch of 1 and the reference row height. @return false if keys are missing. */
    bool normalize();
    /** Converts a point in the units given to setKey. Call after normalize(). */
    GesturePoint toLayout(float x, float y) const { return {x * scaleX, y * scaleY}; }

private:
    std::array<GesturePoint, KEY_COUNT> keys{};
    std::array<bool, KEY_COUNT> present{};
    float scaleX = 1.0f;
    float scaleY = 1.0f;
};

} // namespace swipetype
