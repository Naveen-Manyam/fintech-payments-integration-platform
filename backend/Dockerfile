# ============================================================================
# Multi-stage Dockerfile for Unified Payment Middleware
# Production-ready with security hardening and performance optimizations
# ============================================================================

# ---------- Stage 1: Build JAR ----------
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

# Build arguments
ARG SKIP_TESTS=true
ARG MAVEN_OPTS="-XX:+TieredCompilation -XX:TieredStopAtLevel=1"

WORKDIR /app

# Copy Maven files and download dependencies first (layer caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN if [ "$SKIP_TESTS" = "true" ]; then \
        mvn clean package -DskipTests -B; \
    else \
        mvn clean package -B; \
    fi

# Extract layers for optimized Docker image
RUN java -Djarmode=layertools -jar target/*.jar extract

# ---------- Stage 2: Runtime ----------
FROM eclipse-temurin:21-jre-alpine AS runtime

# Metadata labels
LABEL maintainer="your-team@example.com"
LABEL application="fintech-payments-integration-platform"
LABEL component="backend"
LABEL version="1.0.0"
LABEL description="FinTech Payments Integration Platform - Backend API with PhonePe Integration"

# Install required packages and security updates
RUN apk --no-cache add curl tzdata \
    && apk upgrade --no-cache \
    && cp /usr/share/zoneinfo/Asia/Kolkata /etc/localtime \
    && echo "Asia/Kolkata" > /etc/timezone \
    && apk del tzdata

WORKDIR /app

# Create non-root user and required directories
RUN addgroup -S spring && adduser -S spring -G spring \
    && mkdir -p /app/logs /tmp/spring-boot \
    && chown -R spring:spring /app /tmp/spring-boot

# Copy JAR layers from builder (optimized layer caching)
COPY --from=builder --chown=spring:spring /app/dependencies/ ./
COPY --from=builder --chown=spring:spring /app/spring-boot-loader/ ./
COPY --from=builder --chown=spring:spring /app/snapshot-dependencies/ ./
COPY --from=builder --chown=spring:spring /app/application/ ./

# Switch to non-root user
USER spring:spring

# Expose application port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# JVM configuration
ENV JAVA_OPTS="-XX:+UseContainerSupport \
    -XX:MaxRAMPercentage=75.0 \
    -XX:InitialRAMPercentage=50.0 \
    -XX:+UseG1GC \
    -XX:MaxGCPauseMillis=200 \
    -XX:+ExitOnOutOfMemoryError \
    -XX:+HeapDumpOnOutOfMemoryError \
    -XX:HeapDumpPath=/app/logs/heap-dump.hprof \
    -Djava.security.egd=file:/dev/./urandom \
    -Djava.io.tmpdir=/tmp/spring-boot"

# Spring Boot configuration
ENV SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE:-staging}

# Entrypoint with JVM options
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher"]
