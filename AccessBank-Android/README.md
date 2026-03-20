# AccessBank — Accessible Mobile Banking App

> An Android banking application designed from the ground up for users with locomotor and physical disabilities. Built as a project for SBI internship application.

---

## Features

### Core Banking
- Real-time account balance (Firebase Firestore live updates)
- Transaction history with category filtering
- UPI transfers with confirmation flow
- Bill payment (electricity, water, gas, internet)

### Accessibility (the differentiator)
| Feature | Description |
|---|---|
| Voice commands | Say "Check balance", "Pay ₹500 to Sneha", "Show last 5 transactions" |
| Two-step voice confirm | App reads back your command before executing — no accidental transactions |
| Large tap targets | All buttons scale to 72dp+ for easier motor control |
| One-tap confirm | Skip double-tap gestures for users with limited dexterity |
| High contrast mode | WCAG AA-compliant color scheme for visual clarity |
| Adjustable text size | Small / Medium / Large font scale system-wide |
| Reduce motion | Disables animations for vestibular/cognitive accessibility |
| Screen reader support | Full semantic content descriptions on all interactive elements |
| Regional language voice | en-IN, Hindi, Odia, Bengali voice recognition support |
| Persistent preferences | All settings saved via DataStore, persist across app restarts |

---

## Tech Stack

```
Language        Kotlin
UI              Jetpack Compose + Material 3
Architecture    MVVM + Repository pattern
DI              Hilt (Dagger)
Backend         Firebase Firestore + Firebase Auth
Voice           Android SpeechRecognizer + TextToSpeech (on-device)
Preferences     Jetpack DataStore
Navigation      Compose Navigation
Async           Kotlin Coroutines + Flow
```

---

## Project Structure

```
app/src/main/java/com/accessbank/
├── AccessBankApp.kt              # Hilt application class
├── MainActivity.kt               # Entry point
├── model/
│   └── Models.kt                 # Data classes: User, BankAccount, Transaction, Bill, VoiceCommand
├── repository/
│   ├── BankingRepository.kt      # Firebase Firestore operations
│   └── AccessibilityRepository.kt # DataStore preferences
├── service/
│   ├── VoiceService.kt           # SpeechRecognizer + TTS wrapper
│   └── VoiceCommandParser.kt     # Regex-based intent parser
├── viewmodel/
│   ├── HomeViewModel.kt          # Balance, transactions, voice orchestration
│   ├── BillViewModel.kt          # Bill listing and payment
│   └── AccessibilityViewModel.kt # Accessibility settings state
├── ui/
│   ├── theme/Theme.kt            # High-contrast + font-scale aware theme
│   ├── navigation/NavHost.kt     # Compose navigation graph
│   ├── components/Components.kt  # Shared: VoiceButton, BalanceCard, TransactionRow, etc.
│   └── screens/
│       ├── HomeScreen.kt
│       ├── AccessibilityScreen.kt
│       ├── TransactionHistoryScreen.kt
│       └── BillPaymentScreen.kt
└── di/
    └── AppModule.kt              # Hilt Firebase providers
```

---

## Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android device or emulator running API 26+

### Setup

1. **Clone the repo**
   ```bash
   git clone https://github.com/YOUR_USERNAME/AccessBank.git
   cd AccessBank
   ```

2. **Set up Firebase**
   - Go to [Firebase Console](https://console.firebase.google.com)
   - Create a new project called `AccessBank`
   - Add an Android app with package name `com.accessbank`
   - Download `google-services.json` and place it in `app/`
   - Enable **Firestore Database** and **Authentication** (Anonymous sign-in)

3. **Firestore data structure**
   ```
   accounts/
     {docId}/
       userId: string
       accountNumber: string
       balance: number
       accountType: "Savings"
       bankName: "SBI"

   transactions/
     {docId}/
       userId: string
       type: "CREDIT" | "DEBIT"
       amount: number
       description: string
       category: string
       timestamp: timestamp
       status: "SUCCESS" | "PENDING" | "FAILED"

   bills/
     {docId}/
       userId: string
       provider: string
       category: string
       dueAmount: number
       dueDate: string
       isPaid: boolean
   ```

4. **Build and run**
   ```bash
   ./gradlew assembleDebug
   ```
   Or open in Android Studio and click Run.

### Permissions required
```xml
RECORD_AUDIO     — voice commands
USE_BIOMETRIC    — future biometric auth
INTERNET         — Firebase sync
VIBRATE          — haptic feedback on confirm
```

---

## Voice Command Reference

| Say | Action |
|---|---|
| "Check balance" / "Balance kya hai" | Reads balance aloud |
| "Pay ₹500 to Sneha" | Initiates transfer with spoken confirmation |
| "Pay electricity bill" | Opens bill payment |
| "Show last 5 transactions" / "History" | Loads transaction list |
| "Go home" / "Dashboard" | Navigates to home |
| "Settings" / "Accessibility" | Opens accessibility settings |
| "Yes" / "Haan" / "Confirm" | Confirms pending action |
| "No" / "Nahi" / "Cancel" | Cancels pending action |

---

## Accessibility Design Decisions

1. **Two-step spoken confirmation** — Every destructive action (transfer, bill pay) is read back before executing. Mirrors how a human teller confirms your request.
2. **Graceful voice fallback** — If noise is too high or speech is unclear, app returns to standard UI instead of leaving user stranded.
3. **Indian English + regional accent support** — `en-IN` locale explicitly set for SpeechRecognizer; Hindi/Odia commands handled via intent patterns.
4. **Semantic content descriptions** — Every `Icon`, `Button`, and interactive element has a `contentDescription` for TalkBack.
5. **No time-limited interactions** — No auto-dismissing toasts or timed confirmations.
6. **Font scale is system-wide** — TextSize preference wraps `CompositionLocalProvider` for `LocalDensity`, affecting all text uniformly.

---

## Motivation

This app was designed by Animesh Patra, a CSE student at NIT Durgapur and a PWD student with locomotor disability. The project is motivated by lived experience — existing banking apps like YONO SBI lack meaningful accessibility for users with motor impairments. AccessBank is a working proof of concept that banking can be fully voice-operable and motor-friendly without sacrificing security or functionality.

---

## Roadmap

- [ ] Biometric (fingerprint) authentication
- [ ] Caregiver / family view-only mode
- [ ] Dwell control (auto-tap on hover)
- [ ] Offline mode with local cache
- [ ] Sign language video banking agent integration
- [ ] OTP auto-read via SMS listener

---

## License

MIT License — free to use, modify, and distribute.

---

*Built for SBI Tech Internship 2024 application.*
