// SPDX-License-Identifier: GPL-3.0-only
// Glide typing with the real English dictionaries: RCBBoard's connection to libswipetype (glide_suggest.cpp).
#include <gtest/gtest.h>
#include <sys/stat.h>

#include <cstdlib>
#include <random>
#include <string>
#include <vector>

#include "dictionary/interface/dictionary_header_structure_policy.h"
#include "dictionary/structure/dictionary_structure_with_buffer_policy_factory.h"
#include "suggest/policyimpl/gesture/glide_suggest.h"
#include "swipetype/GestureEngine.h"
#include "swipetype/IdealPathGenerator.h"

namespace latinime {
namespace {

// keys of keyWidth x keyHeight px, the right half is moved by splitGap like in the split layout
swipetype::KeyboardLayout qwerty(const float keyWidth, const float keyHeight, const float splitGap = 0) {
    swipetype::KeyboardLayout layout;
    const char *const rows[] = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
    const float offsets[] = {0.5f, 1.0f, 2.0f};
    for (int row = 0; row < 3; ++row) {
        for (int i = 0; rows[row][i]; ++i) {
            const float x = (offsets[row] + i) * keyWidth;
            layout.setKey(rows[row][i], x > 5 * keyWidth ? x + splitGap : x, (row + 0.5f) * keyHeight);
        }
    }
    EXPECT_TRUE(layout.normalize());
    return layout;
}

class GlideTypingTest : public ::testing::TestWithParam<const char *> {
 protected:
    void SetUp() override {
        const char *const directory = getenv("RCB_DICTS_DIR");
        ASSERT_NE(nullptr, directory);
        const std::string path = std::string(directory) + "/" + GetParam();
        struct stat info;
        ASSERT_EQ(0, stat(path.c_str(), &info));
        mDictionary = DictionaryStructureWithBufferPolicyFactory::newPolicyForExistingDictFile(
                path.c_str(), 0, info.st_size, false);
        ASSERT_TRUE(mDictionary);
        GlideSuggest::readWords(mDictionary.get(), &mWords);
        ASSERT_FALSE(mWords.empty());
    }

    std::vector<std::string> recognize(const std::vector<swipetype::GesturePoint> &points,
            const swipetype::KeyboardLayout &layout) const {
        std::vector<std::string> words;
        for (const auto &candidate : swipetype::GestureEngine::recognize(points, layout, mWords,
                [](int) { return -1; }, 8)) {
            int codePoints[MAX_WORD_LENGTH];
            const int length = mDictionary->getCodePointsAndReturnCodePointCount(candidate.wordId,
                    MAX_WORD_LENGTH, codePoints);
            words.emplace_back(codePoints, codePoints + length);
        }
        return words;
    }

    std::string best(const std::string &keys, const swipetype::KeyboardLayout &layout) const {
        std::vector<swipetype::GesturePoint> points;
        EXPECT_TRUE(swipetype::IdealPathGenerator::generate(keys, layout, points));
        const auto words = recognize(points, layout);
        return words.empty() ? "" : words.front();
    }

    DictionaryStructureWithBufferPolicy::StructurePolicyPtr mDictionary;
    swipetype::DictionaryLoader mWords;
};

TEST_P(GlideTypingTest, RecognizesCommonWordsInEveryLayout) {
    const swipetype::KeyboardLayout layouts[] = {qwerty(108, 145), qwerty(240, 110), qwerty(90, 140, 300)};
    for (const auto &layout : layouts) {
        for (const char *const word : {"the", "hello", "letter", "keyboard", "people", "is", "to", "because",
                "tomorrow", "good", "morning", "would"}) {
            EXPECT_EQ(word, best(word, layout));
        }
    }
}

TEST_P(GlideTypingTest, RepeatedLettersAreOnePoint) {
    const auto layout = qwerty(108, 145);
    EXPECT_EQ(best("helo", layout), best("hello", layout));
}

TEST_P(GlideTypingTest, IgnoresTapsAndEmptyInput) {
    const auto layout = qwerty(108, 145);
    EXPECT_TRUE(recognize({}, layout).empty());
    EXPECT_TRUE(recognize({layout.key('a')}, layout).empty());
    EXPECT_TRUE(recognize({layout.key('a'), layout.key('a'), layout.key('a')}, layout).empty());
}

TEST_P(GlideTypingTest, SurvivesRandomPaths) {
    const auto layout = qwerty(108, 145);
    std::mt19937 random(42);
    std::uniform_real_distribution<float> coordinate(-5000, 5000);
    for (int i = 0; i < 100; ++i) {
        std::vector<swipetype::GesturePoint> points;
        for (unsigned n = random() % 200; n > 0; --n) {
            const float scale = i % 2 ? 1.0f : 0.1f;
            points.push_back(layout.toLayout(coordinate(random) * scale, coordinate(random) * scale));
        }
        recognize(points, layout);
    }
}

TEST(GlideLayoutTest, NeedsMoreThanOneRow) {
    swipetype::KeyboardLayout layout;
    EXPECT_FALSE(layout.normalize());
    layout.setKey('a', 10, 10);
    layout.setKey('b', 110, 10);
    EXPECT_FALSE(layout.normalize());
}

INSTANTIATE_TEST_SUITE_P(English, GlideTypingTest, ::testing::Values("main_en-GB.dict", "main_en-US.dict"));

} // namespace
} // namespace latinime
