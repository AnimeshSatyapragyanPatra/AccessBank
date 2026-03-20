# AccessBank iOS — Setup Guide

## Requirements
- Xcode 15+
- iOS 16+
- Swift 5.9+

## Firebase Setup
1. Go to https://console.firebase.google.com
2. Open your existing **AccessBank** project (same as Android)
3. Add an iOS app with bundle ID: `com.accessbank.ios`
4. Download `GoogleService-Info.plist`
5. Drag it into Xcode under the `AccessBank/Resources/` folder

## Swift Package Dependencies
In Xcode → File → Add Package Dependencies, add:
- `https://github.com/firebase/firebase-ios-sdk` → FirebaseAuth, FirebaseFirestore, FirebaseAnalytics

## Permissions (already in Info.plist)
- Microphone (NSSpeechRecognitionUsageDescription)
- Speech Recognition (NSMicrophoneUsageDescription)
- Face ID (NSFaceIDUsageDescription)

## Run
Select a simulator (iPhone 15 recommended) and hit Run (⌘R).
