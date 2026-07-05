package com.jhulan.notification.api.model.enums;

/**
 * NotificationType — What channel is this notification sent through?
 *
 * Stored as a STRING in the database (not a number).
 * WHY STRING and not ordinal (0,1,2)?
 *   - If you reorder enum values later, ordinals change → data corruption
 *   - String values are readable in the DB ("EMAIL" vs "0")
 *   - Always use @Enumerated(EnumType.STRING) in your JPA entity
 */
public enum NotificationType {

    EMAIL,    // Recipient = email address, needs subject + body
    SMS,      // Recipient = phone number, needs short message
    IN_APP    // Recipient = userId, shown inside the application
}
