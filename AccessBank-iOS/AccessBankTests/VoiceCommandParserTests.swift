import XCTest
@testable import AccessBank

final class VoiceCommandParserTests: XCTestCase {

    var parser: VoiceCommandParser!

    override func setUp() {
        super.setUp()
        parser = VoiceCommandParser()
    }

    // MARK: - Balance

    func testBalanceEnglish() {
        let result = parser.parse("check my balance")
        XCTAssertEqual(result.intent, .balanceQuery)
    }

    func testBalanceHindi() {
        let result = parser.parse("mera balance")
        XCTAssertEqual(result.intent, .balanceQuery)
    }

    func testShowBalance() {
        let result = parser.parse("show balance")
        XCTAssertEqual(result.intent, .balanceQuery)
    }

    // MARK: - Transfer

    func testPayAmountToRecipient() {
        let result = parser.parse("pay 500 to Sneha")
        XCTAssertEqual(result.intent, .transfer)
        XCTAssertEqual(result.amount, 500.0)
        XCTAssertEqual(result.recipientName, "Sneha")
    }

    func testSendMoney() {
        let result = parser.parse("send 1000 to Rahul")
        XCTAssertEqual(result.intent, .transfer)
        XCTAssertEqual(result.amount, 1000.0)
    }

    func testTransferWithRupees() {
        let result = parser.parse("transfer 2500 rupees to Mom")
        XCTAssertEqual(result.intent, .transfer)
        XCTAssertEqual(result.amount, 2500.0)
    }

    // MARK: - Bill

    func testElectricityBill() {
        let result = parser.parse("pay electricity bill")
        XCTAssertEqual(result.intent, .billPay)
    }

    func testGenericBill() {
        let result = parser.parse("bill payment")
        XCTAssertEqual(result.intent, .billPay)
    }

    // MARK: - History

    func testLast5Transactions() {
        let result = parser.parse("show last 5 transactions")
        XCTAssertEqual(result.intent, .txnHistory)
        XCTAssertEqual(result.count, 5)
    }

    func testTransactionHistoryDefaultCount() {
        let result = parser.parse("transaction history")
        XCTAssertEqual(result.intent, .txnHistory)
        XCTAssertEqual(result.count, 5)
    }

    // MARK: - Confirm / Cancel

    func testConfirmYes() {
        XCTAssertEqual(parser.parse("yes").intent, .confirm)
        XCTAssertEqual(parser.parse("haan").intent, .confirm)
        XCTAssertEqual(parser.parse("confirm").intent, .confirm)
    }

    func testCancelNo() {
        XCTAssertEqual(parser.parse("no").intent, .cancel)
        XCTAssertEqual(parser.parse("nahi").intent, .cancel)
        XCTAssertEqual(parser.parse("cancel").intent, .cancel)
    }

    // MARK: - Unknown

    func testUnknownCommand() {
        let result = parser.parse("abcdef gibberish xyz")
        XCTAssertEqual(result.intent, .unknown)
    }

    // MARK: - Navigation

    func testGoHome() {
        XCTAssertEqual(parser.parse("go to home").intent, .navigateHome)
        XCTAssertEqual(parser.parse("home").intent, .navigateHome)
    }

    func testOpenAccessibility() {
        XCTAssertEqual(parser.parse("open accessibility settings").intent, .navigateAccessibility)
    }

    // MARK: - Confirmation text

    func testConfirmationTextBalance() {
        let cmd = VoiceCommand(raw: "check balance", intent: .balanceQuery)
        let text = parser.confirmationText(for: cmd)
        XCTAssertTrue(text.lowercased().contains("balance"))
    }

    func testConfirmationTextTransfer() {
        let cmd = VoiceCommand(raw: "pay 500 to Sneha", intent: .transfer, amount: 500, recipientName: "Sneha")
        let text = parser.confirmationText(for: cmd)
        XCTAssertTrue(text.contains("500"))
        XCTAssertTrue(text.contains("Sneha"))
        XCTAssertTrue(text.lowercased().contains("yes"))
    }
}
