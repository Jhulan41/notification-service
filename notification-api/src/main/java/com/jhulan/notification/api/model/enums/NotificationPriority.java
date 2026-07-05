package com.jhulan.notification.api.model.enums;

/**
 * NotificationPriority — How urgently should this be processed?
 *
 * This directly maps to which Kafka topic the message goes to:
 *   HIGH   → notifications.high   (separate topic, processed first)
 *   MEDIUM → notifications.medium
 *   LOW    → notifications.low    (can be batched/delayed)
 *
 * WHY separate topics per priority instead of one topic?
 * - Kafka processes messages in order WITHIN a partition
 * - If HIGH and LOW share a topic, a burst of LOW messages
 *   could delay your OTP (HIGH) notifications
 * - Separate topics = separate consumer groups = independent throughput
 * - This is a real pattern used at companies like LinkedIn, Uber
 */
public enum NotificationPriority {
    HIGH,
    MEDIUM,
    LOW
}
