// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#include "swipetype/KeyboardLayout.h"
#include "swipetype/SwipeTypeTypes.h"
#include <cfloat>
#include <cmath>

namespace swipetype {

bool KeyboardLayout::normalize() {
    // key pitch: smallest distance of two keys in a row, row pitch: smallest distance of two rows
    float pitchX = FLT_MAX;
    float pitchY = FLT_MAX;
    for (size_t i = 0; i < keys.size(); ++i) {
        for (size_t j = i + 1; j < keys.size(); ++j) {
            if (!present[i] || !present[j]) continue;
            const float dx = std::fabs(keys[i].x - keys[j].x);
            const float dy = std::fabs(keys[i].y - keys[j].y);
            if (dy < 1.0f) {
                if (dx >= 1.0f) pitchX = std::fmin(pitchX, dx);
            } else {
                pitchY = std::fmin(pitchY, dy);
            }
        }
    }
    if (pitchX == FLT_MAX || pitchY == FLT_MAX) return false;
    scaleX = 1.0f / pitchX;
    scaleY = REFERENCE_ROW_HEIGHT / pitchY;
    for (auto& key : keys) key = toLayout(key.x, key.y);
    return true;
}

} // namespace swipetype
