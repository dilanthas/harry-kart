# ---- Build stage ----
FROM maven:3.10.2-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
COPY app/pom.xml app/pom.xml
COPY blackbox-tests/pom.xml blackbox-tests/pom.xml
RUN mvn -q -pl app dependency:go-offline

COPY app/src app/src
RUN mvn -q -pl app package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S harrykart && adduser -S harrykart -G harrykart
COPY --from=build /workspace/app/target/harry-kart-app-*-exec.jar app.jar
RUN chown harrykart:harrykart app.jar
USER harrykart

EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=10s --retries=3 \
    CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
