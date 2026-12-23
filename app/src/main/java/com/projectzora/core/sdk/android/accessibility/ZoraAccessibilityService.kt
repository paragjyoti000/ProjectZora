package com.projectzora.core.sdk.android.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * User-enabled service (Settings > Accessibility) that lets Zora scroll, press system buttons
 * and tap on-screen text. It only acts when a skill asks it to, and reads no screen content otherwise.
 */
class ZoraAccessibilityService : AccessibilityService() {

    companion object {

        /** Non-null only while the user has enabled the service and Android has connected it. */
        @Volatile
        var instance: ZoraAccessibilityService? = null
            private set

    }

    override fun onServiceConnected() {

        super.onServiceConnected()

        instance = this

    }

    // Zora acts only when a skill asks it to, so incoming events are ignored.
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {

        instance = null

        return super.onUnbind(intent)

    }

    override fun onDestroy() {

        instance = null

        super.onDestroy()

    }

    /** Swipes across the middle of the screen. [down] reveals the content below. */
    fun swipe(down: Boolean): Boolean {

        val metrics = resources.displayMetrics

        val x = metrics.widthPixels / 2f

        val top = metrics.heightPixels * 0.3f

        val bottom = metrics.heightPixels * 0.7f

        val path = Path().apply {

            if (down) {
                moveTo(x, bottom)
                lineTo(x, top)
            } else {
                moveTo(x, top)
                lineTo(x, bottom)
            }

        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 300))
            .build()

        return dispatchGesture(gesture, null, null)

    }

    /** Clicks the first visible element whose text contains [text], or its nearest clickable parent. */
    fun clickText(text: String): Boolean {

        val root = rootInActiveWindow ?: return false

        val target = root.findAccessibilityNodeInfosByText(text)
            .firstNotNullOfOrNull { clickableAncestor(it) }
            ?: return false

        return target.performAction(AccessibilityNodeInfo.ACTION_CLICK)

    }

    private fun clickableAncestor(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {

        var current: AccessibilityNodeInfo? = node

        while (current != null) {

            if (current.isClickable) return current

            current = current.parent

        }

        return null

    }

}
