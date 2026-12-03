import MemoShared
import SwiftUI

@main
struct MemoApp: App {
    var body: some Scene {
        WindowGroup {
            MemoRoot().ignoresSafeArea()
        }
    }
}

private struct MemoRoot: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MemoAppKt.memoViewController()
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
