package com.frostready.app.ui.accessibility

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.TextView

/**
 * Centralized Android accessibility helpers supporting TalkBack, keyboard/D-Pad,
 * Switch Access, state descriptions, form labels, live announcements, and
 * reduced-motion detection (API 23-35+).
 */
object A11yHelper {

    /** True when the user enabled "Remove animations" / zero animator scale in system settings. */
    fun prefersReducedMotion(context: Context): Boolean = try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    } catch (_: Throwable) {
        false
    }

    /** Marks a TextView as a semantic heading for TalkBack heading navigation. */
    fun setHeading(view: TextView) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.isAccessibilityHeading = true
        }
    }

    /** Exposes a polite live region so TalkBack announces dynamic updates without stealing focus. */
    fun setPoliteLiveRegion(view: View) {
        view.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }

    /** Exposes an assertive live region for urgent validation or error messages. */
    fun setAssertiveLiveRegion(view: View) {
        view.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE
    }

    /** Associates a visible label TextView with an input or spinner control via labelFor. */
    fun linkLabelToControl(label: TextView, control: View) {
        if (control.id == View.NO_ID) {
            control.id = View.generateViewId()
        }
        label.labelFor = control.id
        if (control.contentDescription.isNullOrBlank()) {
            control.contentDescription = label.text
        }
    }

    /** Sets button role semantics and optional state description on custom clickable layouts. */
    fun applyButtonSemantics(
        view: View,
        roleStateDescription: String? = null,
        selected: Boolean? = null
    ) {
        view.isClickable = true
        view.isFocusable = true
        view.accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.className = Button::class.java.name
                if (selected != null) {
                    info.isSelected = selected
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !roleStateDescription.isNullOrBlank()) {
                    info.stateDescription = roleStateDescription
                }
            }
        }
    }

    /** Announces a brief message via the view's live region / accessibility service if active. */
    fun announcePolite(view: View, message: CharSequence) {
        if (message.isBlank()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            @Suppress("DEPRECATION")
            view.announceForAccessibility(message)
        }
    }
}
