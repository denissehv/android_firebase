package io.expert.android_firebase

import androidx.core.os.bundleOf
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics

object AnalyticsManager {
    private val analytics: FirebaseAnalytics get() = Firebase.analytics

    fun logScreenView(screenName: String) {
        analytics.logEvent(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            bundleOf(FirebaseAnalytics.Param.SCREEN_NAME to screenName)
        )
    }

    fun logLogin(method: String = "email") {
        analytics.logEvent(
            FirebaseAnalytics.Event.LOGIN,
            bundleOf(FirebaseAnalytics.Param.METHOD to method)
        )
    }

    fun logSignUp() {
        analytics.logEvent(
            FirebaseAnalytics.Event.SIGN_UP,
            bundleOf(FirebaseAnalytics.Param.METHOD to "email")
        )
    }

    fun logButtonClick(buttonName: String) {
        analytics.logEvent("button_click", bundleOf("button_name" to buttonName))
    }

    fun logNoteAction(action: String) {
        analytics.logEvent("note_action", bundleOf("action" to action))
    }

    fun logContactAction(action: String) {
        analytics.logEvent("contact_action", bundleOf("action" to action))
    }
}