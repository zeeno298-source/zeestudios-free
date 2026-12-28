# ZeeStudios CarPlay test branch

This is an unverified native audio CarPlay prototype. The web simulator and phone games remain separate. It does not display YouTube or games on CarPlay. Parked vehicle video requires a separate Apple CarPlay video entitlement, supported hardware and the newer video playback APIs. This branch does not implement that video integration.

## Requirements

Use a Mac with Xcode, an iPhone and an Apple Developer team. Request the CarPlay audio entitlement from Apple for an eligible audio app. Set your own unique bundle identifier and team in Xcode. Apple approval and a matching provisioning profile are required for signed device testing. The entitlement file alone does not grant access.

## Build and test

1. Check out the zeestudios-carplay-test branch.
2. In native/phone/ios run xcodegen generate, then open ZeeStudios.xcodeproj on a Mac.
3. Select your team in Signing & Capabilities. Confirm the approved CarPlay Audio capability and the Audio background mode.
4. Build and run on your iPhone. In the phone app open CarPlay audio and add a direct authorised HTTPS audio stream.
5. While parked, connect to a compatible CarPlay head unit. Open ZeeStudios and select the saved audio. The list loads when CarPlay connects, so reconnect after editing the library.
6. Alternatively use Apple's CarPlay Simulator with a connected iPhone and the Additional Tools for Xcode package.

Check playback, pause/resume, disconnection, empty library and invalid URLs. Internet access is needed for streams. This prototype has not been compiled or tested on Apple hardware here. It is not a store submission.

Apple guidance https://developer.apple.com/documentation/carplay/preparing-your-ios-app-for-carplay-development
