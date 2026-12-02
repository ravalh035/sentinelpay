# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
# Cache dependencies first
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app
# Run as a non-root user
RUN useradd -r -u 1001 sentinel
COPY --from=build /build/target/sentinelpay-*.jar app.jar
USER sentinel
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
