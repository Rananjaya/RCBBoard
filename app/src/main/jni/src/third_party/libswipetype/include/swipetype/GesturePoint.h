// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

namespace swipetype {

/** A point on the keyboard. The unit is the key pitch (distance of neighbouring keys), see KeyboardLayout. */
struct GesturePoint {
    float x = 0.0f;
    float y = 0.0f;
};

} // namespace swipetype
