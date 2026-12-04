// Based on libswipetype (https://github.com/libswipetype/libswipetype), licensed under Apache-2.0, see LICENSE.
// Modified for RCBBoard in 2026, see README.md in the libswipetype folder.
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
