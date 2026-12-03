// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

#include <array>
#include "GesturePoint.h"
#include "SwipeTypeTypes.h"

namespace swipetype {

using ResampledPath = std::array<GesturePoint, RESAMPLE_COUNT>;

/** A finger path, or the ideal path of a word, after processing (see PathProcessor). */
struct GesturePath {
    /** Equidistant points, where they are on the keyboard. */
    ResampledPath location;
    /** The same points, centred and scaled to a common size. */
    ResampledPath shape;
    float arcLength = 0.0f;
};

} // namespace swipetype
