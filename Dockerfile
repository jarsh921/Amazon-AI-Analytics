# Stage 1: Build the application
FROM maven:3.8.5-openjdk-17 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package

# Stage 2: Create the final image
FROM openjdk:17-jdk-alpine
WORKDIR /app
COPY --from=builder /app/target/AmazonAiAnalytics-1.0-SNAPSHOT.jar .
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "AmazonAiAnalytics-1.0-SNAPSHOT.jar"]
