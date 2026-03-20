import SwiftUI

// MARK: - Transaction History Screen

struct TransactionHistoryScreen: View {
    @StateObject private var vm = TransactionHistoryViewModel()
    @EnvironmentObject var accessibilityVM: AccessibilityViewModel

    var body: some View {
        NavigationStack {
            ZStack {
                Color.accessNavy.ignoresSafeArea()

                VStack(spacing: 0) {
                    // Filter chips
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            FilterChip(
                                label: "All",
                                isSelected: vm.filterCategory == nil,
                                action: { vm.filterCategory = nil }
                            )
                            ForEach(TransactionCategory.allCases, id: \.self) { cat in
                                FilterChip(
                                    label: cat.label,
                                    isSelected: vm.filterCategory == cat,
                                    action: { vm.filterCategory = cat }
                                )
                            }
                        }
                        .padding(.horizontal, 16)
                        .padding(.vertical, 12)
                    }

                    if vm.isLoading {
                        Spacer()
                        ProgressView().tint(.accessBlue)
                        Spacer()
                    } else if vm.filtered.isEmpty {
                        Spacer()
                        VStack(spacing: 12) {
                            Image(systemName: "tray")
                                .font(.system(size: 40))
                                .foregroundColor(.accessMuted)
                            Text("No transactions found")
                                .foregroundColor(.accessMuted)
                        }
                        Spacer()
                    } else {
                        List {
                            ForEach(vm.filtered) { txn in
                                TransactionRow(
                                    transaction: txn,
                                    largeTapTargets: accessibilityVM.state.largeTapTargets
                                )
                                .listRowBackground(Color.accessNavyLight)
                                .listRowSeparatorTint(Color.white.opacity(0.07))
                            }
                        }
                        .listStyle(.plain)
                        .scrollContentBackground(.hidden)
                    }
                }
            }
            .navigationTitle("Transactions")
            .navigationBarTitleDisplayMode(.large)
            .toolbarColorScheme(.dark, for: .navigationBar)
        }
    }
}

struct FilterChip: View {
    let label: String
    let isSelected: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(label)
                .font(.system(size: 13, weight: .medium))
                .foregroundColor(isSelected ? .black : .accessMuted)
                .padding(.horizontal, 14)
                .padding(.vertical, 7)
                .background(isSelected ? Color.accessBlue : Color.accessNavyLight)
                .cornerRadius(20)
        }
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}

// MARK: - Bill Payment Screen

struct BillPaymentScreen: View {
    @StateObject private var vm = BillPaymentViewModel()
    @EnvironmentObject var accessibilityVM: AccessibilityViewModel
    @State private var selectedBill: Bill?
    @State private var showConfirm = false

    var body: some View {
        NavigationStack {
            ZStack {
                Color.accessNavy.ignoresSafeArea()

                Group {
                    if vm.isLoading {
                        ProgressView().tint(.accessBlue)
                    } else if vm.bills.isEmpty {
                        VStack(spacing: 14) {
                            Image(systemName: "checkmark.circle.fill")
                                .font(.system(size: 48))
                                .foregroundColor(.accessGreen)
                            Text("All bills paid!")
                                .font(.system(size: 18, weight: .semibold))
                                .foregroundColor(.white)
                            Text("No pending bills at the moment.")
                                .font(.system(size: 14))
                                .foregroundColor(.accessMuted)
                        }
                    } else {
                        List {
                            ForEach(vm.bills) { bill in
                                BillRow(
                                    bill: bill,
                                    largeTapTargets: accessibilityVM.state.largeTapTargets,
                                    onPay: {
                                        selectedBill = bill
                                        showConfirm = true
                                    }
                                )
                                .listRowBackground(Color.accessNavyLight)
                                .listRowSeparatorTint(Color.white.opacity(0.07))
                            }
                        }
                        .listStyle(.plain)
                        .scrollContentBackground(.hidden)
                    }
                }
            }
            .navigationTitle("Bill Payment")
            .navigationBarTitleDisplayMode(.large)
            .toolbarColorScheme(.dark, for: .navigationBar)
            .alert("Confirm payment", isPresented: $showConfirm) {
                Button("Pay now", role: .destructive) {
                    if let bill = selectedBill { vm.payBill(bill) }
                }
                Button("Cancel", role: .cancel) {}
            } message: {
                if let bill = selectedBill {
                    Text("Pay ₹\(Int(bill.dueAmount).formattedWithSeparator) to \(bill.provider)?")
                }
            }
            .alert("Payment successful", isPresented: Binding(
                get: { vm.paymentResult != nil },
                set: { if !$0 { vm.paymentResult = nil } }
            )) {
                Button("OK") { vm.paymentResult = nil }
            } message: {
                Text(vm.paymentResult ?? "")
            }
        }
    }
}

struct BillRow: View {
    let bill: Bill
    var largeTapTargets: Bool = false
    let onPay: () -> Void

    var body: some View {
        HStack(spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color(red: 0.17, green: 0.11, blue: 0.06))
                    .frame(width: 44, height: 44)
                Image(systemName: categoryIcon(bill.category))
                    .font(.system(size: 18))
                    .foregroundColor(Color(red: 0.94, green: 0.62, blue: 0.15))
            }

            VStack(alignment: .leading, spacing: 3) {
                Text(bill.provider)
                    .font(.system(size: largeTapTargets ? 16 : 15, weight: .medium))
                    .foregroundColor(.white)
                Text("\(bill.category) · Due \(bill.dueDate)")
                    .font(.system(size: 12))
                    .foregroundColor(.accessMuted)
            }

            Spacer()

            VStack(alignment: .trailing, spacing: 6) {
                Text("₹\(Int(bill.dueAmount).formattedWithSeparator)")
                    .font(.system(size: 15, weight: .semibold, design: .monospaced))
                    .foregroundColor(.white)
                Button("Pay now", action: onPay)
                    .font(.system(size: 12, weight: .medium))
                    .foregroundColor(.accessBlue)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 5)
                    .background(Color.accessBlue.opacity(0.15))
                    .cornerRadius(8)
            }
        }
        .padding(.vertical, 8)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(bill.provider) bill, ₹\(Int(bill.dueAmount)), due \(bill.dueDate)")
        .accessibilityAction(named: "Pay now") { onPay() }
    }

    private func categoryIcon(_ category: String) -> String {
        switch category.lowercased() {
        case "electricity", "light": return "bolt.fill"
        case "water": return "drop.fill"
        case "gas": return "flame.fill"
        case "internet": return "wifi"
        case "mobile", "phone": return "phone.fill"
        default: return "doc.text.fill"
        }
    }
}
