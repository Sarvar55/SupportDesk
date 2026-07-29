# syntax=docker/dockerfile:1.7

FROM maven:3.9.11-eclipse-temurin-17-alpine AS build

WORKDIR /workspace

COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn --batch-mode --no-transfer-progress dependency:go-offline

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn --batch-mode --no-transfer-progress clean package \
    && cp target/supportdesk-*.jar /workspace/application.jar

FROM bellsoft/liberica-runtime-container:jre-17-slim-musl AS runtime

ARG APP_UID=10001
ARG APP_GID=10001

RUN addgroup -S -g "${APP_GID}" supportdesk \
    && adduser -S -D -H -u "${APP_UID}" -G supportdesk supportdesk \
    && install -d -m 0750 -o supportdesk -g supportdesk /app /app/tmp

WORKDIR /app

COPY --from=build --chown=supportdesk:supportdesk --chmod=0440 \
    /workspace/application.jar /app/application.jar

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -Djava.io.tmpdir=/app/tmp"

USER supportdesk:supportdesk

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=30s --retries=3 \
    CMD wget -q -O /dev/null http://127.0.0.1:8080/actuator/health || exit 1

STOPSIGNAL SIGTERM

ENTRYPOINT ["java", "-jar", "/app/application.jar"]
