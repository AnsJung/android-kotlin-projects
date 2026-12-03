import XCTest

final class MemoPersistenceTests: XCTestCase {
    func testCreateEditAndReopen() {
        continueAfterFailure = false
        let app = XCUIApplication()
        let title = String(Int.random(in: 100000...999999))
        let revised = title + "7"
        app.launch()

        func element(_ identifier: String) -> XCUIElement {
            app.descendants(matching: .any).matching(identifier: identifier).firstMatch
        }
        func titleLabel(_ value: String) -> XCUIElement {
            app.descendants(matching: .any)
                .matching(NSPredicate(format: "identifier == %@ AND label == %@", "memoTitleLabel", value))
                .firstMatch
        }

        let add = element("newMemo")
        XCTAssertTrue(add.waitForExistence(timeout: 15))
        add.tap()
        let field = element("memoTitle")
        let save = element("saveMemo")
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        XCTAssertFalse(save.isEnabled)
        field.tap()
        field.typeText(title)
        save.tap()
        XCTAssertTrue(titleLabel(title).waitForExistence(timeout: 10))

        element("editMemo-" + title).tap()
        field.tap()
        field.typeText("7")
        save.tap()
        XCTAssertTrue(titleLabel(revised).waitForExistence(timeout: 10))
        app.terminate()
        app.launch()
        XCTAssertTrue(titleLabel(revised).waitForExistence(timeout: 15))
        XCTAssertFalse(titleLabel(title).exists)
    }
}
