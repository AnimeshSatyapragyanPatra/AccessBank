# AccessBank iOS

> Accessible mobile banking app for users with locomotor and other physical disabilities.
> Built with Swift + SwiftUI + Firebase. Companion to the Android version.

---

## Features

### Core banking
- Real-time balance display (Firebase Firestore live listener)
- Transaction history with category filters
- Bill payment with confirmation flow
- UPI transfer via voice or manual entry

### Accessibility
- **Voice commands** — SFSpeechRecognizer with Indian English support
- **Text-to-speech** — AVSpeechSynthesizer reads every action aloud
- **Two-step voice confirmation** — repeats command before executing (no accidental payments)
- **High contrast mode** — toggled app-wide via theme
- **Large tap targets** — all interactive elements scale up
- **One-tap confirm** — skip double-tap for users with motor impairments
- **Screen reader support** — full VoiceOver labels on every component
- **Reduce motion** — suppresses animations
- **PWD profile flag** — Firebase stores disability type for personalisation

### Voice commands supported
| Say | Action |
|-----|--------|
| "Check balance" / "Mera balance" | Reads balance aloud |
| "Pay 500 to Sneha" | Initiates transfer with confirmation |
| "Show last 5 transactions" | Opens history |
| "Pay electricity bill" | Opens bill payment |
| "Yes" / "Haan" | Confirms pending action |
| "No" / "Nahi" / "Cancel" | Cancels pending action |

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| UI | SwiftUI (iOS 16+) |
| Architecture | MVVM + ObservableObject |
| Backend | Firebase Firestore + Auth |
| Voice input | SFSpeechRecognizer (on-device + cloud) |
| Voice output | AVSpeechSynthesizer |
| Persistence | UserDefaults (accessibility prefs) |
| DI | Manual (no external DI needed for SwiftUI) |

---

## Project Structure

```
AccessBank/
├── App/
│   ├── AccessBankApp.swift       # @main entry, Firebase init
│   └── ContentView.swift         # Root + MainTabView
├── Models/
│   └── Models.swift              # All data models + enums
├── ViewModels/
│   └── ViewModels.swift          # Auth, Accessibility, Home, Bills, History
├── Views/
│   ├── Screens/
│   │   ├── HomeScreen.swift
│   │   ├── AccessibilityScreen.swift
│   │   └── OtherScreens.swift    # TransactionHistory + BillPayment
│   └── Components/
│       └── Components.swift      # VoiceButton, BalanceCard, etc.
├── Services/
│   ├── VoiceService.swift        # SFSpeechRecognizer + AVSpeechSynthesizer
│   └── VoiceCommandParser.swift  # Intent detection (regex-based NLP)
├── Repository/
│   └── BankingRepository.swift   # All Firestore operations
└── Resources/
    ├── Info.plist                # Permissions
    └── GoogleService-Info.plist  # Add this manually from Firebase Console
```

---

## Setup

### 1. Clone and open
```bash
git clone https://github.com/your-username/AccessBank-iOS.git
cd AccessBank-iOS
open AccessBank.xcodeproj
```

### 2. Add Firebase
- Go to [Firebase Console](https://console.firebase.google.com)
- Open your **AccessBank** project → Add iOS app
- Bundle ID: `com.accessbank.ios`
- Download `GoogleService-Info.plist`
- Drag into `AccessBank/Resources/` in Xcode (check "Copy items if needed")

### 3. Add Swift Packages
In Xcode → File → Add Package Dependencies:
```
https://github.com/firebase/firebase-ios-sdk
```
Select: FirebaseAuth, FirebaseFirestore, FirebaseAnalytics

### 4. Run
- Select iPhone 15 simulator (or real device)
- Hit ⌘R

---

## Firestore Data Structure

```
accounts/
  {docId}/
    userId: string
    accountNumber: string
    balance: number
    accountType: string
    bankName: string

transactions/
  {docId}/
    userId: string
    type: "credit" | "debit"
    amount: number
    description: string
    category: string
    timestamp: Timestamp
    status: "success" | "pending" | "failed"

bills/
  {docId}/
    userId: string
    provider: string
    category: string
    dueAmount: number
    dueDate: string
    isPaid: boolean
```

---

## SBI Internship Pitch

> "Built AccessBank — a mobile banking app for users with locomotor and other physical disabilities. Implemented Indian-English voice command banking using Apple's SFSpeechRecognizer with a two-step spoken confirmation loop (no accidental transactions), full VoiceOver support, large tap targets, and one-tap confirm mode. Firebase backend shared with the Android version. Motivated by personal experience as a PWD student at NIT Durgapur."

---

## Author
**Animesh Satyapragyan Patra**
CSE, NIT Durgapur | animesion.dev
