# Android test 0.7

The native phone app and the separate Zee Arcade app are debug builds for testing. Both use the new neon London icon.

## Get the APK
Open the ZeeStudios native test builds workflow in GitHub Actions, select the zeestudios-android-test run, and download ZeeStudios-Android-debug or ZeeArcade-Android-debug. Extract the downloaded ZIP. Transfer the APK to your Android phone and open it. Android may ask for permission to install from that source. Install only an APK from the expected workflow and turn that permission off afterwards.

## Test
Open ZeeStudios on the phone. Try the bundled cinema demo, save and remove a YouTube link, and check the three arcade games. YouTube embeds depend on provider permissions and network access.

Zee Arcade is a separate game package. Android Auto games require Android 15 or later and a compatible head unit. Test while parked. Google controls availability and motion restrictions. Android Automotive OS and Android Auto are different platforms. Video on an Android Automotive display needs its own vehicle-targeted build and review. The phone video app does not appear on Android Auto.

These debug APKs are for sideload testing. They are not Play Store releases. Store submission requires release signing, policy review, testing and listing details.
