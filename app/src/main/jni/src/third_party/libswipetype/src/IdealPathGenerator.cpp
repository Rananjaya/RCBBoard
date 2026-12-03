#include "swipetype/IdealPathGenerator.h"

namespace swipetype {

bool IdealPathGenerator::generate(const std::string& word, const KeyboardLayout& layout,
        std::vector<GesturePoint>& out) {
    out.clear();
    char previous = 0;
    for (const char letter : word) {
        if (!layout.hasKey(letter)) return false;
        if (letter != previous) out.push_back(layout.key(letter));
        previous = letter;
    }
    return !out.empty();
}

} // namespace swipetype
