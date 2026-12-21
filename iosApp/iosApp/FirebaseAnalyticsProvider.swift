import Foundation
import FirebaseAnalytics
import FirebaseCrashlytics
import Shared

/// Firebase Analytics + Crashlytics provider registered into the shared
/// provider-agnostic `Analytics` dispatcher.
///
/// To add or switch to AdTrace / Metrix later, create a sibling Swift file
/// calling `AnalyticsBridge.shared.registerProvider(id: ...)` without touching
/// any shared Kotlin/Compose feature code.
enum FirebaseAnalyticsProvider {
    static func register() {
        AnalyticsBridge.shared.registerProvider(
            id: "firebase",
            onScreen: { screenName, screenClass in
                Analytics.logEvent(
                    AnalyticsEventScreenView,
                    parameters: [
                        AnalyticsParameterScreenName: screenName,
                        AnalyticsParameterScreenClass: screenClass,
                    ]
                )
                Crashlytics.crashlytics().setCustomValue(screenName, forKey: "last_screen")
            },
            onEvent: { name, params in
                var converted: [String: Any] = [:]
                for (key, value) in params {
                    converted[key] = value
                }
                Analytics.logEvent(name, parameters: converted.isEmpty ? nil : converted)
                Crashlytics.crashlytics().log("event:\(name)")
            },
            onUserId: { userId in
                Analytics.setUserID(userId)
                Crashlytics.crashlytics().setUserID(userId ?? "")
            },
            onUserProperty: { name, value in
                Analytics.setUserProperty(value, forName: name)
                Crashlytics.crashlytics().setCustomValue(value ?? "", forKey: "prop_\(name)")
            },
            onError: { message, context in
                let crashlytics = Crashlytics.crashlytics()
                for (key, value) in context {
                    crashlytics.setCustomValue(value, forKey: key)
                }
                let error = NSError(
                    domain: "com.lurnian.app",
                    code: 0,
                    userInfo: [NSLocalizedDescriptionKey: message]
                )
                crashlytics.record(error: error)
            },
            onReset: {
                Analytics.setUserID(nil)
                Analytics.resetAnalyticsData()
                Crashlytics.crashlytics().setUserID("")
            }
        )
    }
}
