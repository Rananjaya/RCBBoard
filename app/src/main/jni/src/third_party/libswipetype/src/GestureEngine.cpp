// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#include "swipetype/GestureEngine.h"
#include "swipetype/IdealPathGenerator.h"
#include "swipetype/PathProcessor.h"
#include "swipetype/Scorer.h"
#include <algorithm>
#include <cmath>

namespace swipetype {

ScoringConfig GestureEngine::config;

static float distance(const GesturePoint& a, const GesturePoint& b) {
    const float dx = a.x - b.x;
    const float dy = a.y - b.y;
    return std::sqrt(dx * dx + dy * dy);
}

static std::vector<char> keysNear(const GesturePoint& point, const KeyboardLayout& layout) {
    std::vector<char> result;
    for (char letter = 'a'; letter <= 'z'; ++letter) {
        if (layout.hasKey(letter) && distance(point, layout.key(letter)) <= MAX_ENDPOINT_DISTANCE)
            result.push_back(letter);
    }
    return result;
}

std::vector<GestureCandidate> GestureEngine::recognize(const std::vector<GesturePoint>& points,
        const KeyboardLayout& layout, const DictionaryLoader& dictionary,
        const ContextProbability& contextProbability, size_t maxCandidates) {
    std::vector<GestureCandidate> results;
    if (points.size() < 2 || dictionary.empty()) return results;
    GesturePath gesture;
    PathProcessor::process(points, gesture);
    if (gesture.arcLength < MIN_GESTURE_LENGTH) return results;

    // Step 1: words that start and end near the path's ends and have about its length, ordered by
    // the distance of a few points (without time warping) and the probability of the word
    struct Candidate {
        float cost;
        const DictionaryEntry* entry;
    };
    std::vector<Candidate> candidates;
    std::vector<GesturePoint> keys;
    ResampledPath ideal;
    const std::vector<char> endKeys = keysNear(points.back(), layout);
    for (const char start : keysNear(points.front(), layout)) {
        for (const char end : endKeys) {
            const auto range = dictionary.getEntriesWithStartEnd(start, end);
            for (const DictionaryEntry* entry = range.first; entry != range.second; ++entry) {
                if (!IdealPathGenerator::generate(entry->word, layout, keys)) continue;
                const float length = PathProcessor::arcLength(keys);
                if (length > gesture.arcLength * 1.6f + 1.5f || length < gesture.arcLength * 0.55f - 1.5f)
                    continue;
                PathProcessor::resample(keys, ideal);
                constexpr int STEP = 4;
                float sum = 0.0f;
                for (int i = 0; i < RESAMPLE_COUNT; i += STEP) sum += distance(gesture.location[i], ideal[i]);
                candidates.push_back({sum * STEP / RESAMPLE_COUNT - 0.004f * entry->frequency, entry});
            }
        }
    }
    const auto byCost = [](const Candidate& a, const Candidate& b) { return a.cost < b.cost; };
    if (candidates.size() > MAX_SCORED_CANDIDATES) {
        std::nth_element(candidates.begin(), candidates.begin() + MAX_SCORED_CANDIDATES, candidates.end(), byCost);
        candidates.resize(MAX_SCORED_CANDIDATES);
    }

    // Step 2: full score
    GesturePath path;
    for (const auto& candidate : candidates) {
        const DictionaryEntry& entry = *candidate.entry;
        IdealPathGenerator::generate(entry.word, layout, keys);
        PathProcessor::process(keys, path);
        const int contextual = contextProbability(entry.id);
        const float score = config.location * Scorer::computeDTWDistance(gesture.location, path.location)
                + config.shape * Scorer::computeDTWDistance(gesture.shape, path.shape)
                + config.start * distance(points.front(), keys.front())
                + config.end * distance(points.back(), keys.back())
                + config.length * std::fabs(std::log((gesture.arcLength + 1.0f) / (path.arcLength + 1.0f)))
                + config.probability * entry.frequency
                + config.context * static_cast<float>(std::max(0, contextual));
        results.push_back({entry.id, score});
    }
    std::sort(results.begin(), results.end(),
            [](const GestureCandidate& a, const GestureCandidate& b) { return a.score > b.score; });
    if (results.size() > maxCandidates) results.resize(maxCandidates);
    return results;
}

} // namespace swipetype
