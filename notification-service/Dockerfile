# Stage 1: Sử dụng Gradle image để build project
FROM gradle:8.14-jdk17 AS builder
WORKDIR /app
COPY build.gradle settings.gradle* ./
COPY src ./src
RUN gradle clean build -x test

# Stage 2: Môi trường chạy JRE siêu nhẹ
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
