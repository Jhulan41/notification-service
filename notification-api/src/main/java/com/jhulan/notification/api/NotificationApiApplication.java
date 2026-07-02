package com.jhulan.notification.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * NotificationApiApplication — Entry point for the API service.
 *
 * @SpringBootApplication is a convenience annotation that combines:
 *   - @Configuration        → marks this class as a source of Spring beans
 *   - @EnableAutoConfiguration → tells Spring Boot to auto-configure based on classpath
 *   - @ComponentScan        → scans this package and sub-packages for @Component, @Service, etc.
 *
 * This service runs on port 8080 (see application.yml).
 * It handles REST API calls and publishes events to Kafka.
 */
@SpringBootApplication
public class NotificationApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationApiApplication.class, args);
    }
}
