FROM eclipse-temurin:25-jdk-alpine AS build

RUN apk add --no-cache maven

WORKDIR /pharmaflow

FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

RUN addgroup -S -g 10001 appgroup && \
    adduser -S -D -H -u 10001 -G appgroup appuser

COPY --chown=appuser:appgroup target/*.jar ./pharmaflow.jar

USER appuser:appgroup

EXPOSE 9090

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-jar", "pharmaflow.jar"]