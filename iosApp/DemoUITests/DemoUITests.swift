import XCTest

/// Walks through the real app for App Review, while `record.sh` records the simulator's screen.
final class DemoUITests: XCTestCase {
    private let dir = "/tmp/demo"
    private let app = XCUIApplication(bundleIdentifier: "dev.russellcullen.moxcounter.ios")
    private let springboard = XCUIApplication(bundleIdentifier: "com.apple.springboard")
    private var misses = 0

    func testWalkthrough() throws {
        continueAfterFailure = true
        app.terminate()
        XCUIDevice.shared.press(.home)
        pause(3)

        // Hand over to the recorder, and wait until it is running.
        write("ready", "")
        let deadline = Date().addingTimeInterval(60)
        while !FileManager.default.fileExists(atPath: "\(dir)/go"), Date() < deadline { pause(0.2) }
        pause(2)

        // Launch from the Home Screen.
        let icon = springboard.icons["Mox Counter"].firstMatch
        for _ in 0..<3 where !(icon.exists && icon.isHittable) {
            springboard.swipeLeft()
            pause(1)
        }
        if icon.exists && icon.isHittable { icon.tap() } else { miss("app icon", in: springboard); app.activate() }
        XCTAssertTrue(app.wait(for: .runningForeground, timeout: 30))
        pause(4)
        dump("tree-board")

        // Life totals. The bottom seat faces the viewer.
        tap("lose life", times: 3)
        tap("gain life", times: 1)
        tap("lose life", at: .first, times: 2)
        if let point = point("lose life", at: .last) { point.press(forDuration: 1.8) }
        pause(2)

        // Commander damage.
        tap("commander damage")
        pause(1)
        tap("add damage", at: .first, times: 3)
        pause(1)
        tap("Done")
        pause(2)

        // Dice.
        tap("show settings")
        pause(1)
        tap("roll dice")
        pause(1.5)
        tap("roll d20")
        pause(2.5)
        app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.12)).tap()
        pause(1.5)

        // Colors.
        tap("change color")
        pause(1.5)
        tap("pink")
        pause(2)

        // New game, with the privacy policy.
        tap("new game")
        pause(2)
        dump("tree-sheet")
        tap("Privacy policy")
        let safari = XCUIApplication(bundleIdentifier: "com.apple.mobilesafari")
        if safari.wait(for: .runningForeground, timeout: 15) {
            pause(6)
            safari.swipeUp()
            pause(2)
        } else {
            miss("Safari", in: springboard)
        }
        let back = springboard.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS 'Mox Counter' AND identifier CONTAINS 'breadcrumb'")).firstMatch
        if back.exists && back.isHittable { back.tap() } else { app.activate() }
        _ = app.wait(for: .runningForeground, timeout: 10)
        pause(2)
        tap("2")
        pause(1)
        tap("20")
        pause(1)
        tap("Start new game")
        pause(8)

        write("done", "\(misses) misses")
        XCTAssertEqual(misses, 0)
    }

    private enum Pick { case first, last }

    /// The center of an element with this exact label, either the highest or the lowest on screen.
    private func point(_ label: String, at pick: Pick = .last) -> XCUICoordinate? {
        let query = app.descendants(matching: .any).matching(NSPredicate(format: "label ==[c] %@", label))
        guard query.firstMatch.waitForExistence(timeout: 6) else {
            miss(label, in: app)
            return nil
        }
        let frames = query.allElementsBoundByIndex.map(\.frame).filter { !$0.isEmpty }.sorted { $0.midY < $1.midY }
        guard let frame = pick == .first ? frames.first : frames.last else {
            miss(label, in: app)
            return nil
        }
        log("\(label): \(frames)")
        return app.coordinate(withNormalizedOffset: .zero)
            .withOffset(CGVector(dx: frame.midX - app.frame.minX, dy: frame.midY - app.frame.minY))
    }

    private func tap(_ label: String, at pick: Pick = .last, times: Int = 1) {
        guard let point = point(label, at: pick) else { return }
        for _ in 0..<times {
            point.tap()
            pause(0.4)
        }
    }

    private func miss(_ label: String, in root: XCUIApplication) {
        misses += 1
        log("MISSING \(label)")
        write("miss-\(misses).txt", "\(label)\n\(root.debugDescription)")
        try? XCUIScreen.main.screenshot().pngRepresentation.write(to: URL(fileURLWithPath: "\(dir)/miss-\(misses).png"))
    }

    private func dump(_ name: String) { write("\(name).txt", app.debugDescription) }

    private func log(_ text: String) { print("DEMO \(text)") }

    private func write(_ name: String, _ text: String) {
        try? text.write(toFile: "\(dir)/\(name)", atomically: true, encoding: .utf8)
    }

    private func pause(_ seconds: TimeInterval) { Thread.sleep(forTimeInterval: seconds) }
}
