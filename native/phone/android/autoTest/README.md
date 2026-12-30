# ZeeStudios Android Auto internal test
This is an update to com.zeestudios.studio, version code 4 (0.9-auto-test), not a new Play Console app.
Build with gradle -p native/phone/android :autoTest:bundleRelease.
Sign using the existing ZeeStudios upload key; publish only to the existing internal test track.
The bundle contains offline games only. The full phone media source remains in :app.
Do not upload the older :app bundle after this version, or describe video/browser/CarPlay support in this test release.

Requires Android 15+ and an Android Auto host supporting parked games. Availability is controlled by the host and Play; a launcher declaration does not guarantee availability on every screen.
Google requirements: https://developer.android.com/training/cars/parked/auto

Test on a real compatible head unit:
1. Install/update via the existing tester opt-in link with the registered tester Google account. Confirm version 0.9-auto-test in Android App info. No uninstall is necessary.
2. Connect the phone to Android Auto while safely parked. Open ZeeStudios from the car launcher.
3. Confirm the game menu opens immediately, all three games work, controls fit, and Back returns to the menu.
4. Check landscape and portrait layouts, touch, and physical controls where supplied by the host.
5. Verify the host blocks access outside parked mode, stops active games on suspension, and never auto-resumes a game. Have a passenger conduct any motion-restriction test; the driver must not interact with the app.
6. Disconnect/reconnect and verify scores remain and games do not run in the background.
Record phone OS, Android Auto version, head-unit model, app version and any failure. Build/lint success is not a physical car test.
