package com.talipblnd.habittracker.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderPermissionPolicyTest {

    @Test
    fun android8_isAlwaysReady() {
        val step = ReminderPermissionPolicy.nextStep(
            sdkInt = 26,
            notificationsGranted = false,
            exactAlarmsGranted = false
        )
        assertEquals(ReminderPermissionStep.Ready, step)
        assertTrue(
            ReminderPermissionPolicy.isReady(
                sdkInt = 26,
                notificationsGranted = false,
                exactAlarmsGranted = false
            )
        )
    }

    @Test
    fun android11_isAlwaysReady() {
        val step = ReminderPermissionPolicy.nextStep(
            sdkInt = 30,
            notificationsGranted = false,
            exactAlarmsGranted = false
        )
        assertEquals(ReminderPermissionStep.Ready, step)
    }

    @Test
    fun android12_requestsExactAlarmWhenMissing() {
        val step = ReminderPermissionPolicy.nextStep(
            sdkInt = 31,
            notificationsGranted = false,
            exactAlarmsGranted = false
        )
        assertEquals(ReminderPermissionStep.RequestExactAlarm, step)
        assertFalse(
            ReminderPermissionPolicy.isReady(
                sdkInt = 31,
                notificationsGranted = false,
                exactAlarmsGranted = false
            )
        )
    }

    @Test
    fun android12_isReadyWhenExactAlarmGranted() {
        val step = ReminderPermissionPolicy.nextStep(
            sdkInt = 31,
            notificationsGranted = false,
            exactAlarmsGranted = true
        )
        assertEquals(ReminderPermissionStep.Ready, step)
    }

    @Test
    fun android13_requestsNotificationsBeforeExactAlarm() {
        val step = ReminderPermissionPolicy.nextStep(
            sdkInt = 33,
            notificationsGranted = false,
            exactAlarmsGranted = false
        )
        assertEquals(ReminderPermissionStep.RequestNotifications, step)
    }

    @Test
    fun android13_requestsNotificationsEvenWhenExactAlarmGranted() {
        val step = ReminderPermissionPolicy.nextStep(
            sdkInt = 33,
            notificationsGranted = false,
            exactAlarmsGranted = true
        )
        assertEquals(ReminderPermissionStep.RequestNotifications, step)
    }

    @Test
    fun android13_requestsExactAlarmAfterNotificationsGranted() {
        val step = ReminderPermissionPolicy.nextStep(
            sdkInt = 33,
            notificationsGranted = true,
            exactAlarmsGranted = false
        )
        assertEquals(ReminderPermissionStep.RequestExactAlarm, step)
    }

    @Test
    fun android13_isReadyWhenBothGranted() {
        val step = ReminderPermissionPolicy.nextStep(
            sdkInt = 33,
            notificationsGranted = true,
            exactAlarmsGranted = true
        )
        assertEquals(ReminderPermissionStep.Ready, step)
        assertTrue(
            ReminderPermissionPolicy.isReady(
                sdkInt = 33,
                notificationsGranted = true,
                exactAlarmsGranted = true
            )
        )
    }

    @Test
    fun android15_followsSameSequenceAsAndroid13() {
        assertEquals(
            ReminderPermissionStep.RequestNotifications,
            ReminderPermissionPolicy.nextStep(
                sdkInt = 35,
                notificationsGranted = false,
                exactAlarmsGranted = false
            )
        )
        assertEquals(
            ReminderPermissionStep.RequestExactAlarm,
            ReminderPermissionPolicy.nextStep(
                sdkInt = 35,
                notificationsGranted = true,
                exactAlarmsGranted = false
            )
        )
        assertEquals(
            ReminderPermissionStep.Ready,
            ReminderPermissionPolicy.nextStep(
                sdkInt = 35,
                notificationsGranted = true,
                exactAlarmsGranted = true
            )
        )
    }
}
