import SwiftUI
import UIKit
import UserNotifications
import FirebaseCore
import FirebaseMessaging
import Shared

final class AppDelegate: NSObject, UIApplicationDelegate, MessagingDelegate, UNUserNotificationCenterDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        FirebaseApp.configure()
        // Plug in or swap to AdTrace / Metrix here with zero shared-code changes:
        FirebaseAnalyticsProvider.register()
        AnalyticsBridge.shared.setInstallMetadata(storeChannel: "app_store", installAbi: "ios_arm64")
        let defaults = UserDefaults.standard
        if !defaults.bool(forKey: "first_install_logged") {
            defaults.set(true, forKey: "first_install_logged")
            AnalyticsBridge.shared.trackFirstInstall(storeChannel: "app_store", installAbi: "ios_arm64")
        }
        PushTokenBridge.shared.registerPlatformHandlers(
            onTopicSubscription: { topic, subscribe in
                if subscribe.boolValue {
                    Messaging.messaging().subscribe(toTopic: topic)
                } else {
                    Messaging.messaging().unsubscribe(fromTopic: topic)
                }
            },
            onRefreshToken: {
                Messaging.messaging().token { token, _ in
                    if let token = token, !token.isEmpty {
                        PushTokenBridge.shared.onNewToken(token: token)
                    }
                }
            }
        )
        UNUserNotificationCenter.current().delegate = self
        Messaging.messaging().delegate = self
        application.registerForRemoteNotifications()
        return true
    }

    func application(
        _ application: UIApplication,
        didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data
    ) {
        Messaging.messaging().apnsToken = deviceToken
    }

    func messaging(_ messaging: Messaging, didReceiveRegistrationToken fcmToken: String?) {
        guard let token = fcmToken, !token.isEmpty else { return }
        PushTokenBridge.shared.onNewToken(token: token)
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .sound, .badge])
    }
}

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var appDelegate

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
