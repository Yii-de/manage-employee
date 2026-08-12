# Stage 1: Sử dụng Gradle image để build project (Không yêu cầu máy host phải cài Java/Gradle)
FROM gradle:8.14-jdk17 AS builder
WORKDIR /app
# Copy các file cấu hình gradle trước để tận dụng cache
COPY build.gradle settings.gradle* ./
# Copy mã nguồn và build ra file .jar
COPY src ./src
RUN gradle clean build -x test

# Stage 2: Môi trường chạy JRE siêu nhẹ
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Copy file .jar từ Stage 1 sang Stage 2
COPY --from=builder /app/build/libs/*.jar app.jar
# Chạy ứng dụng
ENTRYPOINT ["java", "-jar", "app.jar"]