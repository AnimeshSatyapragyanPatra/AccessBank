import Foundation
import Combine
import FirebaseAuth

// MARK: - Auth ViewModel

class AuthViewModel: ObservableObject {
    @Published var isSignedIn: Bool = false

    init() {
        isSignedIn = Auth.auth().currentUser != nil
    }

    func signInAnonymously() {
        Auth.auth().signInAnonymously { [weak self] result, error in
            DispatchQueue.main.async {
                self?.isSignedIn = result?.user != nil
            }
        }
    }
}

// MARK: - Accessibility ViewModel

class AccessibilityViewModel: ObservableObject {
    @Published var state = AccessibilityState()

    private let defaults = UserDefaults.standard
    private let keyPrefix = "accessibility_"

    init() {
        loadFromDefaults()
    }

    private func loadFromDefaults() {
        state.highContrast = defaults.object(forKey: keyPrefix + "highContrast") as? Bool ?? true
        state.reduceMotion = defaults.bool(forKey: keyPrefix + "reduceMotion")
        state.oneTapConfirm = defaults.object(forKey: keyPrefix + "oneTapConfirm") as? Bool ?? true
        state.largeTapTargets = defaults.object(forKey: keyPrefix + "largeTapTargets") as? Bool ?? true
        state.screenReader = defaults.bool(forKey: keyPrefix + "screenReader")
        state.voiceAssistantEnabled = defaults.object(forKey: keyPrefix + "voiceEnabled") as? Bool ?? true
        if let sizeRaw = defaults.string(forKey: keyPrefix + "textSize"),
           let size = TextSizeOption(rawValue: sizeRaw) {
            state.textSize = size
        }
    }

    func setHighContrast(_ v: Bool) { state.highContrast = v; save("highContrast", v) }
    func setTextSize(_ v: TextSizeOption) { state.textSize = v; save("textSize", v.rawValue) }
    func setReduceMotion(_ v: Bool) { state.reduceMotion = v; save("reduceMotion", v) }
    func setOneTapConfirm(_ v: Bool) { state.oneTapConfirm = v; save("oneTapConfirm", v) }
    func setLargeTapTargets(_ v: Bool) { state.largeTapTargets = v; save("largeTapTargets", v) }
    func setScreenReader(_ v: Bool) { state.screenReader = v; save("screenReader", v) }
    func setVoiceEnabled(_ v: Bool) { state.voiceAssistantEnabled = v; save("voiceEnabled", v) }

    private func save(_ key: String, _ value: Any) {
        defaults.set(value, forKey: keyPrefix + key)
    }
}

// MARK: - Home ViewModel

class HomeViewModel: ObservableObject {
    @Published var account: BankAccount?
    @Published var transactions: [Transaction] = []
    @Published var isLoading = true
    @Published var error: String?
    @Published var pendingCommand: VoiceCommand?
    @Published var voiceConfirmationText: String?
    @Published var transferResult: String?

    private let repository = BankingRepository()
    let voiceService = VoiceService()
    private let parser = VoiceCommandParser()
    private var cancellables = Set<AnyCancellable>()
    private var accountListener: Any?
    private var txnListener: Any?

    init() {
        loadData()
        observeVoice()
    }

    private func loadData() {
        accountListener = repository.listenToAccount { [weak self] account in
            DispatchQueue.main.async {
                self?.account = account
                self?.isLoading = false
                if account == nil {
                    Task { await self?.repository.seedDemoDataIfNeeded() }
                }
            }
        }
        txnListener = repository.listenToTransactions { [weak self] txns in
            DispatchQueue.main.async { self?.transactions = txns }
        }
    }

    private func observeVoice() {
        voiceService.$state
            .receive(on: DispatchQueue.main)
            .sink { [weak self] state in
                if case .result(let text) = state {
                    self?.handleVoiceResult(text)
                }
            }
            .store(in: &cancellables)
    }

    func handleVoiceResult(_ text: String) {
        if let pending = pendingCommand {
            let confirmCmd = parser.parse(text)
            switch confirmCmd.intent {
            case .confirm:
                executeCommand(pending)
            case .cancel:
                voiceService.speak("Cancelled.")
                pendingCommand = nil
                voiceConfirmationText = nil
            default:
                voiceService.speak("Please say yes to confirm or no to cancel.")
            }
            return
        }

        let command = parser.parse(text)
        let confirmText = parser.confirmationText(for: command)

        switch command.intent {
        case .balanceQuery, .txnHistory, .navigateHome, .navigateAccessibility:
            voiceService.speak(confirmText)
            executeCommand(command)
        case .transfer:
            voiceService.speak(confirmText)
            pendingCommand = command
            voiceConfirmationText = confirmText
        default:
            voiceService.speak(confirmText)
        }
    }

    private func executeCommand(_ command: VoiceCommand) {
        pendingCommand = nil
        voiceConfirmationText = nil

        switch command.intent {
        case .balanceQuery:
            let bal = account.map { "₹\(Int($0.balance).formattedWithSeparator)" } ?? "unavailable"
            voiceService.speak("Your balance is \(bal)")
        case .transfer:
            guard let amount = command.amount else { return }
            let upi = command.recipientUpi ?? "\(command.recipientName?.lowercased() ?? "user")@upi"
            Task {
                do {
                    try await repository.initiateTransfer(
                        recipientUpi: upi,
                        amount: amount,
                        description: "Voice transfer"
                    )
                    await MainActor.run {
                        voiceService.speak("Transfer of ₹\(Int(amount)) successful.")
                        transferResult = "Transfer of ₹\(Int(amount).formattedWithSeparator) completed!"
                    }
                } catch {
                    await MainActor.run {
                        voiceService.speak("Transfer failed. \(error.localizedDescription)")
                        self.error = error.localizedDescription
                    }
                }
            }
        default: break
        }
    }

    func startVoice() { voiceService.startListening() }
    func stopVoice() { voiceService.stopListening() }
    func dismissError() { error = nil }
    func dismissTransferResult() { transferResult = nil }
}

// MARK: - Transaction History ViewModel

class TransactionHistoryViewModel: ObservableObject {
    @Published var transactions: [Transaction] = []
    @Published var isLoading = true
    @Published var filterCategory: TransactionCategory?

    private let repository = BankingRepository()

    var filtered: [Transaction] {
        guard let cat = filterCategory else { return transactions }
        return transactions.filter { $0.category == cat }
    }

    init() {
        _ = repository.listenToTransactions(limit: 50) { [weak self] txns in
            DispatchQueue.main.async {
                self?.transactions = txns
                self?.isLoading = false
            }
        }
    }
}

// MARK: - Bills ViewModel

class BillPaymentViewModel: ObservableObject {
    @Published var bills: [Bill] = []
    @Published var isLoading = true
    @Published var paymentResult: String?
    @Published var error: String?

    private let repository = BankingRepository()

    init() {
        _ = repository.listenToBills { [weak self] bills in
            DispatchQueue.main.async {
                self?.bills = bills
                self?.isLoading = false
            }
        }
    }

    func payBill(_ bill: Bill) {
        Task {
            do {
                try await repository.payBill(bill)
                await MainActor.run {
                    paymentResult = "₹\(Int(bill.dueAmount).formattedWithSeparator) paid to \(bill.provider) successfully!"
                }
            } catch {
                await MainActor.run { self.error = error.localizedDescription }
            }
        }
    }
}
