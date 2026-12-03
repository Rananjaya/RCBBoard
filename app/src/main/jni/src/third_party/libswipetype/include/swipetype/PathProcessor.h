// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

#include <vector>
#include "GesturePath.h"

namespace swipetype {

/** Resamples and normalizes finger paths and ideal paths in the same way. */
class PathProcessor {
public:
    /** @param points at least 1 point */
    static void process(const std::vector<GesturePoint>& points, GesturePath& out);
    /** Resampling only, for the quick first pass. @return the length of the path */
    static float resample(const std::vector<GesturePoint>& points, ResampledPath& out);
    static float arcLength(const std::vector<GesturePoint>& points);
};

} // namespace swipetype
