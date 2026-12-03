#pragma once

#include <string>
#include <vector>
#include "KeyboardLayout.h"

namespace swipetype {

/** Connects the key centres of a word. */
class IdealPathGenerator {
public:
    /** Repeated letters are one point. @return false if a letter has no key */
    static bool generate(const std::string& word, const KeyboardLayout& layout, std::vector<GesturePoint>& out);
};

} // namespace swipetype
