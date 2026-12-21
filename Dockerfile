FROM eclipse-temurin:25-jdk-alpine AS build

RUN apk add --no-cache maven

WORKDIR /build

COPY pom.xml .
COPY src ./src

RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:25-jre-alpine AS runtime

WORKDIR /app

RUN addgroup -S -g 10001 appgroup && \
    adduser -S -D -H -u 10001 -G appgroup appuser

COPY --from=build --chown=appuser:appgroup /build/target/*.jar ./pharmaflow.jar

USER appuser:appgroup

EXPOSE 9090

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-jar", "pharmaflow.jar"]
