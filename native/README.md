# ZeeStudios native test release 0.6

The native phone media app and dedicated Android game candidate use the London artwork and the three bundled offline Arcade games. The Android Arcade package uses the Android Auto parked-game declaration; Android 15+ and compatible host required. Do not declare the mixed media app as a game. Neither phone app has Apple CarPlay integration. This source is for verification, not an approved store release.

## Build
Android Studio, JDK 17, Android SDK 36 and Gradle 8.11.1: open phone/android and run gradle :app:assembleDebug :arcade:assembleDebug. On Mac, install XcodeGen, run xcodegen in phone/ios then build with Xcode. The GitHub Actions workflow produces debug/simulator artifacts only, not store-signed releases.

## Before submission
Verify builds, device playback (YouTube provider restrictions apply), game persistence, permissions, current target SDK and store policy. Test Zee Arcade on Android Auto head unit emulator and actual compatible vehicle, with automatic host motion restriction. Finish privacy and support information, trademark review, device screenshots, app identifiers, signing and developer accounts. Current native phone release does not include web playlist sharing; do not advertise it. No paid subscriptions or analytics. Native car video and Apple entitlement remain separate work.
