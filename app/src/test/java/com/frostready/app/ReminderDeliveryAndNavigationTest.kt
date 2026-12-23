package com.frostready.app

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderLifecycleBroadcastPolicyTest {
    @Test fun handlesOnlyTheFourSupportedSystemLifecycleBroadcasts() {
        listOf(
            "android.intent.action.BOOT_COMPLETED",
            "android.intent.action.TIME_SET",
            "android.intent.action.TIMEZONE_CHANGED",
            "android.intent.action.MY_PACKAGE_REPLACED"
        ).forEach { assertEquals(true, ReminderRescheduleActions.shouldHandle(it)) }

        listOf(null, "", "android.intent.action.SCREEN_ON", "com.example.UNRELATED").forEach {
            assertEquals(false, ReminderRescheduleActions.shouldHandle(it))
        }
    }
}
