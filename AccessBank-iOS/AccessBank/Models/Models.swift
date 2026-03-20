import Foundation
import FirebaseFirestore

// MARK: - User

struct User: Codable, Identifiable {
    var id: String = ""
    var name: String = ""
    var phone: String = ""
    var accountNumber: String = ""
    var ifscCode: String = ""
    var isPwdUser: Bool = false
    var disabilityType: String = ""
}

// MARK: - Bank Account

struct BankAccount: Codable, Identifiable {
    var id: String = ""
    var userId: String = ""
    var accountNumber: String = ""
    var accountType: String = "Savings"
    var balance: Double = 0.0
    var bankName: String = "SBI"
}

// MARK: - Transaction

struct Transaction: Codable, Identifiable {
    var id: String = ""
    var userId: String = ""
    var type: TransactionType = .debit
    var amount: Double = 0.0
    var description: String = ""
    var category: TransactionCategory = .other
    @ServerTimestamp var timestamp: Date?
    var status: TransactionStatus = .success
    var recipientName: String = ""
    var recipientUpi: String = ""

    var formattedAmount: String {
        let prefix = type == .credit ? "+" : "-"
        return "\(prefix)₹\(Int(amount).formattedWithSeparator)"
    }

    var formattedDate: String {
        guard let date = timestamp else { return "" }
        let cal = Calendar.current
        if cal.isDateInToday(date) {
            return "Today, \(date.formatted(date: .omitted, time: .shortened))"
        } else if cal.isDateInYesterday(date) {
            return "Yesterday, \(date.formatted(date: .omitted, time: .shortened))"
        }
        return date.formatted(date: .abbreviated, time: .shortened)
    }
}

enum TransactionType: String, Codable { case credit, debit }
enum TransactionStatus: String, Codable { case success, pending, failed }
enum TransactionCategory: String, Codable, CaseIterable {
    case transfer, billPayment, salary, shopping, food, transport, other

    var icon: String {
        switch self {
        case .transfer: return "arrow.left.arrow.right"
        case .billPayment: return "doc.text"
        case .salary: return "briefcase"
        case .shopping: return "bag"
        case .food: return "fork.knife"
        case .transport: return "car"
        case .other: return "circle.grid.2x2"
        }
    }

    var label: String {
        switch self {
        case .transfer: return "Transfer"
        case .billPayment: return "Bill"
        case .salary: return "Salary"
        case .shopping: return "Shopping"
        case .food: return "Food"
        case .transport: return "Transport"
        case .other: return "Other"
        }
    }
}

// MARK: - Bill

struct Bill: Codable, Identifiable {
    var id: String = ""
    var userId: String = ""
    var category: String = ""
    var provider: String = ""
    var consumerNumber: String = ""
    var dueAmount: Double = 0.0
    var dueDate: String = ""
    var isPaid: Bool = false
}

// MARK: - Voice

struct VoiceCommand {
    let raw: String
    let intent: VoiceIntent
    var amount: Double?
    var recipientName: String?
    var recipientUpi: String?
    var count: Int?
}

enum VoiceIntent {
    case balanceQuery
    case transfer
    case billPay
    case txnHistory
    case navigateHome
    case navigateBack
    case navigateAccessibility
    case confirm
    case cancel
    case unknown
}

// MARK: - Accessibility

struct AccessibilityState {
    var highContrast: Bool = true
    var textSize: TextSizeOption = .medium
    var reduceMotion: Bool = false
    var oneTapConfirm: Bool = true
    var largeTapTargets: Bool = true
    var screenReader: Bool = false
    var voiceAssistantEnabled: Bool = true
    var preferredLanguage: String = "en-IN"
}

enum TextSizeOption: String, CaseIterable {
    case small, medium, large

    var scale: CGFloat {
        switch self { case .small: return 0.85; case .medium: return 1.0; case .large: return 1.2 }
    }

    var label: String { rawValue.capitalized }
}

// MARK: - Helpers

extension Int {
    var formattedWithSeparator: String {
        let formatter = NumberFormatter()
        formatter.numberStyle = .decimal
        formatter.locale = Locale(identifier: "en_IN")
        return formatter.string(from: NSNumber(value: self)) ?? "\(self)"
    }
}
