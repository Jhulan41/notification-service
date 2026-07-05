package com.jhulan.notification.api.model.entity;

import com.jhulan.notification.api.model.enums.NotificationPriority;
import com.jhulan.notification.api.model.enums.NotificationStatus;
import com.jhulan.notification.api.model.enums.NotificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Notification — JPA Entity mapped to the `notifications` table.
 *
 * KEY JPA ANNOTATIONS EXPLAINED (know these for interviews):
 *
 * @Entity        → Marks this class as a JPA entity (maps to a DB table)
 * @Table         → Specifies the exact table name
 * @Id            → Primary key field
 * @GeneratedValue → DB auto-increments the ID (you never set it manually)
 * @Column        → Customise column name, nullability, length
 * @Enumerated    → How to store enum: STRING = store "EMAIL", ORDINAL = store 0
 * @CreationTimestamp → Hibernate sets this automatically on INSERT
 * @UpdateTimestamp   → Hibernate updates this automatically on every UPDATE
 *
 * LOMBOK ANNOTATIONS:
 * @Data           → generates getters, setters, equals, hashCode, toString
 * @Builder        → enables builder pattern: Notification.builder().type(EMAIL).build()
 * @NoArgsConstructor → JPA requires a no-arg constructor
 * @AllArgsConstructor → needed by @Builder
 */
@Entity
@Table(
    name = "notifications",
    indexes = {
        // Database indexes speed up frequent queries
        // Without index: DB scans every row (slow for large tables)
        // With index: DB jumps directly to matching rows (fast)
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_type", columnList = "type"),
        @Index(name = "idx_created_at", columnList = "created_at")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Who should receive this notification.
     * For EMAIL → email address
     * For SMS   → phone number
     * For IN_APP → internal userId
     */
    @Column(name = "user_id", nullable = false, length = 100)
    private String userId;

    /**
     * The channel: EMAIL, SMS, or IN_APP
     * EnumType.STRING ensures we store "EMAIL" not "0" in the DB
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationType type;

    /**
     * Priority determines which Kafka topic this goes to
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationPriority priority;

    /**
     * Current delivery status — updated by the consumer
     * Defaults to PENDING when first created
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private NotificationStatus status = NotificationStatus.PENDING;

    /**
     * Subject line — primarily for EMAIL notifications
     */
    @Column(length = 255)
    private String subject;

    /**
     * The actual recipient address/number:
     * - EMAIL:  "user@example.com"
     * - SMS:    "+91-9876543210"
     * - IN_APP: same as userId
     */
    @Column(nullable = false, length = 255)
    private String recipient;

    /**
     * The notification body/content
     * Using TEXT type for longer messages
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    /**
     * How many times the consumer has attempted delivery.
     * 0 = not tried yet
     * 1 = tried once and failed, retrying
     * 3 = max retries reached → goes to DLQ
     */
    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    /**
     * If delivery fails, we store the reason here.
     * Helps with debugging and DLQ analysis.
     * Example: "SMTP connection refused" or "Invalid phone number"
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * Which Kafka topic this notification was sent to.
     * Useful for debugging: "Was this actually published to Kafka?"
     */
    @Column(name = "kafka_topic", length = 100)
    private String kafkaTopic;

    /**
     * Automatically set by Hibernate when the row is first INSERTed.
     * updatable = false → Hibernate never changes this after creation.
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Automatically updated by Hibernate on every UPDATE statement.
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Set by the consumer when delivery succeeds.
     * Null if not yet delivered.
     */
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
}
