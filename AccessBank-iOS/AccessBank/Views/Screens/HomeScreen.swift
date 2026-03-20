import SwiftUI

struct HomeScreen: View {
    @StateObject private var vm = HomeViewModel()
    @EnvironmentObject var accessibilityVM: AccessibilityViewModel
    @State private var showPermissionAlert = false

    private var access: AccessibilityState { accessibilityVM.state }

    var body: some View {
        NavigationStack {
            ZStack(alignment: .bottomTrailing) {
                Color.accessNavy.ignoresSafeArea()

                ScrollView(showsIndicators: false) {
                    VStack(alignment: .leading, spacing: 20) {

                        // Balance card
                        BalanceCard(account: vm.account)

                        // Voice confirmation banner
                        if let confirmText = vm.voiceConfirmationText {
                            VoiceConfirmationBanner(text: confirmText)
                                .transition(.move(edge: .top).combined(with: .opacity))
                        }

                        // Error banner
                        if let error = vm.error {
                            ErrorBanner(message: error, onDismiss: vm.dismissError)
                        }

                        // Voice status
                        if case .listening = vm.voiceService.state {
                            HStack(spacing: 8) {
                                ProgressView()
                                    .progressViewStyle(CircularProgressViewStyle(tint: .accessBlue))
                                    .scaleEffect(0.8)
                                Text("Listening… speak your command")
                                    .font(.system(size: 13))
                                    .foregroundColor(.accessBlue)
                            }
                            .padding(12)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .background(Color.accessBlue.opacity(0.1))
                            .cornerRadius(12)
                            .transition(.opacity)
                        }

                        // Quick actions
                        SectionHeader(title: "Quick actions")
                        LazyVGrid(
                            columns: [GridItem(.flexible()), GridItem(.flexible()),
                                      GridItem(.flexible()), GridItem(.flexible())],
                            spacing: 10
                        ) {
                            QuickActionButton(
                                label: "Voice pay",
                                systemImage: "mic.fill",
                                color: .accessBlue,
                                action: { requestVoice() },
                                largeTapTargets: access.largeTapTargets
                            )
                            QuickActionButton(
                                label: "Transfer",
                                systemImage: "arrow.left.arrow.right",
                                color: .accessGreen,
                                action: {},
                                largeTapTargets: access.largeTapTargets
                            )
                            QuickActionButton(
                                label: "Bills",
                                systemImage: "doc.text.fill",
                                color: Color(red: 0.94, green: 0.62, blue: 0.15),
                                action: {},
                                largeTapTargets: access.largeTapTargets
                            )
                            QuickActionButton(
                                label: "History",
                                systemImage: "clock.arrow.circlepath",
                                color: .accessMuted,
                                action: {},
                                largeTapTargets: access.largeTapTargets
                            )
                        }

                        // Recent transactions
                        HStack {
                            SectionHeader(title: "Recent transactions")
                            Spacer()
                            Text("See all")
                                .font(.system(size: 13))
                                .foregroundColor(.accessBlue)
                        }

                        if vm.isLoading {
                            ProgressView()
                                .tint(.accessBlue)
                                .frame(maxWidth: .infinity)
                                .padding()
                        } else if vm.transactions.isEmpty {
                            Text("No transactions yet.")
                                .font(.system(size: 14))
                                .foregroundColor(.accessMuted)
                                .padding(.vertical)
                        } else {
                            VStack(spacing: 0) {
                                ForEach(vm.transactions.prefix(6)) { txn in
                                    TransactionRow(transaction: txn, largeTapTargets: access.largeTapTargets)
                                    if txn.id != vm.transactions.prefix(6).last?.id {
                                        Divider().background(Color.white.opacity(0.07))
                                    }
                                }
                            }
                            .padding(14)
                            .background(Color.accessNavyLight)
                            .cornerRadius(16)
                        }

                        Spacer(minLength: 80)
                    }
                    .padding(16)
                }

                // Voice FAB
                if access.voiceAssistantEnabled {
                    VoiceButton(
                        isListening: {
                            if case .listening = vm.voiceService.state { return true }
                            return false
                        }(),
                        onTap: {
                            if case .listening = vm.voiceService.state {
                                vm.stopVoice()
                            } else {
                                requestVoice()
                            }
                        },
                        largeTapTargets: access.largeTapTargets
                    )
                    .padding(20)
                }
            }
            .navigationTitle("AccessBank")
            .navigationBarTitleDisplayMode(.large)
            .toolbarColorScheme(.dark, for: .navigationBar)
        }
        .alert("Transfer complete", isPresented: Binding(
            get: { vm.transferResult != nil },
            set: { if !$0 { vm.dismissTransferResult() } }
        )) {
            Button("OK") { vm.dismissTransferResult() }
        } message: {
            Text(vm.transferResult ?? "")
        }
        .alert("Microphone access needed", isPresented: $showPermissionAlert) {
            Button("Open Settings") {
                if let url = URL(string: UIApplication.openSettingsURLString) {
                    UIApplication.shared.open(url)
                }
            }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("AccessBank needs microphone access to use voice commands.")
        }
    }

    private func requestVoice() {
        vm.voiceService.requestPermissions { granted in
            if granted { vm.startVoice() }
            else { showPermissionAlert = true }
        }
    }
}
