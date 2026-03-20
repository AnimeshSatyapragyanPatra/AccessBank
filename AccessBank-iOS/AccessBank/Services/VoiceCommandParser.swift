import Foundation

class VoiceCommandParser {

    func parse(_ input: String) -> VoiceCommand {
        let text = input.trimmingCharacters(in: .whitespaces).lowercased()

        // Confirm / Cancel (check first — short commands)
        if matches(text, patterns: ["^(yes|haan|confirm|ok|okay|proceed|ha)$"]) {
            return VoiceCommand(raw: input, intent: .confirm)
        }
        if matches(text, patterns: ["^(no|nahi|cancel|back|stop|nope)$"]) {
            return VoiceCommand(raw: input, intent: .cancel)
        }

        // Balance
        if matches(text, patterns: [
            "check.*balance", "show.*balance", "what.*balance",
            "balance check", "kitna paisa", "mera balance"
        ]) {
            return VoiceCommand(raw: input, intent: .balanceQuery)
        }

        // Transfer — extract amount and recipient
        if matches(text, patterns: [
            "pay.*\\d+", "send.*\\d+", "transfer.*\\d+", "\\d+.*rupees?.*to", "\\d+.*rs.*to"
        ]) {
            let amount = extractAmount(from: text)
            let recipient = extractRecipient(from: text)
            return VoiceCommand(raw: input, intent: .transfer, amount: amount, recipientName: recipient)
        }

        // Bill payment
        if matches(text, patterns: [
            "pay.*bill", "electricity bill", "water bill",
            "gas bill", "internet bill", "mobile bill", "phone bill"
        ]) {
            return VoiceCommand(raw: input, intent: .billPay)
        }

        // Transaction history
        if matches(text, patterns: [
            "last.*transactions?", "recent transactions?",
            "transaction history", "show transactions?", "history"
        ]) {
            let count = extractNumber(from: text) ?? 5
            return VoiceCommand(raw: input, intent: .txnHistory, count: count)
        }

        // Navigation
        if matches(text, patterns: ["go.*home", "open home", "dashboard", "home"]) {
            return VoiceCommand(raw: input, intent: .navigateHome)
        }
        if matches(text, patterns: ["accessibility", "settings", "open settings"]) {
            return VoiceCommand(raw: input, intent: .navigateAccessibility)
        }

        return VoiceCommand(raw: input, intent: .unknown)
    }

    func confirmationText(for command: VoiceCommand) -> String {
        switch command.intent {
        case .balanceQuery:
            return "Checking your account balance."
        case .transfer:
            let amt = command.amount.map { "₹\(Int($0))" } ?? "some amount"
            let name = command.recipientName ?? "the recipient"
            return "You want to send \(amt) to \(name). Say yes to confirm or no to cancel."
        case .billPay:
            return "Opening bill payment. Say yes to continue."
        case .txnHistory:
            return "Showing your last \(command.count ?? 5) transactions."
        case .navigateHome:
            return "Going to home screen."
        case .navigateAccessibility:
            return "Opening accessibility settings."
        case .confirm:
            return "Confirmed."
        case .cancel:
            return "Cancelled."
        case .unknown:
            return "Sorry, I didn't understand that. Please try again."
        default:
            return "Processing your request."
        }
    }

    // MARK: - Private helpers

    private func matches(_ text: String, patterns: [String]) -> Bool {
        patterns.contains { pattern in
            text.range(of: pattern, options: .regularExpression) != nil
        }
    }

    private func extractAmount(from text: String) -> Double? {
        let pattern = "(\\d+(?:,\\d+)*(?:\\.\\d+)?)"
        guard let match = text.range(of: pattern, options: .regularExpression) else { return nil }
        let numStr = String(text[match]).replacingOccurrences(of: ",", with: "")
        return Double(numStr)
    }

    private func extractRecipient(from text: String) -> String? {
        let pattern = "(?:to|ko)\\s+([a-z]+(?:\\s+[a-z]+)?)"
        guard let range = text.range(of: pattern, options: .regularExpression) else { return nil }
        let match = String(text[range])
        let parts = match.components(separatedBy: CharacterSet(charactersIn: " "))
        return parts.dropFirst().joined(separator: " ").capitalized
    }

    private func extractNumber(from text: String) -> Int? {
        let pattern = "(\\d+)"
        guard let range = text.range(of: pattern, options: .regularExpression) else { return nil }
        return Int(String(text[range]))
    }
}
