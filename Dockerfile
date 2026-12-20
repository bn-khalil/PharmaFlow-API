FROM eclipse-temurin:25-jdk-alpine AS build

RUN apk add --no-cache maven

WORKDIR /pharmaflow

COPY pom.xml .

COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:25-jre

WORKDIR /pharmaflow

RUN addgroup -S -g 10001 appgroup && \
    adduser -S -D -H -u 10001 -G appgroup appuser

    COPY --from=build --chown=appuser:appgroup \
    /pharmaflow/target/*.jar ./pharmaflow.jar

USER appuser:appgroup

EXPOSE 9090

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-jar", "pharmaflow.jar"]