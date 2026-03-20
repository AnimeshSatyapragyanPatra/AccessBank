import SwiftUI

struct ContentView: View {
    @EnvironmentObject var authVM: AuthViewModel

    var body: some View {
        Group {
            if authVM.isSignedIn {
                MainTabView()
            } else {
                SplashView()
                    .onAppear { authVM.signInAnonymously() }
            }
        }
    }
}

struct MainTabView: View {
    @EnvironmentObject var accessibilityVM: AccessibilityViewModel

    var body: some View {
        TabView {
            HomeScreen()
                .tabItem {
                    Label("Home", systemImage: "house.fill")
                }

            TransactionHistoryScreen()
                .tabItem {
                    Label("History", systemImage: "list.bullet.rectangle")
                }

            BillPaymentScreen()
                .tabItem {
                    Label("Bills", systemImage: "doc.text.fill")
                }

            AccessibilityScreen()
                .tabItem {
                    Label("Access", systemImage: "figure.roll")
                }
        }
        .tint(.accessBlue)
        .scaleEffect(1.0) // base for large tap target adjustments
    }
}

struct SplashView: View {
    var body: some View {
        ZStack {
            Color.accessNavy.ignoresSafeArea()
            VStack(spacing: 16) {
                Image(systemName: "building.columns.fill")
                    .font(.system(size: 56))
                    .foregroundColor(.accessBlue)
                Text("AccessBank")
                    .font(.largeTitle.bold())
                    .foregroundColor(.white)
                Text("Banking for everyone")
                    .font(.subheadline)
                    .foregroundColor(.accessMuted)
                ProgressView()
                    .tint(.accessBlue)
                    .padding(.top, 24)
            }
        }
    }
}
