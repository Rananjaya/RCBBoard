// SPDX-License-Identifier: GPL-3.0-only
// Accuracy and speed of glide typing on recorded swipes, see docs/glide-typing.md.
// Usage: glide_benchmark <main.dict> <swipes.tsv>; line: word, previous word, -, height / width, x,y,t;...
#include <sys/stat.h>

#include <algorithm>
#include <chrono>
#include <cstdio>
#include <cstdlib>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>

#include "dictionary/interface/dictionary_header_structure_policy.h"
#include "dictionary/structure/dictionary_structure_with_buffer_policy_factory.h"
#include "suggest/policyimpl/gesture/glide_suggest.h"
#include "swipetype/GestureEngine.h"

using namespace latinime;
using Clock = std::chrono::steady_clock;

static double millisSince(const Clock::time_point start) {
    return std::chrono::duration<double, std::milli>(Clock::now() - start).count();
}

int main(int argc, char **argv) {
    if (argc < 3) return 2;
    struct stat info;
    if (stat(argv[1], &info) != 0) return 2;
    const auto dictionary = DictionaryStructureWithBufferPolicyFactory::newPolicyForExistingDictFile(
            argv[1], 0, info.st_size, false);
    swipetype::DictionaryLoader words;
    auto start = Clock::now();
    GlideSuggest::readWords(dictionary.get(), &words);
    printf("reading words: %.0f ms\n", millisSince(start));

    std::ifstream file(argv[2]);
    std::string line;
    int total = 0, top1 = 0, top3 = 0;
    std::vector<double> times;
    while (std::getline(file, line)) {
        std::stringstream fields(line);
        std::string word, previous, unused, ratio, data;
        for (std::string *field : {&word, &previous, &unused, &ratio, &data}) std::getline(fields, *field, '\t');
        const float height = strtof(ratio.c_str(), nullptr) * 1080;
        swipetype::KeyboardLayout layout;
        const char *rows[] = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
        const float offsets[] = {0.5f, 1.0f, 2.0f};
        for (int r = 0; r < 3; ++r) {
            for (int i = 0; rows[r][i]; ++i) layout.setKey(rows[r][i], (offsets[r] + i) * 108, (r + 0.5f) * height / 3);
        }
        layout.normalize();
        std::vector<swipetype::GesturePoint> points;
        std::stringstream stream(data);
        for (std::string point; std::getline(stream, point, ';');) {
            float x, y;
            if (sscanf(point.c_str(), "%f,%f", &x, &y) == 2) points.push_back(layout.toLayout(x * 1080, y * height));
        }
        const std::vector<int> codePoints(previous.begin(), previous.end());
        WordIdArray<1> previousIds;
        previousIds[0] = dictionary->getWordId(CodePointArrayView(codePoints.data(), codePoints.size()), true);
        start = Clock::now();
        const auto results = swipetype::GestureEngine::recognize(points, layout, words, [&](const int32_t id) {
            return previousIds[0] == NOT_A_WORD_ID ? -1
                    : dictionary->getProbabilityOfWord(WordIdArrayView::fromArray(previousIds), id);
        }, MAX_RESULTS);
        times.push_back(millisSince(start));
        ++total;
        std::vector<std::string> seen; // the keyboard shows words that only differ in case once
        for (const auto &result : results) {
            int buffer[MAX_WORD_LENGTH];
            const int length = dictionary->getCodePointsAndReturnCodePointCount(result.wordId, MAX_WORD_LENGTH, buffer);
            std::string text;
            for (int i = 0; i < length; ++i) text += buffer[i] < 128 ? static_cast<char>(tolower(buffer[i])) : '?';
            if (std::find(seen.begin(), seen.end(), text) != seen.end()) continue;
            seen.push_back(text);
            if (text == word) {
                if (seen.size() == 1) ++top1;
                ++top3;
            }
            if (text == word || seen.size() == 3) break;
        }
    }
    std::sort(times.begin(), times.end());
    printf("%d swipes: top-1 %.1f %%, top-3 %.1f %%, recognition median %.2f ms, p95 %.2f ms\n", total,
            100.0 * top1 / total, 100.0 * top3 / total, times[total / 2], times[total * 95 / 100]);
}
