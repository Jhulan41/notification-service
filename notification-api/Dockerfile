# ─────────────────────────────────────────────────────────────────
# Multi-stage Dockerfile for notification-api
# ─────────────────────────────────────────────────────────────────
#
# WHY multi-stage builds?
# Stage 1 (builder): Has Maven + JDK → compiles code → produces JAR
# Stage 2 (runtime): Has only JRE → runs the JAR
# Result: Final image is much smaller because Maven is not included
# ─────────────────────────────────────────────────────────────────

# STAGE 1: Build
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app

# Copy parent pom first — Docker caches layers, so if pom.xml doesn't change,
# the dependency download step is skipped on next build (faster rebuilds)
COPY pom.xml .
COPY notification-api/pom.xml notification-api/
COPY notification-consumer/pom.xml notification-consumer/

# Download dependencies (cached if pom files haven't changed)
RUN apk add --no-cache maven
RUN mvn dependency:go-offline -pl notification-api -am -q

# Copy source and build
COPY notification-api/src notification-api/src
RUN mvn clean package -pl notification-api -am -DskipTests -q

# STAGE 2: Runtime — lean image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create non-root user — security best practice
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copy only the JAR from the builder stage
COPY --from=builder /app/notification-api/target/*.jar app.jar

EXPOSE 8080

# JVM flags:
# -XX:+UseContainerSupport → JVM reads Docker memory limits properly
# -XX:MaxRAMPercentage=75.0 → use up to 75% of container memory as heap
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
