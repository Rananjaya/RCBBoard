// SPDX-License-Identifier: GPL-3.0-only
#ifndef RCBBOARD_GLIDE_SUGGEST_H
#define RCBBOARD_GLIDE_SUGGEST_H

#include <atomic>
#include <mutex>

#include "defines.h"
#include "suggest/core/suggest_interface.h"
#include "swipetype/DictionaryLoader.h"

namespace latinime {

class DictionaryStructureWithBufferPolicy;

/**
 * RCBBoard: glide typing for one dictionary, recognized by libswipetype (third_party/libswipetype).
 * Keeps the words of the dictionary as key sequences. They are read on the first use or by prepare().
 */
class GlideSuggest : public SuggestInterface {
 public:
    explicit GlideSuggest(const DictionaryStructureWithBufferPolicy *const dictionary)
            : mDictionary(dictionary) {}

    void getSuggestions(ProximityInfo *pInfo, void *traverseSession, int *inputXs, int *inputYs,
            int *times, int *pointerIds, int *inputCodePoints, int inputSize,
            const float weightOfLangModelVsSpatialModel,
            SuggestionResults *const suggestionResults) const override;

    /** Reads the words if necessary, so the first gesture doesn't have to wait. */
    void prepare() const;
    /** The dictionary changed, read the words again before the next gesture. */
    void invalidate() { mIsUpToDate = false; }

    static void readWords(const DictionaryStructureWithBufferPolicy *const dictionary,
            swipetype::DictionaryLoader *const outWords);

 private:
    DISALLOW_IMPLICIT_CONSTRUCTORS(GlideSuggest);

    const DictionaryStructureWithBufferPolicy *const mDictionary;
    mutable std::mutex mMutex;
    mutable std::atomic<bool> mIsUpToDate{false};
    mutable swipetype::DictionaryLoader mWords;
};
} // namespace latinime
#endif // RCBBOARD_GLIDE_SUGGEST_H
