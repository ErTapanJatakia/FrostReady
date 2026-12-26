package com.frostready.app.ui.accessibility

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.TextView
import com.frostready.app.core.AppPreferencesStore
import com.frostready.app.core.ReducedMotionMode

/**
 * Centralized Android accessibility helpers supporting TalkBack, keyboard/D-Pad,
 * Switch Access, pane titles, state descriptions, disabled state semantics, form labels,
 * live announcements, and reduced-motion detection (API 23-35+).
 */
object A11yHelper {

    /** True when system ANIMATOR_DURATION_SCALE == 0f. */
    fun systemPrefersReducedMotion(context: Context): Boolean = try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    } catch (_: Throwable) {
        false
    }

    /**
     * Resolves reduced motion using the app override ([ReducedMotionMode]) first, falling back
     * to OS "Remove animations" (`ANIMATOR_DURATION_SCALE == 0f`) when [ReducedMotionMode.FOLLOW_SYSTEM].
     */
    fun prefersReducedMotion(
        context: Context,
        mode: ReducedMotionMode = AppPreferencesStore(context).getReducedMotionMode()
    ): Boolean = when (mode) {
        ReducedMotionMode.ALWAYS_REDUCE -> true
        ReducedMotionMode.STANDARD -> false
        ReducedMotionMode.FOLLOW_SYSTEM -> systemPrefersReducedMotion(context)
    }

    /** Sets an accessibility pane title on screen changes for TalkBack navigation context (API 28+). */
    fun setPaneTitle(view: View, title: CharSequence) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && title.isNotBlank()) {
            view.accessibilityPaneTitle = title
        }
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

    /**
     * Sets button role semantics, selected/enabled state description, and Enter/Space keyboard
     * activation support on custom clickable layouts for keyboard and Switch Access users.
     */
    fun applyButtonSemantics(
        view: View,
        roleStateDescription: String? = null,
        selected: Boolean? = null,
        enabled: Boolean = view.isEnabled
    ) {
        view.isClickable = enabled
        view.isFocusable = enabled
        view.isEnabled = enabled
        view.accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.className = Button::class.java.name
                info.isEnabled = host.isEnabled
                if (selected != null) {
                    info.isSelected = selected
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !roleStateDescription.isNullOrBlank()) {
                    info.stateDescription = roleStateDescription
                }
            }
        }
        if (enabled && view !is android.widget.Button) {
            view.setOnKeyListener { v, keyCode, event ->
                if (event.action == KeyEvent.ACTION_UP &&
                    (keyCode == KeyEvent.KEYCODE_ENTER ||
                        keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
                        keyCode == KeyEvent.KEYCODE_SPACE ||
                        keyCode == KeyEvent.KEYCODE_DPAD_CENTER)
                ) {
                    v.performClick()
                    true
                } else {
                    false
                }
            }
        }
    }

    /** Marks a disabled button/control with an explicit stateDescription (API 30+) and disabled flag. */
    fun applyDisabledSemantics(view: View, disabledDescription: String) {
        view.isEnabled = false
        view.accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.isEnabled = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && disabledDescription.isNotBlank()) {
                    info.stateDescription = disabledDescription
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
