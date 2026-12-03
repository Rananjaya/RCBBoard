#pragma once

#include "GesturePath.h"

namespace swipetype {

class Scorer {
public:
    /** Mean DTW distance (Sakoe-Chiba band) of two paths. Lower is a better match. */
    static float computeDTWDistance(const ResampledPath& a, const ResampledPath& b);
};

} // namespace swipetype
