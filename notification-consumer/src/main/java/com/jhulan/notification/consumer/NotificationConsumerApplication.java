package com.jhulan.notification.consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * NotificationConsumerApplication — Entry point for the Consumer service.
 *
 * This service runs on port 8081 (see application.yml).
 * It does NOT expose any REST APIs for business logic —
 * it purely listens to Kafka and processes messages.
 *
 * WHY a separate service?
 * - Independent scaling: you can run 5 consumers and 1 API without changing code
 * - Failure isolation: if the consumer crashes, the API still accepts requests
 *   and Kafka holds the messages until the consumer recovers
 * - Single Responsibility Principle at the service level
 */
@SpringBootApplication
public class NotificationConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationConsumerApplication.class, args);
    }
}
