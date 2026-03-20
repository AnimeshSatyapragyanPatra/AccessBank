import Foundation
import FirebaseAuth
import FirebaseFirestore
import Combine

class BankingRepository: ObservableObject {
    private let db = Firestore.firestore()
    private var currentUserId: String { Auth.auth().currentUser?.uid ?? "" }

    // MARK: - Account

    func fetchAccount() async throws -> BankAccount? {
        let snapshot = try await db.collection("accounts")
            .whereField("userId", isEqualTo: currentUserId)
            .getDocuments()
        return try snapshot.documents.first?.data(as: BankAccount.self)
    }

    func listenToAccount(onChange: @escaping (BankAccount?) -> Void) -> ListenerRegistration {
        db.collection("accounts")
            .whereField("userId", isEqualTo: currentUserId)
            .addSnapshotListener { snapshot, _ in
                let account = try? snapshot?.documents.first?.data(as: BankAccount.self)
                onChange(account)
            }
    }

    // MARK: - Transactions

    func listenToTransactions(
        limit: Int = 20,
        onChange: @escaping ([Transaction]) -> Void
    ) -> ListenerRegistration {
        db.collection("transactions")
            .whereField("userId", isEqualTo: currentUserId)
            .order(by: "timestamp", descending: true)
            .limit(to: limit)
            .addSnapshotListener { snapshot, _ in
                let txns = snapshot?.documents.compactMap {
                    try? $0.data(as: Transaction.self)
                } ?? []
                onChange(txns)
            }
    }

    func initiateTransfer(recipientUpi: String, amount: Double, description: String) async throws {
        // Fetch current balance
        guard let account = try await fetchAccount() else {
            throw BankError.accountNotFound
        }
        guard account.balance >= amount else {
            throw BankError.insufficientBalance
        }

        let batch = db.batch()

        // Create transaction record
        let txnRef = db.collection("transactions").document()
        let txn = Transaction(
            id: txnRef.documentID,
            userId: currentUserId,
            type: .debit,
            amount: amount,
            description: description,
            category: .transfer,
            status: .success,
            recipientUpi: recipientUpi
        )
        try batch.setData(from: txn, forDocument: txnRef)

        // Deduct balance
        let accountRef = db.collection("accounts").document(account.id)
        batch.updateData(["balance": account.balance - amount], forDocument: accountRef)

        try await batch.commit()
    }

    // MARK: - Bills

    func listenToBills(onChange: @escaping ([Bill]) -> Void) -> ListenerRegistration {
        db.collection("bills")
            .whereField("userId", isEqualTo: currentUserId)
            .whereField("isPaid", isEqualTo: false)
            .addSnapshotListener { snapshot, _ in
                let bills = snapshot?.documents.compactMap {
                    try? $0.data(as: Bill.self)
                } ?? []
                onChange(bills)
            }
    }

    func payBill(_ bill: Bill) async throws {
        guard let account = try await fetchAccount() else {
            throw BankError.accountNotFound
        }
        guard account.balance >= bill.dueAmount else {
            throw BankError.insufficientBalance
        }

        let batch = db.batch()

        let billRef = db.collection("bills").document(bill.id)
        batch.updateData(["isPaid": true], forDocument: billRef)

        let txnRef = db.collection("transactions").document()
        let txn = Transaction(
            id: txnRef.documentID,
            userId: currentUserId,
            type: .debit,
            amount: bill.dueAmount,
            description: "\(bill.provider) bill",
            category: .billPayment,
            status: .success
        )
        try batch.setData(from: txn, forDocument: txnRef)

        let accountRef = db.collection("accounts").document(account.id)
        batch.updateData(["balance": account.balance - bill.dueAmount], forDocument: accountRef)

        try await batch.commit()
    }

    // MARK: - Seed demo data (for testing)

    func seedDemoDataIfNeeded() async {
        guard let account = try? await fetchAccount(), account == nil else { return }

        let accountRef = db.collection("accounts").document()
        let demoAccount = BankAccount(
            id: accountRef.documentID,
            userId: currentUserId,
            accountNumber: "3456789012345",
            accountType: "Savings",
            balance: 248500.0,
            bankName: "SBI"
        )
        try? accountRef.setData(from: demoAccount)

        let demoTxns: [(String, Double, TransactionType, TransactionCategory)] = [
            ("Salary credit", 32000, .credit, .salary),
            ("Electricity bill", 1240, .debit, .billPayment),
            ("Grocery - BigBasket", 890, .debit, .shopping),
            ("UPI Transfer", 500, .debit, .transfer),
            ("Freelance payment", 8000, .credit, .transfer)
        ]

        for (desc, amount, type, category) in demoTxns {
            let ref = db.collection("transactions").document()
            let txn = Transaction(
                id: ref.documentID,
                userId: currentUserId,
                type: type,
                amount: amount,
                description: desc,
                category: category,
                status: .success
            )
            try? ref.setData(from: txn)
        }

        let billRef = db.collection("bills").document()
        let bill = Bill(
            id: billRef.documentID,
            userId: currentUserId,
            category: "Electricity",
            provider: "WBSEDCL",
            consumerNumber: "CA123456",
            dueAmount: 1450.0,
            dueDate: "Mar 25, 2026",
            isPaid: false
        )
        try? billRef.setData(from: bill)
    }
}

enum BankError: LocalizedError {
    case accountNotFound
    case insufficientBalance
    case transferFailed(String)

    var errorDescription: String? {
        switch self {
        case .accountNotFound: return "Account not found."
        case .insufficientBalance: return "Insufficient balance for this transaction."
        case .transferFailed(let msg): return "Transfer failed: \(msg)"
        }
    }
}
