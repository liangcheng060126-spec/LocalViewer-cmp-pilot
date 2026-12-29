import UIKit
import LVShared

final class SceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?
    private var services: HostServices?

    func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options connectionOptions: UIScene.ConnectionOptions) {
        guard let windowScene = scene as? UIWindowScene else { return }
        let host = HostServices()
        let appWindow = UIWindow(windowScene: windowScene)
        host.window = appWindow
        appWindow.rootViewController = MainViewControllerKt.makeRoot(host: host)
        services = host
        window = appWindow
        appWindow.makeKeyAndVisible()
    }

    func sceneWillResignActive(_ scene: UIScene) {
        services?.setActive(false)
        MainViewControllerKt.setForeground(active: false)
    }

    func sceneDidBecomeActive(_ scene: UIScene) {
        services?.setActive(true)
        MainViewControllerKt.setForeground(active: true)
    }

    func sceneDidDisconnect(_ scene: UIScene) {
        MainViewControllerKt.setForeground(active: false)
        services?.window = nil
        services = nil
    }
}
