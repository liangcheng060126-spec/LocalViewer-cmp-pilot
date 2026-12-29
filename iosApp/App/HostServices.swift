import Foundation
import UIKit
import LVShared

final class HostServices: NSObject, AppleHost {
    private let defaults = UserDefaults(suiteName: "moe.tarsin.localviewer.cmppilot.stage0")!
    weak var window: UIWindow?
    private var secure = false
    private var active = true
    private var privacyCover: UIView?

    func read(key: String) -> String? { defaults.string(forKey: key) }
    func write(key: String, value: String) { defaults.set(value, forKey: key) }

    func appearance(dark: Bool, secure: Bool) {
        precondition(Thread.isMainThread)
        UIApplication.shared.statusBarStyle = dark ? .lightContent : .darkContent
        self.secure = secure
        updatePrivacyCover()
    }

    func setActive(_ value: Bool) {
        active = value
        updatePrivacyCover()
    }

    private func updatePrivacyCover() {
        guard let window = window else { return }
        if secure && !active {
            guard privacyCover == nil else { return }
            let cover = UIView(frame: window.bounds)
            cover.backgroundColor = .black
            cover.autoresizingMask = [.flexibleWidth, .flexibleHeight]
            cover.isAccessibilityElement = true
            cover.accessibilityLabel = "后台隐私保护"
            window.addSubview(cover)
            privacyCover = cover
        } else {
            privacyCover?.removeFromSuperview()
            privacyCover = nil
        }
    }
}
