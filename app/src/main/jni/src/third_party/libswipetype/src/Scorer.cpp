// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#include "swipetype/Scorer.h"
#include <algorithm>
#include <array>
#include <cmath>

namespace swipetype {

float Scorer::computeDTWDistance(const ResampledPath& a, const ResampledPath& b) {
    constexpr int N = RESAMPLE_COUNT;
    constexpr float INFINITE_COST = 1e9f;
    // two rolling rows, index 0 is the border
    std::array<float, N + 1> previous;
    std::array<float, N + 1> current;
    previous.fill(INFINITE_COST);
    previous[0] = 0.0f;
    for (int i = 1; i <= N; ++i) {
        current.fill(INFINITE_COST);
        const int last = std::min(N, i + DTW_BANDWIDTH);
        for (int j = std::max(1, i - DTW_BANDWIDTH); j <= last; ++j) {
            const float dx = a[i - 1].x - b[j - 1].x;
            const float dy = a[i - 1].y - b[j - 1].y;
            current[j] = std::sqrt(dx * dx + dy * dy)
                    + std::min(previous[j - 1], std::min(previous[j], current[j - 1]));
        }
        previous = current;
    }
    return previous[N] / static_cast<float>(N);
}

} // namespace swipetype
