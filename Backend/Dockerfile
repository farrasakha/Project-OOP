FROM eclipse-temurin:17-jdk AS builder

WORKDIR /app

COPY gradlew .
COPY gradle ./gradle
COPY settings.gradle .
COPY build.gradle .
COPY src ./src

RUN sed -i 's/\r$//' gradlew
RUN chmod +x gradlew

RUN ./gradlew --no-daemon bootJar

FROM eclipse-temurin:17-jre

WORKDIR /app

RUN groupadd --system appgroup \
    && useradd --system --gid appgroup appuser \
    && chown appuser:appgroup /app

COPY --from=builder --chown=appuser:appgroup \
    /app/build/libs/backend.jar /app/backend.jar

USER appuser

ENV SERVER_ADDRESS=0.0.0.0

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60.0"

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/backend.jar"]