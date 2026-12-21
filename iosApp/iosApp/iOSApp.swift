import SwiftUI
import FirebaseCore
import FirebaseAnalytics
import Shared

@main
struct iOSApp: App {
    init() {
        FirebaseApp.configure()
        ScreenTracker.shared.register { screenName, screenClass in
            Analytics.logEvent(
                AnalyticsEventScreenView,
                parameters: [
                    AnalyticsParameterScreenName: screenName,
                    AnalyticsParameterScreenClass: screenClass,
                ]
            )
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}