# HyperGesture Fixed

HyperOS-এ থার্ড-পার্টি লঞ্চারেও জেসচার নেভিগেশন — অরিজিনাল কোড।
পাশ থেকে টানলে Back, নিচ থেকে টানলে Home, টেনে ধরে রাখলে Recent।
AccessibilityService overlay দিয়ে কাজ করে, রুট লাগে না।
বিল্ড: GitHub Actions (push করলেই APK artifact + release)।

## Features
- Edge gestures: side swipe = Back, bottom swipe = Home, swipe+hold = Recents
- Bangla / English UI toggle
- Header with logo, three-dot menu (language, settings, about, version)
- No root needed; works with any third-party launcher on HyperOS

APK: GitHub Actions builds on every push (artifact + release on main).
