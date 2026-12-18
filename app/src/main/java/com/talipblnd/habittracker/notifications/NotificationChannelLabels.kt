package com.talipblnd.habittracker.notifications

object NotificationChannelLabels {
    fun needsRefresh(
        existingName: CharSequence?,
        existingDescription: String?,
        desiredName: String,
        desiredDescription: String
    ): Boolean =
        existingName?.toString() != desiredName || existingDescription != desiredDescription
}
