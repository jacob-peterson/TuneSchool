import Shared
import UIKit

/// Fills a TV with the bells while AirPlay screen mirroring, or a cable, connects one.
///
/// Without this scene iOS would mirror the phone's own screen, controls and all.
final class TvSceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?

    func scene(
        _ scene: UIScene,
        willConnectTo session: UISceneSession,
        options connectionOptions: UIScene.ConnectionOptions
    ) {
        guard let windowScene = scene as? UIWindowScene else { return }
        let window = UIWindow(windowScene: windowScene)
        window.rootViewController = ViewControllersKt.TvViewController()
        window.isHidden = false
        self.window = window
    }

    func sceneDidDisconnect(_ scene: UIScene) {
        window = nil
        ViewControllersKt.tvDisconnected()
    }
}
