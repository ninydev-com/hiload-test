# Build stage
FROM gradle:8-jdk23 AS builder

ARG HTTP_PROXY
ARG HTTPS_PROXY
ARG NO_PROXY
ARG PROXY_HOST
ARG PROXY_PORT

WORKDIR /app

# Copy source code
COPY . .

# Build the application
RUN if [ -n "$PROXY_HOST" ]; then \
        gradle build -x test --no-daemon \
            -Dhttp.proxyHost=${PROXY_HOST} -Dhttp.proxyPort=${PROXY_PORT} \
            -Dhttps.proxyHost=${PROXY_HOST} -Dhttps.proxyPort=${PROXY_PORT} \
            -Dhttp.nonProxyHosts=$(echo $NO_PROXY | tr ',' '|'); \
    else \
        gradle build -x test --no-daemon; \
    fi

# Runtime stage
FROM eclipse-temurin:23-jdk-alpine

WORKDIR /app

# Copy the built jar from the builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Create logs directory
RUN mkdir logs && chmod 777 logs

# Expose the port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.jar"]
