// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
#pragma once

#include <array>
#include <cstdint>
#include <string>
#include <utility>
#include <vector>
#include "KeyboardLayout.h"

namespace swipetype {

struct DictionaryEntry {
    std::string word;        ///< Letters of the word as on the keyboard: a to z, no accents or apostrophes
    int32_t id = -1;         ///< Id of the word in the dictionary it comes from
    uint8_t frequency = 0;   ///< Probability, 0 to 255
};

/** Words by first and last letter. They come from RCBBoard's dictionaries, not from .glide files. */
class DictionaryLoader {
public:
    void setEntries(std::vector<DictionaryEntry>&& newEntries);
    bool empty() const { return entries.empty(); }

    /** @return range [begin, end) of the words starting and ending with these letters */
    std::pair<const DictionaryEntry*, const DictionaryEntry*> getEntriesWithStartEnd(char start, char end) const;

private:
    static constexpr size_t BUCKETS = KeyboardLayout::KEY_COUNT * KeyboardLayout::KEY_COUNT;
    std::vector<DictionaryEntry> entries;
    std::array<uint32_t, BUCKETS + 1> bucketStart{};
};

} // namespace swipetype
