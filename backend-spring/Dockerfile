# Build stage
FROM gradle:8-jdk23 AS builder

ARG HTTP_PROXY
ARG HTTPS_PROXY
ARG NO_PROXY
ARG PROXY_HOST
ARG PROXY_PORT

WORKDIR /app
COPY . .
RUN if [ -n "$PROXY_HOST" ]; then \
        gradle bootJar --no-daemon \
            -Dhttp.proxyHost=${PROXY_HOST} -Dhttp.proxyPort=${PROXY_PORT} \
            -Dhttps.proxyHost=${PROXY_HOST} -Dhttps.proxyPort=${PROXY_PORT} \
            -Dhttp.nonProxyHosts=$(echo $NO_PROXY | tr ',' '|'); \
    else \
        gradle bootJar --no-daemon; \
    fi

# Production stage
FROM eclipse-temurin:23-jdk-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar

# Create logs directory
RUN mkdir logs && chmod 777 logs

EXPOSE 8080
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.jar"]
