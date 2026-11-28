# SPDX-License-Identifier: GPL-3.0-only
"""Tests for sign_release.py that need no Android SDK: python3 -m unittest test_sign_release"""
import unittest

from sign_release import required_schemes


class RequiredSchemesTest(unittest.TestCase):
    def test_v2_is_always_required(self):
        for min_sdk in (21, 23, 24, 26, 37):
            self.assertIn("v2", required_schemes(min_sdk))

    def test_v1_only_below_android_7(self):
        # apksigner does not verify v1 for minimum SDK 24 and higher, so requiring it there always fails
        self.assertIn("v1", required_schemes(21))
        self.assertIn("v1", required_schemes(23))
        self.assertNotIn("v1", required_schemes(24))
        self.assertNotIn("v1", required_schemes(37))


if __name__ == "__main__":
    unittest.main()
