package com.accessbank.service

import com.accessbank.model.VoiceCommand
import com.accessbank.model.VoiceIntent
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceCommandParser @Inject constructor() {

    // Regex patterns for intent detection
    private val balancePatterns = listOf(
        Regex("(check|show|what('?s| is)?) (my )?balance", RegexOption.IGNORE_CASE),
        Regex("balance (check|query|kya hai)", RegexOption.IGNORE_CASE),
        Regex("kitna paisa hai", RegexOption.IGNORE_CASE)
    )

    private val transferPatterns = listOf(
        Regex("(pay|send|transfer) .*?(\\d+)", RegexOption.IGNORE_CASE),
        Regex("(\\d+) (rupees?|rs\\.?|₹)? (to|ko) (.+)", RegexOption.IGNORE_CASE)
    )

    private val billPatterns = listOf(
        Regex("pay (electricity|light|water|gas|internet|phone|mobile) bill", RegexOption.IGNORE_CASE),
        Regex("bill (pay|payment)", RegexOption.IGNORE_CASE),
        Regex("(electricity|light|water|gas) bill", RegexOption.IGNORE_CASE)
    )

    private val historyPatterns = listOf(
        Regex("(show|last|recent) (\\d+)? ?transactions?", RegexOption.IGNORE_CASE),
        Regex("transaction (history|list)", RegexOption.IGNORE_CASE),
        Regex("history", RegexOption.IGNORE_CASE)
    )

    private val confirmPatterns = listOf(
        Regex("^(yes|haan|confirm|ok|okay|proceed|ha)$", RegexOption.IGNORE_CASE)
    )

    private val cancelPatterns = listOf(
        Regex("^(no|nahi|cancel|back|stop|nope)$", RegexOption.IGNORE_CASE)
    )

    private val homePatterns = listOf(
        Regex("(go to |open )?home", RegexOption.IGNORE_CASE),
        Regex("(go to )?dashboard", RegexOption.IGNORE_CASE)
    )

    private val accessibilityPatterns = listOf(
        Regex("(open |go to )?accessibility (settings?)?", RegexOption.IGNORE_CASE),
        Regex("settings", RegexOption.IGNORE_CASE)
    )

    fun parse(input: String): VoiceCommand {
        val trimmed = input.trim()

        // Check confirm/cancel first (short commands)
        if (confirmPatterns.any { it.matches(trimmed) }) {
            return VoiceCommand(raw = trimmed, intent = VoiceIntent.CONFIRM)
        }
        if (cancelPatterns.any { it.matches(trimmed) }) {
            return VoiceCommand(raw = trimmed, intent = VoiceIntent.CANCEL)
        }

        // Balance
        if (balancePatterns.any { it.containsMatchIn(trimmed) }) {
            return VoiceCommand(raw = trimmed, intent = VoiceIntent.BALANCE_QUERY)
        }

        // Transfer — extract amount and recipient
        val transferMatch = transferPatterns.firstOrNull { it.containsMatchIn(trimmed) }
        if (transferMatch != null) {
            val amountMatch = Regex("(\\d+(?:,\\d+)*(?:\\.\\d+)?)").find(trimmed)
            val amount = amountMatch?.value?.replace(",", "")?.toDoubleOrNull()

            // Extract recipient: text after "to" or "ko"
            val recipientMatch = Regex("(?:to|ko)\\s+([a-zA-Z]+(?:\\s+[a-zA-Z]+)?)", RegexOption.IGNORE_CASE)
                .find(trimmed)
            val recipient = recipientMatch?.groupValues?.get(1)?.trim()

            return VoiceCommand(
                raw = trimmed,
                intent = VoiceIntent.TRANSFER,
                amount = amount,
                recipientName = recipient
            )
        }

        // Bill payment
        if (billPatterns.any { it.containsMatchIn(trimmed) }) {
            return VoiceCommand(raw = trimmed, intent = VoiceIntent.BILL_PAY)
        }

        // Transaction history — extract count if mentioned
        if (historyPatterns.any { it.containsMatchIn(trimmed) }) {
            val countMatch = Regex("(\\d+)").find(trimmed)
            val count = countMatch?.value?.toIntOrNull() ?: 5
            return VoiceCommand(raw = trimmed, intent = VoiceIntent.TXN_HISTORY, count = count)
        }

        // Navigation
        if (homePatterns.any { it.containsMatchIn(trimmed) }) {
            return VoiceCommand(raw = trimmed, intent = VoiceIntent.NAVIGATE_HOME)
        }
        if (accessibilityPatterns.any { it.containsMatchIn(trimmed) }) {
            return VoiceCommand(raw = trimmed, intent = VoiceIntent.NAVIGATE_ACCESSIBILITY)
        }

        return VoiceCommand(raw = trimmed, intent = VoiceIntent.UNKNOWN)
    }

    fun getConfirmationText(command: VoiceCommand): String {
        return when (command.intent) {
            VoiceIntent.BALANCE_QUERY -> "Checking your account balance."
            VoiceIntent.TRANSFER -> {
                val amt = command.amount?.let { "₹${it.toInt()}" } ?: "some amount"
                val recipient = command.recipientName ?: "the recipient"
                "You want to send $amt to $recipient. Say yes to confirm or no to cancel."
            }
            VoiceIntent.BILL_PAY -> "Opening bill payment. Say yes to continue."
            VoiceIntent.TXN_HISTORY -> "Showing your last ${command.count ?: 5} transactions."
            VoiceIntent.NAVIGATE_HOME -> "Going to home screen."
            VoiceIntent.NAVIGATE_ACCESSIBILITY -> "Opening accessibility settings."
            VoiceIntent.CONFIRM -> "Confirmed."
            VoiceIntent.CANCEL -> "Cancelled."
            VoiceIntent.UNKNOWN -> "Sorry, I didn't understand that. Please try again."
            else -> "Processing your request."
        }
    }
}
