// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

#include "GesturePath.h"

namespace swipetype {

class Scorer {
public:
    /** Mean DTW distance (Sakoe-Chiba band) of two paths. Lower is a better match. */
    static float computeDTWDistance(const ResampledPath& a, const ResampledPath& b);
};

} // namespace swipetype
