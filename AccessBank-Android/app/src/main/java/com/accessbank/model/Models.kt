package com.accessbank.model

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val accountNumber: String = "",
    val ifscCode: String = "",
    val isPwdUser: Boolean = false,
    val disabilityType: String = ""
)

data class BankAccount(
    val id: String = "",
    val userId: String = "",
    val accountNumber: String = "",
    val accountType: String = "Savings",
    val balance: Double = 0.0,
    val bankName: String = "SBI"
)

data class Transaction(
    val id: String = "",
    val userId: String = "",
    val type: TransactionType = TransactionType.DEBIT,
    val amount: Double = 0.0,
    val description: String = "",
    val category: TransactionCategory = TransactionCategory.OTHER,
    val timestamp: Timestamp = Timestamp.now(),
    val status: TransactionStatus = TransactionStatus.SUCCESS,
    val recipientName: String = "",
    val recipientUpi: String = ""
)

enum class TransactionType { CREDIT, DEBIT }

enum class TransactionStatus { SUCCESS, PENDING, FAILED }

enum class TransactionCategory {
    TRANSFER, BILL_PAYMENT, SALARY, SHOPPING, FOOD, TRANSPORT, OTHER
}

data class Bill(
    val id: String = "",
    val category: String = "",
    val provider: String = "",
    val consumerNumber: String = "",
    val dueAmount: Double = 0.0,
    val dueDate: String = "",
    val isPaid: Boolean = false
)

data class VoiceCommand(
    val raw: String,
    val intent: VoiceIntent,
    val amount: Double? = null,
    val recipientName: String? = null,
    val recipientUpi: String? = null,
    val count: Int? = null
)

enum class VoiceIntent {
    BALANCE_QUERY,
    TRANSFER,
    BILL_PAY,
    TXN_HISTORY,
    NAVIGATE_HOME,
    NAVIGATE_BACK,
    NAVIGATE_ACCESSIBILITY,
    CONFIRM,
    CANCEL,
    UNKNOWN
}

data class AccessibilityState(
    val highContrast: Boolean = true,
    val textSize: TextSize = TextSize.MEDIUM,
    val reduceMotion: Boolean = false,
    val oneTapConfirm: Boolean = true,
    val largeTapTargets: Boolean = true,
    val screenReader: Boolean = false,
    val voiceAssistantEnabled: Boolean = true,
    val preferredLanguage: String = "en"
)

enum class TextSize(val scale: Float) {
    SMALL(0.85f),
    MEDIUM(1.0f),
    LARGE(1.2f)
}
