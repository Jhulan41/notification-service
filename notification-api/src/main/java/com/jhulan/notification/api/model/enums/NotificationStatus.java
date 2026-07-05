package com.jhulan.notification.api.model.enums;

/**
 * NotificationStatus — Tracks the lifecycle of a notification.
 *
 * State machine:
 *
 *   [API receives request]
 *          │
 *          ▼
 *       PENDING  ──── saved to DB, published to Kafka
 *          │
 *          ▼
 *     PROCESSING ──── consumer picked it up, attempting delivery
 *          │
 *      ┌───┴───┐
 *      ▼       ▼
 *  DELIVERED  FAILED ──── retry_count < 3 → back to PROCESSING
 *                          retry_count = 3 → stays FAILED, goes to DLQ
 *
 * WHY track status in the DB and not just rely on Kafka?
 * - Kafka only knows if a message was delivered to a consumer
 * - It doesn't know if your SMTP server accepted the email
 * - The DB is the source of truth for business-level delivery status
 * - This lets you answer: "Was this OTP actually sent to the user?"
 */
public enum NotificationStatus {

    PENDING,      // Created via API, waiting to be picked up by consumer
    PROCESSING,   // Consumer is currently handling it
    DELIVERED,    // Successfully processed (simulated delivery)
    FAILED        // Failed after max retry attempts → also in DLQ
}
