package com.accessbank.service

import com.accessbank.model.VoiceIntent
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class VoiceCommandParserTest {

    private lateinit var parser: VoiceCommandParser

    @Before
    fun setup() {
        parser = VoiceCommandParser()
    }

    // --- Balance ---

    @Test
    fun `check balance English`() {
        val result = parser.parse("check my balance")
        assertEquals(VoiceIntent.BALANCE_QUERY, result.intent)
    }

    @Test
    fun `balance hindi`() {
        val result = parser.parse("kitna paisa hai")
        assertEquals(VoiceIntent.BALANCE_QUERY, result.intent)
    }

    @Test
    fun `show balance`() {
        val result = parser.parse("show balance")
        assertEquals(VoiceIntent.BALANCE_QUERY, result.intent)
    }

    // --- Transfer ---

    @Test
    fun `pay amount to recipient`() {
        val result = parser.parse("pay 500 to Sneha")
        assertEquals(VoiceIntent.TRANSFER, result.intent)
        assertEquals(500.0, result.amount)
        assertEquals("Sneha", result.recipientName)
    }

    @Test
    fun `send money`() {
        val result = parser.parse("send 1000 to Rahul")
        assertEquals(VoiceIntent.TRANSFER, result.intent)
        assertEquals(1000.0, result.amount)
    }

    @Test
    fun `transfer with rupees keyword`() {
        val result = parser.parse("transfer 2500 rupees to Mom")
        assertEquals(VoiceIntent.TRANSFER, result.intent)
        assertEquals(2500.0, result.amount)
    }

    // --- Bill payment ---

    @Test
    fun `electricity bill`() {
        val result = parser.parse("pay electricity bill")
        assertEquals(VoiceIntent.BILL_PAY, result.intent)
    }

    @Test
    fun `generic bill payment`() {
        val result = parser.parse("bill payment")
        assertEquals(VoiceIntent.BILL_PAY, result.intent)
    }

    // --- History ---

    @Test
    fun `last 5 transactions`() {
        val result = parser.parse("show last 5 transactions")
        assertEquals(VoiceIntent.TXN_HISTORY, result.intent)
        assertEquals(5, result.count)
    }

    @Test
    fun `transaction history no count`() {
        val result = parser.parse("transaction history")
        assertEquals(VoiceIntent.TXN_HISTORY, result.intent)
        assertEquals(5, result.count) // default
    }

    // --- Confirm / Cancel ---

    @Test
    fun `confirm yes`() {
        assertEquals(VoiceIntent.CONFIRM, parser.parse("yes").intent)
        assertEquals(VoiceIntent.CONFIRM, parser.parse("haan").intent)
        assertEquals(VoiceIntent.CONFIRM, parser.parse("confirm").intent)
    }

    @Test
    fun `cancel no`() {
        assertEquals(VoiceIntent.CANCEL, parser.parse("no").intent)
        assertEquals(VoiceIntent.CANCEL, parser.parse("nahi").intent)
        assertEquals(VoiceIntent.CANCEL, parser.parse("cancel").intent)
    }

    // --- Unknown ---

    @Test
    fun `unknown command`() {
        val result = parser.parse("abcdef gibberish xyz")
        assertEquals(VoiceIntent.UNKNOWN, result.intent)
    }

    // --- Navigation ---

    @Test
    fun `go home`() {
        assertEquals(VoiceIntent.NAVIGATE_HOME, parser.parse("go to home").intent)
        assertEquals(VoiceIntent.NAVIGATE_HOME, parser.parse("home").intent)
    }

    @Test
    fun `open accessibility`() {
        assertEquals(VoiceIntent.NAVIGATE_ACCESSIBILITY, parser.parse("open accessibility settings").intent)
    }
}
