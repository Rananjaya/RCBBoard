// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#include "swipetype/PathProcessor.h"
#include <algorithm>
#include <cmath>

namespace swipetype {

static float distance(const GesturePoint& a, const GesturePoint& b) {
    const float dx = a.x - b.x;
    const float dy = a.y - b.y;
    return std::sqrt(dx * dx + dy * dy);
}

float PathProcessor::arcLength(const std::vector<GesturePoint>& points) {
    float length = 0.0f;
    for (size_t i = 1; i < points.size(); ++i) length += distance(points[i - 1], points[i]);
    return length;
}

// Based on the $1 Unistroke Recognizer (Wobbrock et al., 2007), without changing the input.
float PathProcessor::resample(const std::vector<GesturePoint>& points, ResampledPath& out) {
    const float length = arcLength(points);
    const float interval = length / static_cast<float>(RESAMPLE_COUNT - 1);
    size_t count = 0;
    out[count++] = points.front();
    float travelled = 0.0f;
    for (size_t i = 1; i < points.size() && length > 1e-5f; ++i) {
        const GesturePoint& from = points[i - 1];
        const GesturePoint& to = points[i];
        const float d = distance(from, to);
        while (count < RESAMPLE_COUNT && d > 0.0f
                && travelled + d >= static_cast<float>(count) * interval) {
            const float t = (static_cast<float>(count) * interval - travelled) / d;
            out[count++] = {from.x + t * (to.x - from.x), from.y + t * (to.y - from.y)};
        }
        travelled += d;
    }
    while (count < RESAMPLE_COUNT) out[count++] = points.back();
    return length;
}

void PathProcessor::process(const std::vector<GesturePoint>& points, GesturePath& out) {
    out.arcLength = resample(points, out.location);
    GesturePoint min = out.location[0];
    GesturePoint max = min;
    for (const auto& p : out.location) {
        min = {std::min(min.x, p.x), std::min(min.y, p.y)};
        max = {std::max(max.x, p.x), std::max(max.y, p.y)};
    }
    // paths smaller than a key are not enlarged, that would only enlarge the jitter of the finger
    const float size = std::max(1.0f, std::max(max.x - min.x, max.y - min.y));
    for (size_t i = 0; i < out.location.size(); ++i) {
        out.shape[i] = {(out.location[i].x - (min.x + max.x) / 2) / size,
                (out.location[i].y - (min.y + max.y) / 2) / size};
    }
}

} // namespace swipetype
