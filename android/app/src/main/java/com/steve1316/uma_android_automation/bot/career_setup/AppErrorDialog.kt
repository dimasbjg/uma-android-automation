package com.steve1316.uma_android_automation.bot.career_setup

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

/** The package that owns Android's own windows, such as the "isn't responding" dialog. */
internal const val ANDROID_SYSTEM_PACKAGE = "android"

private const val CLOSE_APP_ID = "android:id/aerr_close"
private const val WAIT_ID = "android:id/aerr_wait"

/** Android's "isn't responding" or "has stopped" dialog. Its buttons are found by id, so it works in any system language. */
internal class AppErrorDialog private constructor(private val root: AccessibilityNodeInfo) {
    internal fun mentionsAny(names: Collection<String>): Boolean = names.any { !root.findAccessibilityNodeInfosByText(it).isNullOrEmpty() }

    internal fun closeApp(): Boolean = click(CLOSE_APP_ID)

    /** The "has stopped" dialog has no Wait button, so this returns false there. */
    internal fun waitForApp(): Boolean = click(WAIT_ID)

    private fun click(id: String): Boolean = root.findAccessibilityNodeInfosByViewId(id).orEmpty().any { it.performAction(AccessibilityNodeInfo.ACTION_CLICK) }

    internal companion object {
        internal fun find(service: AccessibilityService): AppErrorDialog? =
            service.rootInActiveWindow
                ?.takeIf { it.packageName?.toString() == ANDROID_SYSTEM_PACKAGE }
                ?.takeIf { !it.findAccessibilityNodeInfosByViewId(CLOSE_APP_ID).isNullOrEmpty() }
                ?.let { AppErrorDialog(it) }
    }
}
