import SwiftUI
import Firebase

@main
struct AccessBankApp: App {
    @StateObject private var authVM = AuthViewModel()
    @StateObject private var accessibilityVM = AccessibilityViewModel()

    init() {
        FirebaseApp.configure()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(authVM)
                .environmentObject(accessibilityVM)
                .preferredColorScheme(accessibilityVM.state.highContrast ? .dark : nil)
        }
    }
}
