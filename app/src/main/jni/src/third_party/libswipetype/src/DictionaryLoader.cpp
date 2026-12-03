// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#include "swipetype/DictionaryLoader.h"
#include <algorithm>

namespace swipetype {

static size_t bucketOf(char start, char end) {
    return static_cast<size_t>(start - 'a') * KeyboardLayout::KEY_COUNT + static_cast<size_t>(end - 'a');
}

void DictionaryLoader::setEntries(std::vector<DictionaryEntry>&& newEntries) {
    entries = std::move(newEntries);
    std::sort(entries.begin(), entries.end(), [](const DictionaryEntry& a, const DictionaryEntry& b) {
        return bucketOf(a.word.front(), a.word.back()) < bucketOf(b.word.front(), b.word.back());
    });
    entries.shrink_to_fit();
    bucketStart.fill(0);
    for (const auto& entry : entries) ++bucketStart[bucketOf(entry.word.front(), entry.word.back()) + 1];
    for (size_t i = 1; i < bucketStart.size(); ++i) bucketStart[i] += bucketStart[i - 1];
}

std::pair<const DictionaryEntry*, const DictionaryEntry*> DictionaryLoader::getEntriesWithStartEnd(
        char start, char end) const {
    const size_t bucket = bucketOf(start, end);
    return {entries.data() + bucketStart[bucket], entries.data() + bucketStart[bucket + 1]};
}

} // namespace swipetype
