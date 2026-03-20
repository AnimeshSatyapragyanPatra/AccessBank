import SwiftUI

// MARK: - Color palette

extension Color {
    static let accessNavy = Color(red: 0.05, green: 0.08, blue: 0.15)
    static let accessNavyLight = Color(red: 0.10, green: 0.15, blue: 0.25)
    static let accessBlue = Color(red: 0.31, green: 0.61, blue: 1.0)
    static let accessMuted = Color(red: 0.42, green: 0.49, blue: 0.70)
    static let accessGreen = Color(red: 0.29, green: 0.87, blue: 0.50)
    static let accessRed = Color(red: 1.0, green: 0.42, blue: 0.42)
}

// MARK: - Voice Button

struct VoiceButton: View {
    let isListening: Bool
    let onTap: () -> Void
    let size: CGFloat

    @State private var pulse = false

    init(isListening: Bool, onTap: @escaping () -> Void, largeTapTargets: Bool = false) {
        self.isListening = isListening
        self.onTap = onTap
        self.size = largeTapTargets ? 72 : 56
    }

    var body: some View {
        Button(action: onTap) {
            ZStack {
                if isListening {
                    Circle()
                        .fill(Color.accessBlue.opacity(0.3))
                        .frame(width: size * 1.4, height: size * 1.4)
                        .scaleEffect(pulse ? 1.2 : 1.0)
                        .animation(.easeInOut(duration: 0.7).repeatForever(autoreverses: true), value: pulse)
                }
                Circle()
                    .fill(isListening ? Color.accessBlue : Color.accessNavyLight)
                    .frame(width: size, height: size)
                    .overlay(
                        Circle().stroke(Color.accessBlue.opacity(0.5), lineWidth: 1)
                    )
                Image(systemName: isListening ? "mic.fill" : "mic")
                    .font(.system(size: size * 0.38, weight: .medium))
                    .foregroundColor(isListening ? .white : .accessBlue)
            }
        }
        .accessibilityLabel(isListening ? "Stop voice command" : "Start voice command")
        .onAppear { if isListening { pulse = true } }
        .onChange(of: isListening) { pulse = $0 }
    }
}

// MARK: - Balance Card

struct BalanceCard: View {
    let account: BankAccount?

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("TOTAL BALANCE")
                .font(.system(size: 11, weight: .medium, design: .monospaced))
                .foregroundColor(.accessMuted)
                .kerning(1)

            Text(account.map { "₹\(Int($0.balance).formattedWithSeparator)" } ?? "—")
                .font(.system(size: 34, weight: .semibold, design: .monospaced))
                .foregroundColor(.accessBlue)

            Text(account.map { "SBI Savings · XXXX \(String($0.accountNumber.suffix(4)))" } ?? "Loading...")
                .font(.system(size: 13))
                .foregroundColor(.accessMuted)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(20)
        .background(Color.accessNavyLight)
        .cornerRadius(20)
        .overlay(
            RoundedRectangle(cornerRadius: 20)
                .stroke(Color.accessBlue.opacity(0.25), lineWidth: 1)
        )
    }
}

// MARK: - Quick Action Button

struct QuickActionButton: View {
    let label: String
    let systemImage: String
    let color: Color
    let action: () -> Void
    var largeTapTargets: Bool = false

    var body: some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 8) {
                Image(systemName: systemImage)
                    .font(.system(size: 20, weight: .medium))
                    .foregroundColor(color)
                Text(label)
                    .font(.system(size: largeTapTargets ? 14 : 12, weight: .medium))
                    .foregroundColor(.white.opacity(0.85))
            }
            .frame(maxWidth: .infinity, minHeight: largeTapTargets ? 80 : 70, alignment: .leading)
            .padding(12)
            .background(Color.accessNavyLight)
            .cornerRadius(16)
            .overlay(
                RoundedRectangle(cornerRadius: 16)
                    .stroke(Color.white.opacity(0.08), lineWidth: 0.5)
            )
        }
        .accessibilityLabel(label)
    }
}

// MARK: - Transaction Row

struct TransactionRow: View {
    let transaction: Transaction
    var largeTapTargets: Bool = false

    var body: some View {
        HStack(spacing: 12) {
            ZStack {
                RoundedRectangle(cornerRadius: 10)
                    .fill(Color.accessNavyLight)
                    .frame(width: 40, height: 40)
                Image(systemName: transaction.category.icon)
                    .font(.system(size: 15))
                    .foregroundColor(.accessBlue)
            }

            VStack(alignment: .leading, spacing: 2) {
                Text(transaction.description.isEmpty ? transaction.category.label : transaction.description)
                    .font(.system(size: largeTapTargets ? 15 : 14, weight: .medium))
                    .foregroundColor(.white)
                Text(transaction.formattedDate)
                    .font(.system(size: 12))
                    .foregroundColor(.accessMuted)
            }

            Spacer()

            Text(transaction.formattedAmount)
                .font(.system(size: 14, weight: .semibold, design: .monospaced))
                .foregroundColor(transaction.type == .credit ? .accessGreen : .accessRed)
        }
        .padding(.vertical, largeTapTargets ? 10 : 7)
        .contentShape(Rectangle())
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(transaction.description), \(transaction.formattedAmount), \(transaction.formattedDate)")
    }
}

// MARK: - Voice Confirmation Banner

struct VoiceConfirmationBanner: View {
    let text: String

    var body: some View {
        HStack(spacing: 10) {
            Circle()
                .fill(Color.accessBlue)
                .frame(width: 8, height: 8)
            Text(text)
                .font(.system(size: 14))
                .foregroundColor(.white.opacity(0.9))
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(14)
        .background(Color.accessBlue.opacity(0.15))
        .cornerRadius(16)
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(Color.accessBlue.opacity(0.4), lineWidth: 1)
        )
    }
}

// MARK: - Accessibility Toggle Row

struct AccessibilityToggleRow: View {
    let label: String
    let description: String
    @Binding var value: Bool
    var onChange: ((Bool) -> Void)? = nil

    var body: some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text(label)
                    .font(.system(size: 15, weight: .medium))
                    .foregroundColor(.white)
                Text(description)
                    .font(.system(size: 12))
                    .foregroundColor(.accessMuted)
            }
            Spacer()
            Toggle("", isOn: Binding(
                get: { value },
                set: { newVal in value = newVal; onChange?(newVal) }
            ))
            .labelsHidden()
            .tint(.accessBlue)
        }
        .padding(.vertical, 8)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(label). \(description). \(value ? "On" : "Off")")
    }
}

// MARK: - Section Header

struct SectionHeader: View {
    let title: String

    var body: some View {
        Text(title.uppercased())
            .font(.system(size: 11, weight: .medium, design: .monospaced))
            .foregroundColor(.accessMuted)
            .kerning(0.5)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

// MARK: - Error Banner

struct ErrorBanner: View {
    let message: String
    let onDismiss: () -> Void

    var body: some View {
        HStack {
            Image(systemName: "exclamationmark.triangle.fill")
                .foregroundColor(.accessRed)
            Text(message)
                .font(.system(size: 14))
                .foregroundColor(.white)
            Spacer()
            Button(action: onDismiss) {
                Image(systemName: "xmark")
                    .foregroundColor(.accessMuted)
            }
        }
        .padding(14)
        .background(Color.accessRed.opacity(0.15))
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.accessRed.opacity(0.3), lineWidth: 1))
    }
}
