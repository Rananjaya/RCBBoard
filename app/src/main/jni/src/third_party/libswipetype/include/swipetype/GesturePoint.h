#pragma once

namespace swipetype {

/** A point on the keyboard. The unit is the key pitch (distance of neighbouring keys), see KeyboardLayout. */
struct GesturePoint {
    float x = 0.0f;
    float y = 0.0f;
};

} // namespace swipetype
