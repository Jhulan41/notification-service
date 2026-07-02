# Multi-stage Dockerfile for notification-consumer

# STAGE 1: Build
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app

COPY pom.xml .
COPY notification-api/pom.xml notification-api/
COPY notification-consumer/pom.xml notification-consumer/

RUN apk add --no-cache maven
RUN mvn dependency:go-offline -pl notification-consumer -am -q

COPY notification-consumer/src notification-consumer/src
RUN mvn clean package -pl notification-consumer -am -DskipTests -q

# STAGE 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=builder /app/notification-consumer/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
