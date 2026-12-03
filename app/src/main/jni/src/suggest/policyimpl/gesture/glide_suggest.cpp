// SPDX-License-Identifier: GPL-3.0-only
#include "suggest/policyimpl/gesture/glide_suggest.h"

#include <algorithm>
#include <utility>
#include <vector>

#include "dictionary/interface/dictionary_header_structure_policy.h"
#include "dictionary/interface/dictionary_structure_with_buffer_policy.h"
#include "dictionary/property/word_attributes.h"
#include "dictionary/utils/format_utils.h"
#include "suggest/core/dicnode/dic_node.h"
#include "suggest/core/dicnode/dic_node_utils.h"
#include "suggest/core/dicnode/dic_node_vector.h"
#include "suggest/core/dictionary/dictionary.h"
#include "suggest/core/layout/proximity_info.h"
#include "suggest/core/result/suggestion_results.h"
#include "suggest/core/session/dic_traverse_session.h"
#include "suggest/core/suggest_options.h"
#include "swipetype/GestureEngine.h"
#include "utils/char_utils.h"

namespace latinime {

// Words of the personal dictionary have a fixed, very high probability. With a normal one they are
// found by their shape, but don't replace every similar word.
static const int MAX_PROBABILITY_IN_UPDATABLE_DICTIONARY = 160;
// Scores are positive ints in Java. Words below -SCORE_OFFSET are a very bad match and are left out. The offset also
// sets how close a word must be for Suggest.preferNextWordSuggestion to prefer it (7 % of the score of a good match).
static const float SCORE_OFFSET = 30.0f;
static const float SCORE_FACTOR = 10000.0f;

void GlideSuggest::readWords(const DictionaryStructureWithBufferPolicy *const dictionary,
        swipetype::DictionaryLoader *const outWords) {
    const bool isUpdatable = dictionary->getHeaderStructurePolicy()->getFormatVersionNumber()
            >= FormatUtils::VERSION_402;
    std::vector<swipetype::DictionaryEntry> entries;
    std::vector<std::pair<DicNode, std::string>> stack(1);
    DicNodeUtils::initAsRoot(dictionary, WordIdArrayView(), &stack[0].first);
    DicNodeVector children;
    while (!stack.empty()) {
        const std::pair<DicNode, std::string> current = stack.back();
        stack.pop_back();
        children.clear();
        DicNodeUtils::getAllChildDicNodes(&current.first, dictionary, &children);
        for (int i = 0; i < children.getSizeAndLock(); ++i) {
            const DicNode *const child = children[i];
            const int codePoint = CharUtils::toBaseLowerCase(child->getNodeCodePoint());
            std::string letters = current.second;
            if (codePoint >= 'a' && codePoint <= 'z') letters.push_back(static_cast<char>(codePoint));
            else if (codePoint != KEYCODE_SINGLE_QUOTE && codePoint != KEYCODE_HYPHEN_MINUS) continue;
            if (child->isTerminalDicNode() && !letters.empty()) {
                const int probability = dictionary->getProbabilityOfWord(WordIdArrayView(), child->getWordId());
                if (probability > 0) {
                    entries.push_back({letters, child->getWordId(), static_cast<uint8_t>(
                            std::min(probability, isUpdatable ? MAX_PROBABILITY_IN_UPDATABLE_DICTIONARY : 255))});
                }
            }
            if (child->hasChildren()) stack.emplace_back(*child, std::move(letters));
        }
    }
    outWords->setEntries(std::move(entries));
}

void GlideSuggest::prepare() const {
    std::lock_guard<std::mutex> lock(mMutex);
    if (mIsUpToDate.exchange(true)) return;
    readWords(mDictionary, &mWords);
}

void GlideSuggest::getSuggestions(ProximityInfo *pInfo, void *traverseSession, int *inputXs, int *inputYs,
        int *times, int *pointerIds, int *inputCodePoints, int inputSize,
        const float weightOfLangModelVsSpatialModel, SuggestionResults *const suggestionResults) const {
    if (!pInfo || inputSize < 2) return;
    swipetype::KeyboardLayout layout;
    for (char letter = 'a'; letter <= 'z'; ++letter) {
        const int key = pInfo->getKeyIndexOf(letter);
        if (key == NOT_AN_INDEX) continue;
        layout.setKey(letter, pInfo->getKeyCenterXOfKeyIdG(key, NOT_A_COORDINATE, true /* isGeometric */),
                pInfo->getKeyCenterYOfKeyIdG(key, NOT_A_COORDINATE, true /* isGeometric */));
    }
    if (!layout.normalize()) return;
    std::vector<swipetype::GesturePoint> points;
    for (int i = 0; i < inputSize; ++i) { // only the finger that started the gesture
        if (pointerIds[i] == pointerIds[0]) points.push_back(layout.toLayout(inputXs[i], inputYs[i]));
    }

    prepare();
    std::lock_guard<std::mutex> lock(mMutex);
    const DicTraverseSession *const session = static_cast<DicTraverseSession *>(traverseSession);
    const WordIdArrayView prevWordIds = session->getPrevWordIds();
    const auto contextProbability = [&](const int32_t wordId) {
        return prevWordIds.empty() ? NOT_A_PROBABILITY : mDictionary->getProbabilityOfWord(prevWordIds, wordId);
    };
    for (const auto &candidate : swipetype::GestureEngine::recognize(points, layout, mWords,
            contextProbability, MAX_RESULTS)) {
        if (candidate.score <= -SCORE_OFFSET) break;
        const WordAttributes attributes = mDictionary->getWordAttributesInContext(WordIdArrayView(),
                candidate.wordId, nullptr /* multiBigramMap */);
        if (attributes.isBlacklisted() || attributes.isNotAWord()
                || (attributes.isPossiblyOffensive() && session->getSuggestOptions()->blockOffensiveWords())) {
            continue;
        }
        int codePoints[MAX_WORD_LENGTH];
        const int length = mDictionary->getCodePointsAndReturnCodePointCount(candidate.wordId,
                MAX_WORD_LENGTH, codePoints);
        const int score = static_cast<int>((candidate.score + SCORE_OFFSET) * SCORE_FACTOR);
        suggestionResults->addSuggestion(codePoints, length, score, Dictionary::KIND_CORRECTION,
                NOT_AN_INDEX, NOT_A_FIRST_WORD_CONFIDENCE);
    }
}
} // namespace latinime
