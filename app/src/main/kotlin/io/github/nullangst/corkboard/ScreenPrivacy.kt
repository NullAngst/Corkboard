/*
 * Corkboard, a minimal home screen launcher for Android.
 * Copyright (C) 2026 Corkboard contributors
 * Licensed under the GNU General Public License v3.0 or later. See LICENSE.
 */
package io.github.nullangst.corkboard

import android.app.Activity
import android.content.Context
import android.os.Build
import android.view.View
import android.view.contentcapture.ContentCaptureManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText

/*
 * What other apps and services on the phone get to see of Corkboard's screens. A home screen and its
 * app search say a lot about a person, so Corkboard opts out wherever Android lets it. None of this
 * needs a permission, and none of it changes what is on screen.
 */

/** Tells Android's content capture, which feeds on-device suggestions, to skip this screen. */
fun keepScreenPrivate(act: Activity) {
    try {
        act.getSystemService(ContentCaptureManager::class.java)?.isContentCaptureEnabled = false
    } catch (_: Exception) {
    }
}

/**
 * Keeps private space apps to the person holding the phone: accessibility services that aren't
 * accessibility tools can't read [v], while TalkBack and other real ones still can.
 */
fun hideFromServices(v: View, hide: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
    v.setAccessibilityDataSensitive(if (hide) View.ACCESSIBILITY_DATA_SENSITIVE_YES else View.ACCESSIBILITY_DATA_SENSITIVE_AUTO)
}

/** Blanks the screen in screen recordings and screen sharing while [v] is showing. */
fun hideFromScreenSharing(v: View, hide: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
    v.setContentSensitivity(if (hide) View.CONTENT_SENSITIVITY_SENSITIVE else View.CONTENT_SENSITIVITY_AUTO)
}

/** Every text box in Corkboard. What's typed stays between you and the keyboard. */
class PrivateEditText(ctx: Context) : EditText(ctx) {
    init {
        // Through the setter below, which adds the flags.
        imeOptions = EditorInfo.IME_ACTION_DONE
    }

    /**
     * Asks the keyboard not to learn from this box, the same request a browser's private tab makes.
     * It also keeps the keyboard from covering the whole screen in landscape, search results included.
     */
    override fun setImeOptions(imeOptions: Int) =
        super.setImeOptions(imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING or EditorInfo.IME_FLAG_NO_EXTRACT_UI)

    /** Android 14 and newer ask the autofill service about almost any text box, and hand it the whole screen. */
    override fun getAutofillType(): Int = AUTOFILL_TYPE_NONE

    /** No spell checker, which is another app reading along. App names aren't in its dictionary anyway. */
    override fun isSuggestionsEnabled() = false
}
