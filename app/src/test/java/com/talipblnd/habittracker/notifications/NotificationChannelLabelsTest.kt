package com.talipblnd.habittracker.notifications

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationChannelLabelsTest {

    @Test
    fun needsRefresh_whenNameOrDescriptionChangesWithLocale() {
        assertTrue(
            NotificationChannelLabels.needsRefresh(
                existingName = "Alışkanlık hatırlatıcıları",
                existingDescription = "Planladığın saatlerde hatırlatmalar",
                desiredName = "Habit reminders",
                desiredDescription = "Reminders at the times you scheduled"
            )
        )
        assertTrue(
            NotificationChannelLabels.needsRefresh(
                existingName = "Habit reminders",
                existingDescription = "Reminders at the times you scheduled",
                desiredName = "Habit reminders",
                desiredDescription = "Updated description"
            )
        )
    }

    @Test
    fun needsRefresh_falseWhenLabelsMatch() {
        assertFalse(
            NotificationChannelLabels.needsRefresh(
                existingName = "Habit reminders",
                existingDescription = "Reminders at the times you scheduled",
                desiredName = "Habit reminders",
                desiredDescription = "Reminders at the times you scheduled"
            )
        )
    }
}
