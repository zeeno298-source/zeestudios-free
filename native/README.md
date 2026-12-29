# ZeeStudios combined native builds

Each platform has one phone app with its vehicle entry point. The Android app includes the phone library, browser, Arcade and video player. The iOS app includes the phone library, browser, Arcade and a CarPlay video scene.

## Android
Build with JDK 17, Android SDK 36 and Gradle 8.11.1 using `gradle -p native/phone/android :app:assembleDebug`. The Android Auto entry is the parked video activity in the same package. Android 15+ and a compatible host are required. Real vehicle testing may require installation through a trusted Google Play testing track. Add a direct authorised HTTPS video or HLS stream in the player. YouTube embeds remain phone-only. Google controls parked availability. The separate legacy arcade module is no longer included in the build. Arcade remains available on the phone; Android Auto games within a video-category app require further category and policy validation.

## iOS
Generate the Xcode project with XcodeGen in `native/phone/ios`. Use an SDK containing the iOS 26.4 CarPlay playback APIs. In the Apple Developer account request the CarPlay Video App entitlement, configure the App ID and signing profile, and select the correct team in Xcode. The entitlement file alone does not grant access. Video requires a compatible host and is parked-only. On iPhone add authorised direct HTTPS video or HLS URLs under Vehicle support → CarPlay video library. YouTube embeds cannot be passed to AVPlayer. CarPlay video support varies by OS and host; Apple's current video sample targets iOS 27.3 and later. The video entitlement cannot be combined with other CarPlay entitlements on iOS 26.3 and later.

## Verification
The workflow creates one Android debug APK and one iOS simulator archive. These are test artefacts, not store-signed releases. Test the CarPlay scene and video playback on a supported device and the Android Auto entry on the Desktop Head Unit and a compatible host. Validate store category rules, playback, motion restrictions, entitlement approval and signing before distribution. The web app remains a separate web experience.
